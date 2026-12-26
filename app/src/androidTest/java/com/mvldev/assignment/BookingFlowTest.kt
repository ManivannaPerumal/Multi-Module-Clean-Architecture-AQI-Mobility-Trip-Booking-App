package com.mvldev.assignment

import android.Manifest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.testing.FakeAirQualityRepository
import com.mvldev.assignment.testing.FakeBookingRepository
import com.mvldev.assignment.testing.FakeDeviceLocationProvider
import com.mvldev.assignment.testing.FakeGeocodeRepository
import com.mvldev.assignment.testing.FakeLocationCacheRepository
import com.mvldev.assignment.testing.FakeTripSelectionRepository
import com.mvldev.assignment.ui.test.TestTags
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end Compose flow: Map → Book → Booking → History, plus cache and nickname
 * branches. Repositories are Hilt fakes from [com.mvldev.assignment.di.TestRepositoryModule].
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class BookingFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var geocodeRepository: FakeGeocodeRepository

    @Inject
    lateinit var airQualityRepository: FakeAirQualityRepository

    @Inject
    lateinit var bookingRepository: FakeBookingRepository

    @Inject
    lateinit var tripSelectionRepository: FakeTripSelectionRepository

    @Inject
    lateinit var locationCacheRepository: FakeLocationCacheRepository

    @Inject
    lateinit var deviceLocationProvider: FakeDeviceLocationProvider

    @Before
    fun setUp() {
        hiltRule.inject()
        resetFakes()
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForIdle()
    }

    @Test
    fun booksTripFromMapAndShowsItInHistory() {
        val setA = string(R.string.action_set_a)
        val setB = string(R.string.action_set_b)
        val book = string(R.string.action_book)
        val totalCount = string(R.string.history_total_count)
        val totalPrice = string(R.string.history_total_price)

        waitForPrimaryAction(setA)
        clickPrimaryAction()
        waitForPrimaryAction(setB)
        composeRule.onAllNodesWithText(PLACE_NAME).onFirst().assertIsDisplayed()

        clickPrimaryAction()
        waitForPrimaryAction(book)

        clickPrimaryAction()
        composeRule.waitUntilNodeWithTag(TestTags.BOOKING_CONFIRM)
        composeRule.onAllNodesWithText(PLACE_NAME).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(PRICE).assertIsDisplayed()

        composeRule.onNodeWithTag(TestTags.BOOKING_CONFIRM).performClick()
        composeRule.waitUntilNodeWithTag(TestTags.HISTORY_LIST)
        composeRule.onNodeWithText(totalCount).assertIsDisplayed()
        composeRule.onNodeWithText(totalPrice).assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.HISTORY_ROW).assertIsDisplayed()
        composeRule.onAllNodesWithText(PLACE_NAME).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(PRICE).assertIsDisplayed()
    }

    @Test
    fun emptySlotOpensEmptyCache() {
        waitForPrimaryAction(string(R.string.action_set_a))
        composeRule.onNodeWithTag(TestTags.MAP_SLOT_A).performClick()
        composeRule.waitUntilText(string(R.string.cache_empty))
        composeRule.onNodeWithText(string(R.string.cache_empty)).assertIsDisplayed()
    }

    @Test
    fun nicknameOnDetailUpdatesMapSlot() {
        waitForPrimaryAction(string(R.string.action_set_a))
        clickPrimaryAction()
        waitForPrimaryAction(string(R.string.action_set_b))

        composeRule.onNodeWithTag(TestTags.MAP_SLOT_A).performClick()
        composeRule.waitUntilNodeWithTag(TestTags.DETAIL_NICKNAME)
        composeRule.onNodeWithTag(TestTags.DETAIL_NICKNAME).performTextInput(NICKNAME)
        composeRule.onNodeWithTag(TestTags.DETAIL_CONFIRM).performClick()

        waitForPrimaryAction(string(R.string.action_set_b))
        composeRule.onNodeWithText(NICKNAME).assertIsDisplayed()
    }

    private fun resetFakes() {
        geocodeRepository.address = PLACE_NAME
        geocodeRepository.error = null
        geocodeRepository.unexpectedError = null
        geocodeRepository.requestedPoints.clear()
        airQualityRepository.aqi = 50
        airQualityRepository.delayMs = 0
        airQualityRepository.error = null
        airQualityRepository.requestedPoints.clear()
        bookingRepository.error = null
        bookingRepository.nextBooking = null
        bookingRepository.books = emptyList()
        bookingRepository.setLatest(null)
        tripSelectionRepository.clear()
        locationCacheRepository.clear()
        deviceLocationProvider.location = null
    }

    private fun string(id: Int): String = composeRule.activity.getString(id)

    private fun clickPrimaryAction() {
        composeRule.onNodeWithTag(TestTags.MAP_PRIMARY_ACTION).performClick()
    }

    private fun waitForPrimaryAction(label: String) {
        composeRule.waitUntil(TIMEOUT_MS) {
            composeRule.onAllNodesWithTag(TestTags.MAP_PRIMARY_ACTION)
                .fetchSemanticsNodes()
                .any { node ->
                    val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty()
                    val enabled = SemanticsProperties.Disabled !in node.config
                    enabled && texts.any { it.text == label }
                }
        }
    }

    private companion object {
        const val PLACE_NAME = "Marina Bay"
        const val NICKNAME = "home"
        const val PRICE = "100"
        const val TIMEOUT_MS = 5_000L
    }
}

private fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.waitUntilNodeWithTag(
    tag: String,
    timeoutMs: Long = 5_000L
) {
    waitUntil(timeoutMs) {
        onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
}

private fun AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity>.waitUntilText(
    text: String,
    timeoutMs: Long = 5_000L
) {
    waitUntil(timeoutMs) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}
