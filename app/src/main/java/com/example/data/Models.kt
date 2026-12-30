package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MediaCategory(val titleRu: String, val pluralRu: String, val myLibraryTitleRu: String) {
    BOOK("Книга", "Книги", "Моя библиотека"),
    MOVIE("Фильм", "Фильмы", "Мои фильмы"),
    SERIES("Сериал", "Сериалы", "Мои сериалы"),
    RECIPE("Рецепт", "Рецепты", "Книга рецептов");

    companion object {
        fun safeValueOf(raw: String?): MediaCategory =
            entries.firstOrNull { it.name == raw } ?: BOOK
    }
}

enum class ItemStatus {
    PLANNED,
    ACTIVE,
    DONE;

    companion object {
        fun safeValueOf(raw: String?): ItemStatus =
            entries.firstOrNull { it.name == raw } ?: PLANNED
    }
}

enum class ShelfTheme(val titleRu: String, val subtitleRu: String, val badgeRu: String = "") {
    CELESTIAL("Звёздная полночь", "Небесные узоры и золото", "Классика"),
    CHICKEN_CURRY("Подземелья Чикен Карри", "Факелы, котёл, драконы и уютная таверна", "Фэнтези"),
    MAGIC_ACADEMY("Академия магии", "Парящие свечи и звёздные витражи", "Фэнтези"),
    ELVEN_FOREST("Эльфийский лес", "Серебряные берёзы и светлячки", "Фэнтези"),
    CYBER_ARCHIVE("Кибер-архив", "Неоновый свет и титановые полки", "Sci-Fi"),
    WALNUT("Тёплый орех", "Уютная кабинетная библиотека"),
    EMERALD("Изумрудный зал", "Глубокий бархат и латунь"),
    PARCHMENT("Светлый пергамент", "Тёплая бумага и дуб");

    companion object {
        fun safeValueOf(raw: String?): ShelfTheme =
            entries.firstOrNull { it.name == raw } ?: CELESTIAL
    }
}

enum class NavBarStyle(val titleRu: String, val subtitleRu: String) {
    CREAM_CLASSIC("Кремовая классика", "Тёплая бумага и бордовый акцент"),
    FLOATING_PILL("Парящая капсула", "Прозрачный док с золотой каймой"),
    DARK_OBSIDIAN("Тёмное дерево", "Ночной бархат и золото"),
    THEME_GLASS("Магия темы", "Подстраивается под стиль полок");

    companion object {
        fun safeValueOf(raw: String?): NavBarStyle =
            entries.firstOrNull { it.name == raw } ?: CREAM_CLASSIC
    }
}

enum class ShelfViewMode(val titleRu: String) {
    SHOWCASE("Шкаф"),
    BY_STATUS("По статусам")
}

enum class ReaderTheme(val titleRu: String) {
    LIGHT("Светлая"),
    SEPIA("Сепия"),
    NIGHT("Ночная")
}

fun ItemStatus.labelRu(category: MediaCategory): String = when (category) {
    MediaCategory.BOOK -> when (this) {
        ItemStatus.PLANNED -> "Хочу прочитать"
        ItemStatus.ACTIVE -> "Читаю"
        ItemStatus.DONE -> "Прочитано"
    }
    MediaCategory.MOVIE -> when (this) {
        ItemStatus.PLANNED -> "Буду смотреть"
        ItemStatus.ACTIVE -> "Смотрю"
        ItemStatus.DONE -> "Посмотрел"
    }
    MediaCategory.SERIES -> when (this) {
        ItemStatus.PLANNED -> "Буду смотреть"
        ItemStatus.ACTIVE -> "Смотрю"
        ItemStatus.DONE -> "Посмотрел"
    }
    MediaCategory.RECIPE -> when (this) {
        ItemStatus.PLANNED -> "Хочу приготовить"
        ItemStatus.ACTIVE -> "Готовлю"
        ItemStatus.DONE -> "Готовил"
    }
}

fun MediaCategory.creatorLabelRu(): String = when (this) {
    MediaCategory.BOOK -> "Автор"
    MediaCategory.MOVIE -> "Режиссёр"
    MediaCategory.SERIES -> "Создатель / канал"
    MediaCategory.RECIPE -> "Кухня / источник"
}

fun MediaCategory.progressUnitLabelRu(): String = when (this) {
    MediaCategory.BOOK -> "страниц"
    MediaCategory.MOVIE -> "минут"
    MediaCategory.SERIES -> "серий"
    MediaCategory.RECIPE -> "мин готовки"
}

fun MediaCategory.notesLabelRu(): String = when (this) {
    MediaCategory.BOOK -> "Личные заметки и впечатления"
    MediaCategory.MOVIE -> "Впечатления о фильме"
    MediaCategory.SERIES -> "Заметки о сезонах и персонажах"
    MediaCategory.RECIPE -> "Ингредиенты и шаги приготовления"
}

fun MediaCategory.readerButtonLabelRu(): String = when (this) {
    MediaCategory.BOOK -> "Открыть книгу"
    MediaCategory.RECIPE -> "Карточка рецепта"
    MediaCategory.MOVIE -> "О фильме"
    MediaCategory.SERIES -> "О сериале"
}

fun formatRussianItemCount(count: Int, category: MediaCategory): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when (category) {
        MediaCategory.BOOK -> when {
            mod100 in 11..14 -> "книг"
            mod10 == 1 -> "книга"
            mod10 in 2..4 -> "книги"
            else -> "книг"
        }
        MediaCategory.MOVIE -> when {
            mod100 in 11..14 -> "фильмов"
            mod10 == 1 -> "фильм"
            mod10 in 2..4 -> "фильма"
            else -> "фильмов"
        }
        MediaCategory.SERIES -> when {
            mod100 in 11..14 -> "сериалов"
            mod10 == 1 -> "сериал"
            mod10 in 2..4 -> "сериала"
            else -> "сериалов"
        }
        MediaCategory.RECIPE -> when {
            mod100 in 11..14 -> "рецептов"
            mod10 == 1 -> "рецепт"
            mod10 in 2..4 -> "рецепта"
            else -> "рецептов"
        }
    }
    return "$count $word на полке"
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Читатель",
    val readingGoalYearly: Long = 24L,
    val shelfTheme: String = ShelfTheme.CELESTIAL.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val themeEnum: ShelfTheme get() = ShelfTheme.safeValueOf(shelfTheme)
}

@Keep
@IgnoreExtraProperties
data class LibraryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = MediaCategory.BOOK.name,
    val title: String = "",
    val creator: String = "",
    val description: String = "",
    val status: String = ItemStatus.PLANNED.name,
    val rating: Long = 0L,
    val year: String = "",
    val genre: String = "",
    val coverUrl: String = "",
    val spineColorHex: String = "#7B2834",
    val accentColorHex: String = "#E5BE6C",
    val pageCount: Long = 0L,
    val currentProgress: Long = 0L,
    val featuredOnShelf: Boolean = false,
    val shelfOrder: Long = 0L,
    val notes: String = "",
    val sampleContent: String = "",
    val localFileUri: String = "",
    val localFileName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: MediaCategory get() = MediaCategory.safeValueOf(category)
    val statusEnum: ItemStatus get() = ItemStatus.safeValueOf(status)
    val ratingInt: Int get() = rating.toInt().coerceIn(0, 10)
    val progressFraction: Float
        get() = if (pageCount > 0L) (currentProgress.toFloat() / pageCount.toFloat()).coerceIn(0f, 1f) else 0f
}

@Keep
@IgnoreExtraProperties
data class BookmarkQuote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemTitle: String = "",
    val locationLabel: String = "",
    val quoteText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val label: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class EnrichedItemResult(
    val title: String,
    val creator: String,
    val year: String,
    val genre: String,
    val description: String,
    val pageCount: Int,
    val coverUrl: String,
    val spineColorHex: String,
    val accentColorHex: String,
    val notes: String = "",
    val sampleContent: String = "",
    val englishTitle: String = "",
    val coverCandidates: List<String> = emptyList()
)

val CURATED_SPINE_COLORS = listOf(
    "#7B2834" to "#E5BE6C",
    "#1E354D" to "#E2C383",
    "#2A4A3E" to "#E8CF96",
    "#8C4A27" to "#F5E4C3",
    "#3B2B45" to "#E4C585",
    "#5E2323" to "#E6C98C",
    "#2C333D" to "#DCD5C9",
    "#6B4E2E" to "#F3E5C8",
    "#8F6F3F" to "#1C140B",
    "#B8632D" to "#FAF0DC",
    "#D9CFC1" to "#261B16",
    "#212936" to "#E3C076"
)
