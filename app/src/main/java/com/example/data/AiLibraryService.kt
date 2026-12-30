package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiLibraryService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

class AiLibraryService {

    private val itemSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Точное название на русском языке"),
            "englishTitle" to Schema.string(description = "Оригинальное или английское название для поиска обложки (для рецептов пустая строка)"),
            "creator" to Schema.string(description = "Автор, режиссёр, шоураннер или кухня"),
            "year" to Schema.string(description = "Год выпуска (для рецептов оставь пустую строку)"),
            "genre" to Schema.string(description = "Жанр или тип блюда на русском"),
            "description" to Schema.string(description = "Красивое краткое описание (2-4 предложения) на русском без спойлеров"),
            "pageCount" to Schema.integer(description = "Примерное число страниц (книга), минут (фильм/рецепт) или серий (сериал)"),
            "spineColorHex" to Schema.string(description = "Эстетичный цвет корешка HEX, например #7B2834"),
            "accentColorHex" to Schema.string(description = "Контрастный цвет шрифта корешка HEX, например #E5BE6C"),
            "notes" to Schema.string(description = "Для рецептов — список ингредиентов и шаги, иначе пустая строка")
        )
    )

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = itemSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun textConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackJsonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = textConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = textConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out, failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure, failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun identifyCover(
        bitmap: Bitmap,
        category: MediaCategory
    ): Result<EnrichedItemResult> {
        return try {
            val prompt = content {
                image(bitmap)
                text(
                    "Определи ${category.titleRu.lowercase()} на этой фотографии обложки или постера. " +
                        "Верни данные строго на русском языке. " +
                        "Если это книга, укажи автора, год первой публикации, жанр, красивое описание без спойлеров и примерное количество страниц. " +
                        "Если это рецепт/блюдо, укажи кухню в creator, тип блюда в genre, оставь year пустым и распиши ингредиенты и шаги в notes. " +
                        "Подбери эстетичный глубокий HEX-цвет корешка (spineColorHex) и контрастный цвет тиснения (accentColorHex)."
                )
            }
            val jsonText = runWithFallback(primaryJsonModel, fallbackJsonModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (jsonText.isBlank()) {
                return Result.failure(IllegalStateException("ИИ вернул пустой ответ"))
            }
            Result.success(parseEnrichedJson(jsonText, category))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Cover identification timed out", e)
            Result.failure(IllegalStateException("Время ожидания истекло. Попробуйте ещё раз."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Cover identification failed", e)
            Result.failure(e)
        }
    }

    suspend fun enrichMetadata(
        title: String,
        creator: String,
        category: MediaCategory,
        coverSearchService: CoverSearchService
    ): Result<EnrichedItemResult> {
        return try {
            // Ask Gemini first so we also get canonical title, author & englishTitle for multi-source cover search
            val promptText = buildString {
                append("Заполни карточку для раздела «${category.pluralRu}». ")
                append("Название: «${title.trim()}». ")
                if (creator.isNotBlank()) append("${category.creatorLabelRu()}: ${creator.trim()}. ")
                append("Отвечай на русском языке. Дай краткое, живое и красивое описание без спойлеров (2–4 предложения). ")
                if (category == MediaCategory.RECIPE) {
                    append("Поле year оставь пустым, в genre напиши категорию блюда (Суп, Десерт, Горячее и т.д.), в notes укажи ингредиенты и пошаговый рецепт. ")
                } else {
                    append("В englishTitle укажи оригинальное или английское название для точного поиска обложки/постера. ")
                }
                append("Подбери благородный цвет корешка HEX (spineColorHex) и контрастный цвет текста (accentColorHex).")
            }
            val parsed = try {
                val jsonText = runWithFallback(primaryJsonModel, fallbackJsonModel) { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(promptText).collect { chunk ->
                        sb.append(chunk.text.orEmpty())
                    }
                    sb.toString()
                }
                if (jsonText.isNotBlank()) parseEnrichedJson(jsonText, category) else null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "AI enrichment failed, continuing with web cover lookup", e)
                null
            }

            val effectiveTitle = parsed?.title?.ifBlank { title.trim() } ?: title.trim()
            val effectiveCreator = parsed?.creator?.ifBlank { creator.trim() } ?: creator.trim()
            val webMatch = coverSearchService.findCoverAndSummary(
                title = effectiveTitle,
                creator = effectiveCreator,
                category = category,
                englishTitle = parsed?.englishTitle.orEmpty()
            )

            if (parsed == null && webMatch.coverCandidates.isEmpty() && webMatch.description.isBlank()) {
                return Result.failure(IllegalStateException("Не удалось найти данные и обложку"))
            }

            Result.success(
                EnrichedItemResult(
                    title = effectiveTitle,
                    creator = effectiveCreator,
                    year = if (category == MediaCategory.RECIPE) "" else parsed?.year?.ifBlank { webMatch.year } ?: webMatch.year,
                    genre = parsed?.genre.orEmpty(),
                    description = parsed?.description?.ifBlank { webMatch.description } ?: webMatch.description,
                    pageCount = parsed?.pageCount ?: 0,
                    coverUrl = webMatch.coverUrl,
                    spineColorHex = parsed?.spineColorHex ?: "#7B2834",
                    accentColorHex = parsed?.accentColorHex ?: "#E5BE6C",
                    notes = parsed?.notes.orEmpty(),
                    englishTitle = parsed?.englishTitle.orEmpty(),
                    coverCandidates = webMatch.coverCandidates
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Metadata enrichment timed out", e)
            Result.failure(IllegalStateException("Поиск занял слишком много времени. Попробуйте снова."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Metadata enrichment failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateReaderCompanion(item: LibraryItem): Result<String> {
        return try {
            val cat = item.categoryEnum
            val prompt = when (cat) {
                MediaCategory.RECIPE ->
                    "Напиши красиво оформленную кулинарную карточку на русском для блюда «${item.title}» (${item.creator}): " +
                        "краткая история, список ингредиентов с граммовками, пошаговый способ приготовления и советы шеф-повара. Без markdown звёздочек."
                MediaCategory.BOOK ->
                    "Напиши изящное литературное вступление и путеводитель для читателя книги «${item.title}» (${item.creator}) на русском языке: " +
                        "об авторе, атмосфера эпохи, главные темы и вопросы для размышления (без спойлеров). Около 4–5 абзацев, без markdown-символов."
                else ->
                    "Напиши увлекательный путеводитель без спойлеров на русском языке к произведению «${item.title}» (${item.creator}, ${cat.titleRu.lowercase()}): " +
                        "атмосфера, режиссура/визуальный стиль, почему стоит посмотреть и интересные факты. Около 4 абзацев, без markdown-символов."
            }
            val text = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (text.isBlank()) {
                return Result.failure(IllegalStateException("Пустой ответ от ИИ"))
            }
            Result.success(text.trim())
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Companion generation timed out", e)
            Result.failure(IllegalStateException("Превышено время ожидания"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Companion generation failed", e)
            Result.failure(e)
        }
    }

    private fun parseEnrichedJson(rawJson: String, category: MediaCategory): EnrichedItemResult {
        val obj = JSONObject(rawJson)
        val spineHex = obj.optString("spineColorHex", "#7B2834").takeIf {
            it.startsWith("#") && (it.length == 7 || it.length == 9)
        } ?: "#7B2834"
        val accentHex = obj.optString("accentColorHex", "#E5BE6C").takeIf {
            it.startsWith("#") && (it.length == 7 || it.length == 9)
        } ?: "#E5BE6C"
        return EnrichedItemResult(
            title = obj.optString("title").trim(),
            creator = obj.optString("creator").trim(),
            year = if (category == MediaCategory.RECIPE) "" else obj.optString("year").trim().take(16),
            genre = obj.optString("genre").trim().take(80),
            description = obj.optString("description").trim().take(4000),
            pageCount = obj.optInt("pageCount", 0).coerceIn(0, 10000),
            coverUrl = "",
            spineColorHex = spineHex,
            accentColorHex = accentHex,
            notes = obj.optString("notes").trim().take(8000),
            englishTitle = obj.optString("englishTitle").trim()
        )
    }
}
