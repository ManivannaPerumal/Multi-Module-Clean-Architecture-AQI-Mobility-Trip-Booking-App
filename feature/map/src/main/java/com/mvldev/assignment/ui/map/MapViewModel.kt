package com.mvldev.assignment.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.GeoPoint
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.repository.DeviceLocationProvider
import com.mvldev.assignment.domain.repository.TripSelectionRepository
import com.mvldev.assignment.domain.usecase.BookTripUseCase
import com.mvldev.assignment.domain.usecase.GetAirQualityUseCase
import com.mvldev.assignment.domain.usecase.SaveMapPointUseCase
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Screen 1 ViewModel. Camera AQI uses debounce + flatMapLatest so pan/zoom does not
 * race or hammer WAQI. Set A / Set B go through [SaveMapPointUseCase]. Book goes
 * through [BookTripUseCase].
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getAirQualityUseCase: GetAirQualityUseCase,
    private val saveMapPointUseCase: SaveMapPointUseCase,
    private val bookTripUseCase: BookTripUseCase,
    private val tripSelectionRepository: TripSelectionRepository,
    private val deviceLocationProvider: DeviceLocationProvider
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _moveCamera = Channel<GeoPoint>(Channel.BUFFERED)
    val moveCamera: Flow<GeoPoint> = _moveCamera.receiveAsFlow()

    private val _navigateToBooking = Channel<Unit>(Channel.BUFFERED)
    val navigateToBooking: Flow<Unit> = _navigateToBooking.receiveAsFlow()

    private val cameraTargets = MutableSharedFlow<GeoPoint>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var hasCenteredOnUser = false

    init {
        tripSelectionRepository.selection
            .onEach {
                val latest = tripSelectionRepository.selection.value
                val previousB = _uiState.value.pointB
                _uiState.update { current ->
                    current.copy(
                        pointA = latest.pointA,
                        pointB = latest.pointB,
                        action = when {
                            latest.pointA == null -> MapAction.SET_A
                            latest.pointB == null -> MapAction.SET_B
                            else -> MapAction.BOOK
                        }
                    )
                }
                val pointB = latest.pointB
                if (pointB != null && pointB != previousB) {
                    _moveCamera.trySend(pointB.point)
                }
            }
            .launchIn(viewModelScope)

        cameraTargets
            .debounce(CAMERA_AQI_DEBOUNCE_MS)
            .distinctUntilChanged()
            .flatMapLatest { point ->
                flow {
                    Log.d(TAG, "Fetching AQI for ${point.latitude},${point.longitude}")
                    val result = getAirQualityUseCase(point.latitude, point.longitude)
                    Log.d(TAG, "AQI result=$result")
                    emit(
                        when (result) {
                            is LoadResult.Success -> result.data
                            is LoadResult.Error -> AirQuality(value = null)
                        }
                    )
                }
            }
            .onEach { aqi -> _uiState.update { it.copy(liveAqi = aqi) } }
            .launchIn(viewModelScope)
    }

    /** Called as the map camera changes. Target is debounced before WAQI. */
    fun onCameraMoved(latitude: Double, longitude: Double, zoom: Float) {
        _uiState.update {
            it.copy(camera = MapCamera(latitude = latitude, longitude = longitude, zoom = zoom))
        }
        cameraTargets.tryEmit(GeoPoint(latitude, longitude))
    }

    /** After runtime location permission is granted. Denied is ignored by the UI. */
    fun onLocationPermissionGranted() {
        if (hasCenteredOnUser) return
        viewModelScope.launch {
            val location = deviceLocationProvider.lastKnownLocation()
            Log.d(TAG, "onLocationPermissionGranted: location=$location")
            if (location != null) {
                hasCenteredOnUser = true
                _moveCamera.trySend(location)
            }
        }
    }

    /**
     * Confirms the center pin as A then B. Book is handled by [onBook].
     */
    fun onConfirmPoint(latitude: Double, longitude: Double) {
        val action = _uiState.value.action
        val slot = when (action) {
            MapAction.SET_A -> LocationSlot.A
            MapAction.SET_B -> LocationSlot.B
            MapAction.BOOK -> return
        }
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = saveMapPointUseCase(
                slot = slot,
                latitude = latitude,
                longitude = longitude,
                airQuality = _uiState.value.liveAqi ?: AirQuality(value = null)
            )
            Log.d(TAG, "Save $slot at $latitude,$longitude result=$result")
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    /**
     * Clears A/B points, camera, and AQI so Screen 1 matches a fresh launch.
     */
    fun resetToDefault() {
        hasCenteredOnUser = false
        tripSelectionRepository.clear()
        val selection = tripSelectionRepository.selection.value
        _uiState.value = MapUiState(
            pointA = selection.pointA,
            pointB = selection.pointB,
            action = MapAction.SET_A
        )
        onLocationPermissionGranted()
    }

    /**
     * Posts A and B to `POST /books`. On success asks the UI to open Screen 3.
     * A/B stay set until system back from Screen 3 or 4.
     */
    fun onBook() {
        if (_uiState.value.action != MapAction.BOOK) return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = bookTripUseCase()
            Log.d(TAG, "Book result=$result")
            if (result is LoadResult.Success) {
                _navigateToBooking.trySend(Unit)
            }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    companion object {
        private const val TAG = "MapViewModel"
        const val CAMERA_AQI_DEBOUNCE_MS = 300L
    }
}
