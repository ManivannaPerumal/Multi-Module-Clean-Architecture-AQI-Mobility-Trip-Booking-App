# AndroidApp

An end-to-end Android application built with **Jetpack Compose** and **Clean Architecture** for selecting map points (Slot A & Slot B), displaying real-time Air Quality Index (AQI) and reverse-geocoded place names, booking rides/trips, and viewing trip history.

The project is structured as a multi-module Gradle project adhering to strict architectural boundaries: `:core:domain` has zero Android dependencies, feature modules are completely decoupled from each other and from `:core:data`, and `:app` serves as the application entry point and DI shell.

---

## Table of Contents

- [Features](#features)
- [Architecture & Module Boundaries](#architecture--module-boundaries)
- [Versions & Dependencies Specification](#versions--dependencies-specification)
- [Prerequisites & Requirements](#prerequisites--requirements)
- [Getting Started & Configuration](#getting-started--configuration)
- [Build & Run Commands](#build--run-commands)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Development Conventions](#development-conventions)
- [Troubleshooting](#troubleshooting)
- [License](#license)

---

## Features

- **Map Screen (`:feature:map`)**
  - Interactive Google Map with live camera target tracking.
  - Real-time Air Quality Index (AQI) badge and reverse-geocoded location header for camera target.
  - Slot selection workflow: Set Slot A (Origin), Set Slot B (Destination), or tap empty slots to restore cached locations.
  - Direct transition to location details or booking screen once origin/destination are selected.

- **Location Detail Screen (`:feature:detail`)**
  - Detailed view for a selected map point showing coordinates, address, and live AQI status.
  - Ability to assign, edit, or clear custom location nicknames (e.g., "Home", "Work").

- **Cached Locations Screen (`:feature:cache`)**
  - List of previously searched map points available for fast reuse when populating an empty origin/destination slot.

- **Booking Screen (`:feature:booking`)**
  - Origin & Destination trip summary with distance/price calculations processed via mock server API (`POST /books`).
  - Confirmation step that persists the completed trip to booking history.

- **History Screen (`:feature:history`)**
  - Monthly trip history (`GET /books`) showing total completed trips, overall expenditure, and trip details.
  - Restores origin and destination points back onto the map screen when a history row is tapped.

---

## Architecture & Module Boundaries

The project strictly follows Clean Architecture and feature-by-layer modularization:

```
:app
 ├── :feature:map
 ├── :feature:detail
 ├── :feature:booking
 ├── :feature:history
 ├── :feature:cache
 ├── :core:ui
 └── :core:data
      └── :core:domain
```

### Module Responsibilities

| Module | Type | Description |
|---|---|---|
| `:core:domain` | Kotlin JVM | Domain Models (`Booking`, `GeoPoint`, `AirQuality`), Repository Interfaces, Use Cases (`BookTripUseCase`, `RestoreBookingUseCase`, `GetAirQualityUseCase`, etc.), and Domain Errors. **Zero Android dependencies.** |
| `:core:data` | Android Library | Repository Implementations, Retrofit & OkHttp API clients (WAQI API, BigDataCloud API, Books API with in-process mock interceptors), Fused Location Provider, and Hilt modules. |
| `:core:ui` | Android Library | Design system, Material 3 theme (`Color.kt`, `Type.kt`, `Theme.kt`), shared Compose components (`AqiBadge`, `LocationHeader`, `SlotChip`, `PrimaryButton`, `Shimmer`), `AppRoute` navigation contracts, and `TestTags`. |
| `:core:testing` | Kotlin JVM | Reusable fake repository implementations (`FakeAirQualityRepository`, `FakeBookingRepository`, `FakeGeocodeRepository`, `FakeLocationCacheRepository`, `FakeTripSelectionRepository`, `FakeDeviceLocationProvider`) for unit and integration testing. |
| `:feature:*` | Android Library | Isolated feature screens (`:map`, `:detail`, `:booking`, `:history`, `:cache`). Encapsulates Compose UI, Hilt ViewModel, Navigation builder, and StateFlow contracts. Features depend **only** on `:core:domain` and `:core:ui`. |
| `:app` | Android Application | Root application shell configuring Hilt graph, `MainActivity`, `AppNavGraph`, secrets injection, and manifest configuration. |

---

## Versions & Dependencies Specification

### Build System & Tooling
| Component | Version | Description |
|---|---|---|
| **Android Studio** | Ladybug / 2024.1+ / 2026.1+ | Recommended IDE |
| **Gradle** | 9.4.1 | Build tool distribution |
| **Android Gradle Plugin (AGP)** | 9.2.1 | Android build plugin |
| **Kotlin** | 2.2.10 | Programming language & Compose compiler |
| **KSP** | 2.3.9 | Kotlin Symbol Processing |
| **Java / JDK** | 17 | Target Java version |

### Android SDK Specification
| Property | Version | Notes |
|---|---|---|
| **Compile SDK** | 37 | Android 16 |
| **Target SDK** | 37 | Android 16 |
| **Min SDK** | 24 | Android 7.0 |

### Dependencies & Libraries
| Library / Plugin | Version | Purpose |
|---|---|---|
| **Compose BOM** | 2026.02.01 | Jetpack Compose Bill of Materials |
| **Activity Compose** | 1.13.0 | Compose activity integration |
| **Navigation Compose** | 2.9.6 | Type-safe Jetpack Navigation |
| **Lifecycle & ViewModel** | 2.11.0 | ViewModel & Compose Lifecycle integration |
| **Core KTX** | 1.19.0 | AndroidX core Kotlin extensions |
| **Hilt (Dagger)** | 2.60.1 | Dependency Injection framework |
| **Hilt Navigation Compose** | 1.3.0 | Hilt ViewModel injection for Navigation |
| **Retrofit** | 2.11.0 | REST API HTTP client |
| **OkHttp** | 4.12.0 | Underlying HTTP client & logging interceptors |
| **Moshi** | 1.15.2 | JSON parsing library |
| **Kotlinx Coroutines** | 1.10.2 | Asynchronous reactive flow management |
| **Google Maps Compose** | 8.1.0 | Compose bindings for Google Maps SDK |
| **Play Services Location** | 21.3.0 | Fused Location Provider |
| **Maps Secrets Plugin** | 2.0.1 | Gradle plugin for secure property injection |
| **Kover Plugin** | 0.9.1 | Code coverage tool |

### Testing Libraries
| Library | Version | Purpose |
|---|---|---|
| **JUnit 4** | 4.13.2 | Unit testing framework |
| **AndroidX JUnit Ext** | 1.3.0 | Android JUnit test extension |
| **Espresso Core** | 3.7.0 | Android UI test assertions |
| **Turbine** | 1.2.1 | Testing library for Kotlin Flows |
| **AndroidX Test Rules** | 1.7.0 | Android test execution rules |

---

## Prerequisites & Requirements

- **Android Studio:** Ladybug / 2024.1+ / 2026.1+ (or JDK 17+ with Gradle CLI)
- **Android SDK:** Compile SDK 37, Min SDK 24
- **Java / Kotlin:** Java 17, Kotlin 2.2.10
- **Device / Emulator:** Android 7.0+ (API 24+) with Google Play Services (required for Google Maps rendering)

---

## Getting Started & Configuration

### 1. Clone the Repository

```bash
git clone <repository-url>
cd AndroidApp
```

### 2. Configure Secrets

Copy `secrets.defaults.properties` to `secrets.properties` in the **project root** directory:

```properties
MAPS_API_KEY=your_google_maps_sdk_key
WAQI_TOKEN=your_waqi_token
BDC_API_KEY=your_bigdatacloud_key
```

| Property | Description |
|---|---|
| `MAPS_API_KEY` | Google Maps SDK key (injected into `:app` manifest via Maps Secrets plugin) |
| `WAQI_TOKEN` | Token for the [World Air Quality Index (WAQI) API](https://aqicn.org/api/) |
| `BDC_API_KEY` | Key for the [BigDataCloud Reverse Geocoding API](https://www.bigdatacloud.com/) |

*Note: `secrets.defaults.properties` provides placeholder values allowing the project to compile out of the box.*

### 3. Sync & Build in Android Studio

1. Open the project in Android Studio.
2. Select **File → Sync Project with Gradle Files**.
3. Select the `app` run configuration and click **Run**.

---

## Build & Run Commands

### Gradle Build Targets

```bash
# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK
./gradlew :app:assembleRelease

# Install Debug APK on connected device
./gradlew :app:installDebug
```

### Application Specifications

| Property | Value |
|---|---|
| Application ID | `com.mvldev.assignment` |
| Minimum SDK | 24 (Android 7.0) |
| Compile SDK | 37 (Android 16) |
| Target SDK | 37 |
| Permissions | `INTERNET`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` |

---

## Testing

The project includes unit tests for use cases, repositories, DTO mappers, and ViewModels, as well as an end-to-end Compose UI instrumentation test suite.

### Test Execution Summary

| Test Suite / Module | Type | Passing Tests | Status |
|---|---|---|---|
| `:core:domain` | Use Cases & Models Unit Tests | 32 / 32 | ✅ PASSED |
| `:core:data` | Repositories & API Mappers Unit Tests | 43 / 43 | ✅ PASSED |
| `:feature:*` | ViewModel & Screen Unit Tests | 24 / 24 | ✅ PASSED |
| `:app` (`BookingFlowTest.kt`) | End-to-End UI Instrumentation Tests | 3 / 3 | ✅ PASSED |
| **Total** | | **102 / 102** | **✅ ALL PASSED** |

### Running Unit Tests

To run unit tests across all modules:

```bash
./gradlew test
```

To run unit tests for specific modules:

```bash
./gradlew :core:domain:test
./gradlew :core:data:test
./gradlew :feature:map:test
./gradlew :feature:detail:test
./gradlew :feature:booking:test
./gradlew :feature:history:test
./gradlew :feature:cache:test
```

### Running Instrumentation (UI) Tests

Instrumentation tests run on a connected Android device or emulator (API 24+):

```bash
./gradlew :app:connectedDebugAndroidTest
```

#### Key Instrumented Scenarios (`BookingFlowTest.kt` in `:app`)

- `booksTripFromMapAndShowsItInHistory`: Complete end-to-end trip creation flow (Map → Set Point A & B → Book → Confirmation → History verification).
- `emptySlotOpensEmptyCache`: Verifies that tapping an unselected slot opens the cache screen when no cached locations exist.
- `nicknameOnDetailUpdatesMapSlot`: Verifies updating a point's nickname on the detail screen reflects immediately on the map slot.

### Code Coverage Reports

Generate aggregated code coverage HTML and XML reports using Kover:

```bash
./gradlew koverHtmlReport
./gradlew koverXmlReport
```

Reports will be generated at: `build/reports/kover/html/index.html`

---

## Project Structure

```
AndroidApp/
├── app/                      # Application module (NavGraph, Hilt setup, MainActivity)
├── build-logic/              # Gradle convention plugins for shared build configuration
│   └── convention/
├── core/
│   ├── data/                 # Networking, Repositories, Location, Data Sources
│   ├── domain/               # Domain Models, Use Cases, Repository Interfaces
│   ├── testing/              # Reusable fake repositories and test utilities
│   └── ui/                   # Material 3 Theme, shared UI components, AppRoute
├── feature/
│   ├── booking/              # Trip booking screen & ViewModel
│   ├── cache/                # Saved/cached locations screen & ViewModel
│   ├── detail/               # Selected location detail & nickname editing
│   ├── history/              # Trip history & restore functionality
│   └── map/                  # Google Maps integration & AQI overlay
├── gradle/
│   └── libs.versions.toml    # Centralized dependency catalog
├── secrets.defaults.properties
└── README.md
```

---

## Development Conventions

1. **Dependency Rules:**
   - Feature modules rely **only** on `:core:ui` and `:core:domain`.
   - Feature modules **must not** depend on `:core:data` or on other feature modules.
   - Only `:app` depends on `:core:data` (for Hilt graph assembly) and all feature modules.
2. **Domain Isolation:**
   - `:core:domain` is pure Kotlin and contains **no** Android Framework or UI dependencies.
3. **Compatibility:**
   - Includes `<uses-library android:name="org.apache.http.legacy" android:required="false" />` in manifest to ensure Google Maps Dynamite module compatibility on Android 9+ (API 28+) devices.

---

## Troubleshooting

| Issue | Cause & Resolution |
|---|---|
| Map tile is blank | Ensure `MAPS_API_KEY` in `secrets.properties` is valid and restricted to `com.mvldev.assignment`. |
| AQI or address missing | `WAQI_TOKEN` and `BDC_API_KEY` are required for live data feeds in debug builds. |
| Gradle sync failures | Ensure JDK 17+ is selected in Android Studio (**Settings → Build, Execution, Deployment → Build Tools → Gradle**). |
| `NoClassDefFoundError: ProtocolVersion` on API 28+ | Already resolved via `<uses-library android:name="org.apache.http.legacy" android:required="false" />` in `:app` and `:feature:map` manifests. |

---

## License

Private assignment submission. All rights reserved.
