package com.dot.gallery.feature_node.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.dot.gallery.core.MediaDistributor
import com.dot.gallery.core.ml.ModelManager
import com.dot.gallery.core.ml.ModelStatus
import com.dot.gallery.core.util.SdkCompat
import com.dot.gallery.core.workers.startCategoryClassification
import com.dot.gallery.feature_node.data.data_source.CategoryWithMediaCount
import com.dot.gallery.feature_node.domain.model.LibraryIndicatorState
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.model.MediaState
import com.dot.gallery.feature_node.domain.repository.MediaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CategoryMedia(
    val category: CategoryWithMediaCount,
    val thumbnailMedia: Media.UriMedia?
)

data class CloudLibraryState(
    val hasCloud: Boolean = false,
    val archivedCount: Int = 0,
    val sharedLinkCount: Int = 0,
    val totalCloudCount: Int = 0,
    val hasArchive: Boolean = false,
    val hasMemories: Boolean = false,
    val hasShareLink: Boolean = false,
    val hasPeople: Boolean = false,
    val hasMap: Boolean = false
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: MediaRepository,
    private val mediaDistributor: MediaDistributor,
    private val workManager: WorkManager,
    private val modelManager: ModelManager
) : ViewModel() {

    val areAiFeaturesAvailable: Boolean get() = modelManager.areAiFeaturesAvailable

    val modelStatus: StateFlow<ModelStatus> = modelManager.status

    private val _cloudState = MutableStateFlow(CloudLibraryState())
    val cloudState: StateFlow<CloudLibraryState> = _cloudState.asStateFlow()

    val locations = mediaDistributor.locationsMediaFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val geoMedia = mediaDistributor.geoMediaFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val indicatorState = combine(
        if (SdkCompat.supportsTrash) mediaDistributor.trashMediaFlow else flowOf(MediaState()),
        if (SdkCompat.supportsFavorites) mediaDistributor.favoritesMediaFlow else flowOf(MediaState())
    ) { trashed, favorites ->
        LibraryIndicatorState(
            trashCount = trashed.media.size,
            favoriteCount = favorites.media.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), LibraryIndicatorState())

    private val topCategoriesRaw = repository.getTopCategories(5)
    
    val topCategories = combine(
        topCategoriesRaw,
        mediaDistributor.timelineMediaFlow
    ) { categories, mediaState ->
        val mediaMap = mediaState.media.associateBy { it.id }
        categories.map { category ->
            CategoryMedia(
                category = category,
                thumbnailMedia = category.thumbnailMediaId?.let { mediaMap[it] }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())
    
    val totalCategoryCount = repository.getCategoryCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), 0)

    val classifiedCategories = repository.getClassifiedCategories()
        .map { if (it.isNotEmpty()) it.distinct() else it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    val mostPopularCategory = repository.getClassifiedMediaByMostPopularCategory()
        .map { it.groupBy { it.category!! }.toSortedMap() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyMap())

    fun startClassification() {
        workManager.startCategoryClassification()
    }
}