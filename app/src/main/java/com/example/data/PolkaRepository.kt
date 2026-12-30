package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PolkaRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Войдите через Google для доступа к библиотеке.")
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeItems(): Flow<List<LibraryItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/items"
        emitAll(
            db.collection("users").document(uid).collection("items")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LibraryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<LibraryItem>({ it.shelfOrder }, { -(it.updatedAt?.seconds ?: 0L) }))
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeBookmarks(): Flow<List<BookmarkQuote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bookmarks"
        emitAll(
            db.collection("users").document(uid).collection("bookmarks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BookmarkQuote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfile(defaultDisplayName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = defaultDisplayName.trim().ifBlank { "Читатель" }.take(80)
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "readingGoalYearly" to 24L,
                        "shelfTheme" to ShelfTheme.CELESTIAL.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String? = null,
        readingGoalYearly: Long? = null,
        shelfTheme: ShelfTheme? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to (displayName?.trim()?.ifBlank { "Читатель" } ?: "Читатель").take(80),
                        "readingGoalYearly" to (readingGoalYearly ?: 24L).coerceIn(1L, 500L),
                        "shelfTheme" to (shelfTheme ?: ShelfTheme.CELESTIAL).name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                displayName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    updates["displayName"] = it.take(80)
                }
                readingGoalYearly?.let {
                    updates["readingGoalYearly"] = it.coerceIn(1L, 500L)
                }
                shelfTheme?.let {
                    updates["shelfTheme"] = it.name
                }
                ref.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addItem(item: LibraryItem): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val safeTitle = item.title.trim().take(160)
            require(safeTitle.isNotEmpty()) { "Введите название" }
            val ref = db.collection("users").document(uid).collection("items").document()
            docPath = ref.path
            val payload = buildCreatePayload(uid, item.copy(title = safeTitle))
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateItem(item: LibraryItem): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/${item.id}"
        return try {
            val uid = requireUserId()
            require(item.id.isNotBlank()) { "Некорректный ID записи" }
            val safeTitle = item.title.trim().take(160)
            require(safeTitle.isNotEmpty()) { "Введите название" }
            val ref = db.collection("users").document(uid).collection("items").document(item.id)
            docPath = ref.path
            val updates = mapOf(
                "category" to MediaCategory.safeValueOf(item.category).name,
                "title" to safeTitle,
                "creator" to item.creator.trim().take(120),
                "description" to item.description.trim().take(4000),
                "status" to ItemStatus.safeValueOf(item.status).name,
                "rating" to item.rating.coerceIn(0L, 10L),
                "year" to item.year.trim().take(16),
                "genre" to item.genre.trim().take(80),
                "coverUrl" to item.coverUrl.trim().take(1200),
                "spineColorHex" to item.spineColorHex.trim().ifBlank { "#7B2834" }.take(12),
                "accentColorHex" to item.accentColorHex.trim().ifBlank { "#E5BE6C" }.take(12),
                "pageCount" to item.pageCount.coerceIn(0L, 10000L),
                "currentProgress" to item.currentProgress.coerceIn(0L, 10000L),
                "featuredOnShelf" to item.featuredOnShelf,
                "shelfOrder" to item.shelfOrder.coerceIn(0L, 100000L),
                "notes" to item.notes.trim().take(8000),
                "sampleContent" to item.sampleContent.take(12000),
                "localFileUri" to item.localFileUri.take(800),
                "localFileName" to item.localFileName.take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun quickUpdateStatus(itemId: String, status: ItemStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun quickUpdateProgress(itemId: String, currentProgress: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "currentProgress" to currentProgress.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun quickToggleFeatured(itemId: String, featured: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "featuredOnShelf" to featured,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateShelfOrders(orderedIds: List<String>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val itemsRef = db.collection("users").document(uid).collection("items")
            docPath = itemsRef.path
            orderedIds.forEachIndexed { idx, id ->
                if (id.isNotBlank()) {
                    batch.update(
                        itemsRef.document(id),
                        mapOf(
                            "shelfOrder" to (idx.toLong() + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteItem(itemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items/$itemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("items").document(itemId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addBookmark(
        itemId: String,
        itemTitle: String,
        locationLabel: String,
        quoteText: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks"
        return try {
            val uid = requireUserId()
            val safeQuote = quoteText.trim().take(1500)
            require(safeQuote.isNotEmpty()) { "Введите текст цитаты или закладки" }
            require(itemId.isNotBlank()) { "Сначала сохраните запись" }
            val ref = db.collection("users").document(uid).collection("bookmarks").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "itemId" to itemId,
                    "itemTitle" to itemTitle.trim().ifBlank { "Запись" }.take(160),
                    "locationLabel" to locationLabel.trim().take(60),
                    "quoteText" to safeQuote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmark(bookmarkId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bookmarks/$bookmarkId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(bookmarkId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStarterCollection(): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/items"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val itemsRef = db.collection("users").document(uid).collection("items")
            docPath = itemsRef.path
            val starters = starterShowcaseItems()
            starters.forEachIndexed { idx, item ->
                val doc = itemsRef.document()
                batch.set(doc, buildCreatePayload(uid, item.copy(shelfOrder = idx.toLong() + 1L)))
            }
            val bmRef = db.collection("users").document(uid).collection("bookmarks").document()
            batch.set(
                bmRef,
                mapOf(
                    "userId" to uid,
                    "itemId" to "starter_quote_oblomov",
                    "itemTitle" to "Обломов",
                    "locationLabel" to "стр. 184",
                    "quoteText" to "Где же человек? Где его цельность? Куда он скрылся, как разменялся на мелочи?",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(starters.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun buildCreatePayload(uid: String, item: LibraryItem): Map<String, Any> = mapOf(
        "userId" to uid,
        "category" to MediaCategory.safeValueOf(item.category).name,
        "title" to item.title.trim().take(160),
        "creator" to item.creator.trim().take(120),
        "description" to item.description.trim().take(4000),
        "status" to ItemStatus.safeValueOf(item.status).name,
        "rating" to item.rating.coerceIn(0L, 10L),
        "year" to item.year.trim().take(16),
        "genre" to item.genre.trim().take(80),
        "coverUrl" to item.coverUrl.trim().take(1200),
        "spineColorHex" to item.spineColorHex.trim().ifBlank { "#7B2834" }.take(12),
        "accentColorHex" to item.accentColorHex.trim().ifBlank { "#E5BE6C" }.take(12),
        "pageCount" to item.pageCount.coerceIn(0L, 10000L),
        "currentProgress" to item.currentProgress.coerceIn(0L, 10000L),
        "featuredOnShelf" to item.featuredOnShelf,
        "shelfOrder" to item.shelfOrder.coerceIn(0L, 100000L),
        "notes" to item.notes.trim().take(8000),
        "sampleContent" to item.sampleContent.take(12000),
        "localFileUri" to item.localFileUri.take(800),
        "localFileName" to item.localFileName.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun starterShowcaseItems(): List<LibraryItem> = listOf(
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Обломов",
            creator = "Иван Гончаров",
            description = "Классический роман о поиске смысла, нежной душе Ильи Ильича Обломова и вечном выборе между покоем и действием.",
            status = ItemStatus.ACTIVE.name,
            rating = 10L,
            year = "1859",
            genre = "Русская классика",
            spineColorHex = "#B8632D",
            accentColorHex = "#FAF0DC",
            pageCount = 512L,
            currentProgress = 184L,
            featuredOnShelf = true,
            notes = "Тёплый, неторопливый и очень глубокий роман.",
            sampleContent = "В Гороховой улице, в одном из больших домов, народонаселения которого хватило бы на целый уездный город, лежал утром в постели, на своей квартире, Илья Ильич Обломов.\n\nЭто был человек лет тридцати двух-трёх от роду, среднего роста, приятной наружности, с тёмно-серыми глазами, но с отсутствием всякой определённой идеи, всякой сосредоточенности в чертах лица.\n\nДобавляйте свои книги в формате FB2 или TXT прямо в «Полку», чтобы открывать их на тёплой бумаге, менять размер шрифта, межстрочный интервал и выбирать светлую, сепийную или ночную тему чтения."
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "1984",
            creator = "Джордж Оруэлл",
            description = "Знаменитая антиутопия о тотальном контроле, хрупкой памяти и борьбе человека за право мыслить свободно.",
            status = ItemStatus.ACTIVE.name,
            rating = 10L,
            year = "1949",
            genre = "Антиутопия",
            spineColorHex = "#6E6A5E",
            accentColorHex = "#F4EFE2",
            pageCount = 328L,
            currentProgress = 210L,
            featuredOnShelf = false,
            notes = "Перечитываю с заметками."
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Мастер и Маргарита",
            creator = "Михаил Булгаков",
            description = "Мистический роман о Москве 1930-х, древнем Ершалаиме, любви, рукописях, которые не горят, и вечном добре.",
            status = ItemStatus.DONE.name,
            rating = 10L,
            year = "1967",
            genre = "Магический реализм",
            spineColorHex = "#4A1C24",
            accentColorHex = "#E6C16C",
            pageCount = 480L,
            currentProgress = 480L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "11/22/63",
            creator = "Стивен Кинг",
            description = "Школьный учитель находит портал в 1958 год и решает предотвратить убийство Джона Кеннеди.",
            status = ItemStatus.DONE.name,
            rating = 9L,
            year = "2011",
            genre = "Фантастика",
            spineColorHex = "#8C3B2B",
            accentColorHex = "#F7EAD2",
            pageCount = 896L,
            currentProgress = 896L,
            featuredOnShelf = true
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Щегол",
            creator = "Донна Тартт",
            description = "История взросления Тео Декера, пережившего трагедию в музее и унёсшего с собой знаменитое полотно Карела Фабрициуса.",
            status = ItemStatus.PLANNED.name,
            rating = 0L,
            year = "2013",
            genre = "Современная проза",
            spineColorHex = "#D8CEBC",
            accentColorHex = "#2A2018",
            pageCount = 832L,
            currentProgress = 0L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Тайная история",
            creator = "Донна Тартт",
            description = "Интеллектуальный детектив о закрытой группе студентов античной филологии в колледже Вермонта.",
            status = ItemStatus.DONE.name,
            rating = 9L,
            year = "1992",
            genre = "Триллер",
            spineColorHex = "#23352D",
            accentColorHex = "#E6CFA0",
            pageCount = 592L,
            currentProgress = 592L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Волшебная гора",
            creator = "Томас Манн",
            description = "Философский роман о времени, культуре и взрослении в альпийском санатории накануне XX века.",
            status = ItemStatus.PLANNED.name,
            rating = 0L,
            year = "1924",
            genre = "Классика",
            spineColorHex = "#1E354D",
            accentColorHex = "#E2C383",
            pageCount = 720L,
            currentProgress = 0L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Братья Карамазовы",
            creator = "Фёдор Достоевский",
            description = "Последний и самый масштабный роман Достоевского о вере, свободе воли и человеческой душе.",
            status = ItemStatus.DONE.name,
            rating = 10L,
            year = "1880",
            genre = "Классика",
            spineColorHex = "#5A3D29",
            accentColorHex = "#F0D89E",
            pageCount = 824L,
            currentProgress = 824L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Дюна",
            creator = "Фрэнк Герберт",
            description = "Эпическая сага о пустынной планете Арракис, доме Атрейдесов и цене великого предназначения.",
            status = ItemStatus.DONE.name,
            rating = 9L,
            year = "1965",
            genre = "Научная фантастика",
            spineColorHex = "#9B6F3A",
            accentColorHex = "#FAF0DC",
            pageCount = 704L,
            currentProgress = 704L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.BOOK.name,
            title = "Оно",
            creator = "Стивен Кинг",
            description = "Роман о дружбе, детских страхах и маленьком городке Дерри, где зло возвращается каждые 27 лет.",
            status = ItemStatus.PLANNED.name,
            rating = 0L,
            year = "1986",
            genre = "Мистика",
            spineColorHex = "#242A36",
            accentColorHex = "#E3BE6A",
            pageCount = 1184L,
            currentProgress = 0L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.MOVIE.name,
            title = "Интерстеллар",
            creator = "Кристофер Нолан",
            description = "Путешествие за пределы галактики в поисках нового дома для человечества под музыку Ханса Циммера.",
            status = ItemStatus.DONE.name,
            rating = 10L,
            year = "2014",
            genre = "Научная фантастика",
            spineColorHex = "#1B2E45",
            accentColorHex = "#E6C16C",
            pageCount = 169L,
            currentProgress = 169L,
            featuredOnShelf = true
        ),
        LibraryItem(
            category = MediaCategory.MOVIE.name,
            title = "Унесённые призраками",
            creator = "Хаяо Миядзаки",
            description = "Волшебная история о смелой Тихиро в загадочном мире духов и старинных купален.",
            status = ItemStatus.DONE.name,
            rating = 10L,
            year = "2001",
            genre = "Аниме, фэнтези",
            spineColorHex = "#7E2E3B",
            accentColorHex = "#F7E6C4",
            pageCount = 125L,
            currentProgress = 125L,
            featuredOnShelf = false
        ),
        LibraryItem(
            category = MediaCategory.SERIES.name,
            title = "Твин Пикс",
            creator = "Дэвид Линч",
            description = "Загадочное расследование агента Дейла Купера в туманном городке среди вековых пихт.",
            status = ItemStatus.ACTIVE.name,
            rating = 9L,
            year = "1990",
            genre = "Детектив, мистика",
            spineColorHex = "#274337",
            accentColorHex = "#E8C984",
            pageCount = 30L,
            currentProgress = 14L,
            featuredOnShelf = true
        ),
        LibraryItem(
            category = MediaCategory.RECIPE.name,
            title = "Тыквенный крем-суп",
            creator = "Домашняя кухня",
            description = "Бархатистый осенний суп с запечённой тыквой, сливками, тимьяном и хрустящими тыквенными семечками.",
            status = ItemStatus.DONE.name,
            rating = 9L,
            year = "2026",
            genre = "Первые блюда",
            spineColorHex = "#C26A27",
            accentColorHex = "#FAF0DC",
            pageCount = 45L,
            currentProgress = 45L,
            featuredOnShelf = true,
            notes = "Ингредиенты:\n• Тыква — 600 г\n• Морковь — 1 шт.\n• Лук — 1 шт.\n• Сливки 20% — 150 мл\n• Чеснок, тимьян, оливковое масло\n\nШаги:\n1. Запечь тыкву и морковь 25 мин при 190°C.\n2. Обжарить лук и чеснок до мягкости.\n3. Измельчить всё блендером с бульоном и сливками.\n4. Подавать с семечками и тёплым багетом."
        )
    )
}
