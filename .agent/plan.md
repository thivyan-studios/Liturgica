# Project Plan

Liturgica: A Catholic calendar app that can take an ICS link and display events, acting as a normal Catholic Calendar. The app should follow Material Design 3, have full edge-to-edge display, a vibrant and energetic color scheme, and an adaptive app icon. The event details description should support HTML formatting using HtmlCompat.

## Project Brief

# Project Brief: Liturgica

Liturgica is a vibrant and energetic Catholic calendar application designed to keep users connected to the liturgical year. By integrating external ICS feeds, the app provides a seamless way to view feasts, fasts, and daily observances within a modern, highly adaptive interface.

## Features
1. **ICS Feed Sync**: Allows users to provide a custom ICS link to fetch and display liturgical events dynamically.
2. **Liturgical Calendar Dashboard**: A comprehensive view of the Catholic calendar, highlighting upcoming celebrations and liturgical seasons.
3. **HTML-Rich Event Details**: Provides detailed information for each event with support for HTML formatting (using `HtmlCompat`) to ensure descriptions maintain their intended style and structure.
4. **Adaptive Scaffolding**: A fully responsive interface that utilizes list-detail panes to optimize the experience across mobile, foldable, and tablet devices.

## High-Level Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material Design 3 with full Edge-to-Edge support)
- **Navigation**: Jetpack Navigation 3 (State-driven)
- **Adaptive Strategy**: Compose Material Adaptive library
- **Concurrency**: Kotlinx Coroutines & Flow
- **Network**: Retrofit & OkHttp (for fetching calendar data)
- **Text Rendering**: `HtmlCompat` for processing rich HTML event descriptions

## Implementation Steps
**Total Duration:** 1h 4m 45s

### Task_1_DataLayer: Implement the data models, Room database for caching, and the ICS parser/fetcher logic using Retrofit.
- **Status:** COMPLETED
- **Duration:** 9m 33s

### Task_2_Dashboard: Implement Navigation 3 and the Dashboard UI to display the liturgical calendar and allow ICS URL input.
- **Status:** COMPLETED
- **Duration:** 25m 49s

### Task_3_AdaptiveUI: Implement the Event Details screen and integrate Material 3 adaptive layouts for multi-pane support on larger screens.
- **Status:** COMPLETED
- **Duration:** 8m 53s

### Task_4_MarkdownSupport: Integrate Markdown parsing and rendering for liturgical event descriptions in the Event Details screen.
- **Status:** COMPLETED
- **Duration:** 10m 58s

### Task_5_HtmlSupport: Implement HTML support for liturgical event descriptions in the Event Details screen using HtmlCompat.
- **Status:** COMPLETED
- **Duration:** 9m 28s

### Task_6_ThemingAndVerification: Apply vibrant Material 3 theme, create adaptive icon, and perform final verification of app stability.
- **Status:** COMPLETED
- **Duration:** 4s

### Task_7_SharedElementTransition: Implement Shared Element Transitions between the Dashboard and Event Details screens.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Clicking an event card triggers a 'shared bounds' expansion into the Details screen.
  - Navigating back 'minimizes' the details view back into the original card.
  - The transition is smooth and follows Material 3 motion guidelines.
- **StartTime:** 2026-06-18 17:49:57 SAST

