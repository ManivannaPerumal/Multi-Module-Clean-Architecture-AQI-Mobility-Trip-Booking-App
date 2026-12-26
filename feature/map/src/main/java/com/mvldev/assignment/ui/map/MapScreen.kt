package com.mvldev.assignment.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.domain.model.AirQuality
import com.mvldev.assignment.domain.model.LocationSlot
import com.mvldev.assignment.domain.model.SavedLocation
import com.mvldev.assignment.ui.common.AqiBadge
import com.mvldev.assignment.ui.common.PrimaryButton
import com.mvldev.assignment.ui.common.SlotChip
import com.mvldev.assignment.ui.common.shimmer
import com.mvldev.assignment.ui.test.TestTags
import com.mvldev.assignment.ui.test.isRunningInUiTest
import com.mvldev.assignment.ui.preview.PreviewLocationA
import com.mvldev.assignment.ui.preview.PreviewLocationB
import com.mvldev.assignment.ui.preview.PreviewTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState

/**
 * Screen 1: AQI above the map, map in the remaining space, A/B panel below the map.
 */
@Composable
fun MapScreen(
    onOpenSlot: (LocationSlot) -> Unit,
    onPickCached: (LocationSlot) -> Unit,
    onBook: () -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val restoredCamera = uiState.camera
    val cameraPositionState = rememberCameraPositionState {
        position = if (restoredCamera != null) {
            CameraPosition.fromLatLngZoom(
                LatLng(restoredCamera.latitude, restoredCamera.longitude),
                restoredCamera.zoom
            )
        } else {
            CameraPosition.fromLatLngZoom(DEFAULT_MAP_LOCATION, DEFAULT_MAP_ZOOM)
        }
    }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.onLocationPermissionGranted()
        }
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            viewModel.onLocationPermissionGranted()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    BackHandler {
        viewModel.resetToDefault()
        activity?.moveTaskToBack(true)
    }

    LaunchedEffect(viewModel) {
        viewModel.navigateToBooking.collect { onBook() }
    }

    LaunchedEffect(viewModel) {
        viewModel.moveCamera.collect { point ->
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(point.latitude, point.longitude),
                    USER_LOCATION_ZOOM
                )
            )
        }
    }

    MapScreenContent(
        uiState = uiState,
        cameraPositionState = cameraPositionState,
        onCameraMoved = viewModel::onCameraMoved,
        onConfirmPoint = viewModel::onConfirmPoint,
        onOpenSlot = onOpenSlot,
        onPickCached = onPickCached,
        onRequestBook = viewModel::onBook
    )
}

@Composable
fun MapScreenContent(
    uiState: MapUiState,
    cameraPositionState: CameraPositionState,
    onCameraMoved: (Double, Double, Float) -> Unit,
    onConfirmPoint: (Double, Double) -> Unit,
    onOpenSlot: (LocationSlot) -> Unit,
    onPickCached: (LocationSlot) -> Unit,
    onRequestBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(cameraPositionState) {
        snapshotFlow { cameraPositionState.position }
            .collect { position ->
                onCameraMoved(
                    position.target.latitude,
                    position.target.longitude,
                    position.zoom
                )
            }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        AqiBadge(
            aqiText = uiState.liveAqi?.value?.toString()
                ?: stringResource(R.string.aqi_unknown),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.aqi_badge_height))
                .padding(horizontal = dimensionResource(R.dimen.spacing_small))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (LocalInspectionMode.current || isRunningInUiTest()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorResource(R.color.slot_chip_background))
                )
            } else {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(zoomControlsEnabled = false)
                )
            }
            CenterPin(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        BottomPanel(
            uiState = uiState,
            onSlotClick = { slot ->
                val location = if (slot == LocationSlot.A) uiState.pointA else uiState.pointB
                if (location == null) onPickCached(slot) else onOpenSlot(slot)
            },
            onPrimaryClick = {
                val target = cameraPositionState.position.target
                when (uiState.action) {
                    MapAction.BOOK -> onRequestBook()
                    MapAction.SET_A, MapAction.SET_B ->
                        onConfirmPoint(target.latitude, target.longitude)
                }
            }
        )
    }
}

@Composable
private fun CenterPin(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.icon_pin),
        contentDescription = stringResource(R.string.map_center_pin),
        modifier = modifier
            .size(dimensionResource(R.dimen.map_pin_size))
            .offset(y = dimensionResource(R.dimen.map_pin_tip_offset))
    )
}

@Composable
private fun BottomPanel(
    uiState: MapUiState,
    onSlotClick: (LocationSlot) -> Unit,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colorResource(R.color.map_panel_background),
        shadowElevation = dimensionResource(R.dimen.map_panel_elevation)
    ) {
        Row(
            modifier = Modifier
                .height(dimensionResource(R.dimen.map_panel_height))
                .padding(dimensionResource(R.dimen.spacing_medium)),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_medium)
            ),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.spacing_small)
                )
            ) {
                SlotRow(
                    label = stringResource(R.string.slot_a),
                    location = uiState.pointA,
                    onClick = { onSlotClick(LocationSlot.A) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(TestTags.MAP_SLOT_A)
                )

                SlotRow(
                    label = stringResource(R.string.slot_b),
                    location = uiState.pointB,
                    onClick = { onSlotClick(LocationSlot.B) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(TestTags.MAP_SLOT_B)
                )
            }
            PrimaryButton(
                text = stringResource(
                    when (uiState.action) {
                        MapAction.SET_A -> R.string.action_set_a
                        MapAction.SET_B -> R.string.action_set_b
                        MapAction.BOOK -> R.string.action_book
                    }
                ),
                onClick = onPrimaryClick,
                enabled = !uiState.isSaving,
                contentPadding = PaddingValues(
                    horizontal = dimensionResource(R.dimen.map_panel_button_padding_horizontal),
                    vertical = dimensionResource(R.dimen.map_panel_button_padding_vertical)
                ),
                modifier = Modifier
                    .width(dimensionResource(R.dimen.map_panel_button_width))
                    .fillMaxHeight()
                    .shimmer(enabled = uiState.isSaving)
                    .testTag(TestTags.MAP_PRIMARY_ACTION)
            )
        }
    }
}

@Composable
private fun SlotRow(
    label: String,
    location: SavedLocation?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val text = location?.displayLabel?.takeIf { it.isNotBlank() } ?: label
    SlotChip(
        text = text,
        onClick = onClick,
        modifier = modifier
    )
}

private val DEFAULT_MAP_LOCATION = LatLng(1.3521, 103.8198)
private const val DEFAULT_MAP_ZOOM = 12f
private const val USER_LOCATION_ZOOM = 15f

@Preview(showBackground = true)
@Composable
private fun MapScreenSetAPreview() {
    MapPreview(
        MapUiState(
            action = MapAction.SET_A,
            liveAqi = AirQuality(value = null)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun MapScreenSetBPreview() {
    MapPreview(
        MapUiState(
            pointA = PreviewLocationA,
            action = MapAction.SET_B,
            liveAqi = AirQuality(value = 42)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun MapScreenBookPreview() {
    MapPreview(
        MapUiState(
            pointA = PreviewLocationA,
            pointB = PreviewLocationB,
            action = MapAction.BOOK,
            liveAqi = AirQuality(value = 55)
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun MapScreenSavingPreview() {
    MapPreview(
        MapUiState(
            pointA = PreviewLocationA,
            pointB = PreviewLocationB,
            action = MapAction.BOOK,
            liveAqi = AirQuality(value = 55),
            isSaving = true
        )
    )
}

@Composable
private fun MapPreview(uiState: MapUiState) {
    PreviewTheme {
        MapScreenContent(
            uiState = uiState,
            cameraPositionState = rememberCameraPositionState(),
            onCameraMoved = { _, _, _ -> },
            onConfirmPoint = { _, _ -> },
            onOpenSlot = {},
            onPickCached = {},
            onRequestBook = {}
        )
    }
}
