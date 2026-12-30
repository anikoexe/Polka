package com.example.ui

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiLibraryService
import com.example.data.AiTaskState
import com.example.data.BookmarkQuote
import com.example.data.CoverSearchService
import com.example.data.CustomizationPrefs
import com.example.data.EnrichedItemResult
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.PolkaRepository
import com.example.data.PreferencesRepository
import com.example.data.ReaderPrefs
import com.example.data.ShelfTheme
import com.example.data.ShelfViewMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PolkaViewModel(
    private val repository: PolkaRepository,
    private val prefsRepository: PreferencesRepository,
    private val aiService: AiLibraryService,
    private val coverSearchService: CoverSearchService,
    private val initialDisplayName: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile()
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Не удалось загрузить профиль"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val itemsState: StateFlow<UiState<List<LibraryItem>>> = repository.observeItems()
        .map<List<LibraryItem>, UiState<List<LibraryItem>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Не удалось загрузить полки"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bookmarksState: StateFlow<UiState<List<BookmarkQuote>>> = repository.observeBookmarks()
        .map<List<BookmarkQuote>, UiState<List<BookmarkQuote>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(UiState.Error((fsError ?: error).localizedMessage ?: "Не удалось загрузить цитаты"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val shelfViewMode: StateFlow<ShelfViewMode> = prefsRepository.shelfViewMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ShelfViewMode.SHOWCASE)

    val readerPrefs: StateFlow<ReaderPrefs> = prefsRepository.readerPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReaderPrefs())

    val customizationPrefs: StateFlow<CustomizationPrefs> = prefsRepository.customizationPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CustomizationPrefs())

    private val _selectedCategory = MutableStateFlow(MediaCategory.BOOK)
    val selectedCategory: StateFlow<MediaCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _aiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiState: StateFlow<AiTaskState> = _aiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfile(initialDisplayName)
        }
    }

    fun selectCategory(category: MediaCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleShelfViewMode(mode: ShelfViewMode) {
        viewModelScope.launch {
            prefsRepository.setShelfViewMode(mode)
        }
    }

    fun updateReaderPrefs(prefs: ReaderPrefs) {
        viewModelScope.launch {
            prefsRepository.updateReaderPrefs(prefs)
        }
    }

    fun updateCustomizationPrefs(prefs: CustomizationPrefs) {
        viewModelScope.launch {
            prefsRepository.updateCustomizationPrefs(prefs)
        }
    }

    fun updateShelfTheme(theme: ShelfTheme) {
        viewModelScope.launch {
            prefsRepository.setCachedTheme(theme)
            val result = repository.updateProfile(shelfTheme = theme)
            if (result.isFailure) {
                _messages.tryEmit("Не удалось сохранить тему: ${result.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    fun updateReadingGoal(goal: Int) {
        viewModelScope.launch {
            val safe = goal.coerceIn(1, 500)
            repository.updateProfile(readingGoalYearly = safe.toLong())
        }
    }

    fun clearAiState() {
        _aiState.value = AiTaskState.Idle
    }

    fun saveItem(item: LibraryItem, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            if (item.title.trim().isEmpty()) {
                _messages.tryEmit("Пожалуйста, укажите название")
                return@launch
            }
            if (item.id.isBlank()) {
                val res = repository.addItem(item)
                res.onSuccess { id ->
                    _messages.tryEmit("Добавлено на полку")
                    onSaved(id)
                }.onFailure { err ->
                    _messages.tryEmit("Ошибка сохранения: ${err.localizedMessage ?: "попробуйте снова"}")
                }
            } else {
                val res = repository.updateItem(item)
                res.onSuccess {
                    _messages.tryEmit("Изменения сохранены")
                    onSaved(item.id)
                }.onFailure { err ->
                    _messages.tryEmit("Ошибка обновления: ${err.localizedMessage ?: "попробуйте снова"}")
                }
            }
        }
    }

    fun deleteItem(itemId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.deleteItem(itemId)
            res.onSuccess {
                _messages.tryEmit("Удалено с полки")
                onDeleted()
            }.onFailure { err ->
                _messages.tryEmit("Не удалось удалить: ${err.localizedMessage}")
            }
        }
    }

    fun quickUpdateStatus(itemId: String, status: ItemStatus) {
        viewModelScope.launch {
            val res = repository.quickUpdateStatus(itemId, status)
            res.onFailure {
                _messages.tryEmit("Не удалось изменить статус")
            }
        }
    }

    fun quickUpdateProgress(itemId: String, progress: Long) {
        viewModelScope.launch {
            repository.quickUpdateProgress(itemId, progress)
        }
    }

    fun quickToggleFeatured(itemId: String, featured: Boolean) {
        viewModelScope.launch {
            repository.quickToggleFeatured(itemId, featured)
        }
    }

    fun reorderItems(orderedIds: List<String>, onFinished: () -> Unit = {}) {
        if (orderedIds.isEmpty()) return
        viewModelScope.launch {
            val res = repository.updateShelfOrders(orderedIds)
            res.onSuccess {
                _messages.tryEmit("Порядок на полке сохранён")
                onFinished()
            }.onFailure { err ->
                _messages.tryEmit("Не удалось сохранить порядок: ${err.localizedMessage ?: "попробуйте снова"}")
            }
        }
    }

    fun addBookmark(
        itemId: String,
        itemTitle: String,
        locationLabel: String,
        quoteText: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val trimmed = quoteText.trim()
        if (trimmed.isEmpty()) {
            onResult(false, "Введите текст цитаты")
            return
        }
        if (itemId.isBlank()) {
            onResult(false, "Сначала сохраните карточку")
            return
        }
        viewModelScope.launch {
            val res = repository.addBookmark(itemId, itemTitle, locationLabel, trimmed)
            res.onSuccess {
                val msg = "Закладка сохранена"
                _messages.tryEmit(msg)
                onResult(true, msg)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Не удалось сохранить цитату"
                _messages.tryEmit(msg)
                onResult(false, msg)
            }
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            val res = repository.deleteBookmark(bookmarkId)
            res.onFailure {
                _messages.tryEmit("Не удалось удалить цитату")
            }
        }
    }

    fun loadStarterCollection() {
        viewModelScope.launch {
            val res = repository.addStarterCollection()
            res.onSuccess { count ->
                _messages.tryEmit("Добавлено $count примеров на полки!")
            }.onFailure { err ->
                _messages.tryEmit("Не удалось добавить примеры: ${err.localizedMessage}")
            }
        }
    }

    fun identifyCover(
        bitmap: Bitmap,
        category: MediaCategory,
        onResult: (EnrichedItemResult) -> Unit
    ) {
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Распознаю обложку…")
            val res = aiService.identifyCover(bitmap, category)
            res.onSuccess { result ->
                _aiState.value = AiTaskState.Idle
                onResult(result)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Не удалось распознать обложку"
                _aiState.value = AiTaskState.Error(msg)
                _messages.tryEmit(msg)
            }
        }
    }

    fun enrichMetadata(
        title: String,
        creator: String,
        category: MediaCategory,
        onResult: (EnrichedItemResult) -> Unit
    ) {
        if (title.trim().isEmpty()) {
            _messages.tryEmit("Сначала введите название")
            return
        }
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Ищу обложку и описание…")
            val res = aiService.enrichMetadata(title, creator, category, coverSearchService)
            res.onSuccess { result ->
                _aiState.value = AiTaskState.Idle
                onResult(result)
                val coverCount = result.coverCandidates.size.coerceAtLeast(if (result.coverUrl.isNotBlank()) 1 else 0)
                if (coverCount > 0) {
                    _messages.tryEmit("Найдены описание и обложки ($coverCount)")
                } else {
                    _messages.tryEmit("Описание заполнено, обложку можно выбрать из галереи")
                }
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Не удалось найти описание"
                _aiState.value = AiTaskState.Error(msg)
                _messages.tryEmit(msg)
            }
        }
    }

    fun generateReaderCompanion(item: LibraryItem, onContentReady: (String) -> Unit) {
        viewModelScope.launch {
            _aiState.value = AiTaskState.Loading("Готовлю текст для чтения…")
            val res = aiService.generateReaderCompanion(item)
            res.onSuccess { text ->
                _aiState.value = AiTaskState.Idle
                if (item.id.isNotBlank()) {
                    repository.updateItem(item.copy(sampleContent = text.take(12000)))
                }
                onContentReady(text)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Не удалось подготовить текст"
                _aiState.value = AiTaskState.Error(msg)
                _messages.tryEmit(msg)
            }
        }
    }
}
