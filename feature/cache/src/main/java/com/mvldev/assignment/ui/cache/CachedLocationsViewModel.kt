package com.mvldev.assignment.ui.cache

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mvldev.assignment.domain.error.LoadResult
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.domain.usecase.ApplyCachedLocationUseCase
import com.mvldev.assignment.domain.repository.LocationCacheRepository
import com.mvldev.assignment.ui.navigation.AppRoute
import com.mvldev.assignment.ui.navigation.parseLocationSlot
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Screen 5 ViewModel. Lists cached locations and assigns the tapped one to A or B.
 */
@HiltViewModel
class CachedLocationsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    locationCacheRepository: LocationCacheRepository,
    private val applyCachedLocationUseCase: ApplyCachedLocationUseCase
) : ViewModel() {
    val slot = parseLocationSlot(savedStateHandle.get<String>(AppRoute.SLOT_ARG))
    val locations: StateFlow<List<SavedLocation>> = locationCacheRepository.locations

    private val _navigateBack = Channel<Unit>(Channel.BUFFERED)
    val navigateBack: Flow<Unit> = _navigateBack.receiveAsFlow()

    fun onSelect(location: SavedLocation) {
        viewModelScope.launch {
            val result = applyCachedLocationUseCase(
                slot = slot,
                latitude = location.point.latitude,
                longitude = location.point.longitude
            )
            if (result is LoadResult.Success) {
                _navigateBack.trySend(Unit)
            }
        }
    }
}
