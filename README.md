# Shaale-Vikas

Shaale-Vikas is an offline-first Android community support app for rural school infrastructure needs. It helps school teams, supporters, alumni groups, and volunteers browse verified school needs, review campaign progress, pledge funds or materials, follow local updates, and use manual improvement suggestions without requiring cloud services.

The app is built as a Kotlin MVP with Jetpack Compose, Material 3, MVVM, Hilt, Navigation Compose, DataStore preferences, and local in-memory repositories.

## Highlights

- Role-based onboarding for supporters, teachers, alumni, volunteers, and school leaders.
- School dashboard with impact stats, urgent needs, progress summaries, and recent updates.
- Need discovery with categories, priorities, funding progress, and local campaign stories.
- Need detail pages with pledges, comments, milestones, and transparent progress tracking.
- Add-need flow for manually listing classroom, roof, toilet, water, and smart classroom needs.
- Community feed for support activity, comments, and pledge visibility.
- Profile area with supported schools, badges, pledged amount, and volunteer hours.
- Notifications for milestones, completed needs, new needs, and pledge activity.
- Settings backed by DataStore for role, school, language, dark mode, and notification preferences.
- Manual insights repository with fixed, offline planning and transparency suggestions.

## Tech Stack

- Kotlin
- Android Gradle Plugin 8.13.2
- Jetpack Compose with Material 3
- AndroidX Navigation Compose
- Hilt dependency injection
- Kotlin coroutines and Flow
- DataStore Preferences
- Coil Compose
- Clean Architecture-style package organization

## Project Structure

```text
app/src/main/java/com/shaalevikas/app
  ShaaleVikasApp.kt              Hilt application entry point
  MainActivity.kt                Compose entry point and root ViewModel wiring
  data/
    local/LocalDataProvider.kt   Demo schools, needs, pledges, updates, comments, and insights
    preferences/                 DataStore-backed user settings
    repository/                  Local repository implementations
  di/
    AppModule.kt                 Hilt bindings for repositories and use cases
  domain/
    model/                       App models for schools, needs, pledges, users, and notifications
    repository/                  Repository contracts
    usecase/                     Dashboard stat aggregation
  navigation/
    Routes.kt                    Route definitions
    ShaaleVikasRoot.kt           Navigation graph and bottom navigation
  presentation/
    */                           ViewModels and UI state for each feature area
  ui/
    components/                  Shared Compose components
    screens/                     Feature screens
    theme/                       Material theme, colors, and typography
  util/
    Formatters.kt                Currency, date, and progress formatting helpers
```

## Core Screens

1. Splash
2. Role selection
3. Onboarding
4. Home dashboard
5. Community feed
6. Need details
7. Add need
8. Progress tracking
9. Notifications
10. Manual insights
11. Profile
12. Settings

## Data Model

The current MVP runs with local sample data and user preferences only.

```text
Dashboard stats = selected school needs + pledges + progress updates
Need progress = collected amount / estimated cost
Priority ordering = urgent > high > medium > low
Milestones = progress updates with percentage markers
```

Schools, needs, pledges, comments, progress updates, notifications, and manual insights are served by local repositories. Preferences such as selected role, selected school, language, dark mode, notification settings, and onboarding completion are stored with DataStore.

## Manual Insights

The Insights screen provides fixed offline recommendations for repair planning, community engagement, and campaign transparency. This build intentionally does not call an online AI service, so the app remains useful without API keys, Firebase, Google Sign-In, or backend setup.

## Getting Started

### Prerequisites

- Android Studio
- JDK 17
- Android SDK with compile SDK 36
- An emulator or Android device running Android 8.0 or newer

### Run The App

1. Open this folder in Android Studio.
2. Let Gradle sync finish.
3. Select an emulator or physical device.
4. Run the `app` configuration.

### Command Line Build

```powershell
.\gradlew.bat assembleDebug
```

## Configuration

- Minimum SDK: 26
- Compile SDK: 36
- Target SDK: 36
- Application ID: `com.shaalevikas.app`
- Local-only data: yes
- Cloud backend: none
- Authentication: none

## Typical Workflow

1. Choose a role and complete onboarding.
2. Select a school to support.
3. Review urgent needs, campaign progress, and school impact stats.
4. Open a need to inspect the story, pledge status, comments, and milestones.
5. Add a new infrastructure need when a school team identifies one.
6. Track progress updates and notifications.
7. Review manual insights for practical planning and transparency steps.

## Data And Privacy

- Campaign and school data in this MVP are local demo records.
- User settings are stored locally with DataStore.
- No API keys, online AI services, analytics SDKs, Firebase, authentication, or remote database are included.
- Signing keys and local configuration files should stay outside version control.

## Current Status

Shaale-Vikas is an MVP focused on rural school infrastructure support, manual campaign tracking, and transparent community updates. Good next steps would be persistent local storage for campaign data, photo upload support, exportable reports, and an optional backend for verified school submissions.
