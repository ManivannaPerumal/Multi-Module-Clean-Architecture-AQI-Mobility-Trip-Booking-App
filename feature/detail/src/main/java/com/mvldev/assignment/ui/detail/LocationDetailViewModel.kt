package com.mvldev.assignment.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.mvldev.assignment.domain.usecase.GetSavedLocationUseCase
import com.mvldev.assignment.domain.usecase.UpdateLocationNicknameUseCase
import com.mvldev.assignment.ui.navigation.AppRoute
import com.mvldev.assignment.ui.navigation.parseLocationSlot
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Screen 2 ViewModel. Reads A/B data from [GetSavedLocationUseCase] and writes
 * the optional nickname through [UpdateLocationNicknameUseCase].
 */
@HiltViewModel
class LocationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getSavedLocationUseCase: GetSavedLocationUseCase,
    private val updateLocationNicknameUseCase: UpdateLocationNicknameUseCase
) : ViewModel() {
    private val slot = parseLocationSlot(savedStateHandle.get<String>(AppRoute.SLOT_ARG))
    private val location = getSavedLocationUseCase(slot)

    private val _uiState = MutableStateFlow(
        LocationDetailUiState(
            slot = slot,
            location = location,
            nickname = location?.nickname.orEmpty()
        )
    )
    val uiState: StateFlow<LocationDetailUiState> = _uiState.asStateFlow()

    fun onNicknameChange(value: String) {
        _uiState.update {
            it.copy(nickname = value.take(UpdateLocationNicknameUseCase.MAX_LENGTH))
        }
    }

    fun onConfirm() {
        updateLocationNicknameUseCase(slot, _uiState.value.nickname)
    }
}
