# NextIn

NextIn is a virtual queue app for customers and business staff, built with Kotlin, Jetpack Compose, and Material 3. Customers can join queues, check their wait times and confirm their arrival, while staff can manage waiting parties and restaurant seating. Queues for registered businesses are shared across devices using Firebase

## Features

- Welcome screen with customer and staff options
- Customer screens to browse businesses, view details, and join a queue
- Queue status with position, estimated wait time, and grace-period countdown
- Staff sign-in and dashboard to manage queues, add walk-ins, and call the next party
- First-come, first-served queue management and seating rules
- Arrival confirmation and grace-period handling
- Shared queues using Firebase Authentication and Firestore
- Local queue caching with Room
- Notifications when it's your turn, 60 seconds before the grace period ends, when it ends, and when removed from the queue
- Scheduled grace-period reminders while the app is in the background
- Nearby places and place search using the Google Places API
- Business category filtering to prevent unsupported places from being treated as queue-enabled businesses
- - Category specific icons for businesses found through Google Places
- Directions to businesses using an external mapping application
- Recently viewed businesses
- Local demonstration queues for supported businesses found through Google Places
- Nearby businesses sorted by distance from the customer's location
- Business search results ranked by name relevance and distance when location is available
- QR codes and deep links that open a business's join form
- Wear OS companion app that displays the customer's queue status
- Redesigned UI with light and dark mode support
- Unit tests and a Compose UI test

## Supported businesses

- Restaurants and fast food establishments
- Cafés and coffee shops
- Bubble tea and juice bars
- Bakeries and dessert shops
- Ice cream shops
- Hair salons and barbershops
- Nail and beauty salons
- Spas and massage centres

Businesses found through Google Places that aren't registered with NextIn use local demonstration queues. These queues aren't connected to the actual businesses and aren't shared across devices

## Architecture

- Jetpack Compose and Navigation Compose handle the screens and user interactions
- QueueViewModel and StateFlow manage the UI state
- Kotlin coroutines handle asynchronous operations
- Firestore stores the shared queues, and Room keeps a local copy on each phone
- DataStore stores user preferences and recently viewed businesses
- Firebase Authentication and Firestore security rules manage access to queue data
- QueueNotifier shows notifications, and AlertScheduler sets alarms for the grace period
- PlacesRepository uses the Google Places API to find nearby places and search for businesses
- LocationProvider retrieves the customer's location when permission is granted
- PhoneQueueSync sends the queue status to the watch using the Wear OS Data Layer

See the [architecture diagram](ARCHITECTURE.md) for the data flow

## Open and run

1. Open the NextIn project in Android Studio
2. Use Android Studio's embedded JDK and install Android SDK 35
3. To enable Nearby Places, add `PLACES_API_KEY=your_key` to `local.properties` in the project root
4. Sync Gradle, select the `app` configuration, and run it on a phone emulator
5. To run the companion app, pair a Wear OS emulator with the phone emulator and run the `wear` configuration on the watch

The Places API key isn't in the repository because we made Git ignore `local.properties`. Without the key the app still runs but Google Places business discovery won't load. The API key and setup instructions have been provided separately

Build both modules from the project root:

```bash
./gradlew :app:assembleDebug :wear:assembleDebug
```

## Tests

The tests cover:

- Queue joining and leaving
- Input validation and party size limits
- FCFS and table-fit seating rules
- Staff queue operations and walk-ins
- Arrival confirmation and grace period handling
- Notification scheduling
- Room persistence and data mapping
- Handling failed database operations

Run the phone unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

Start a phone emulator and run the Compose UI test:

```bash
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.example.nextin.JoinQueueFlowTest
```

Verified results: 68 unit tests passed. The Compose UI test passed on Android 17 (API 37) and verified that entering a name and party size creates a waiting queue entry

## Demo setup

### Staff demo login

Open NextIn and select **Staff**. The Olive & Ember demo login is shared privately with the instructor. To test the shared queue, join Olive & Ember in customer mode on a second device.

This account can be used to manage the queue, add walk-ins, call the next party and manage restaurant seating. Use the same business on the customer and staff phones during the demo

### Firestore rules

We manage the deployed rules in the Firebase Console

### Live QR scan

Display [Olive-Ember-QR.png](Olive-Ember-QR.png) on another screen and scan it from NextIn. The code opens the Olive & Ember join form

To open the same join form from a terminal with the phone emulator running:

```bash
adb shell am start -a android.intent.action.VIEW -d "nextin://join/olive-ember"
```

## Limitations

NextIn uses local alarms for scheduled grace period reminders. Server-initiated notifications through Firebase Cloud Messaging are future work

Other follow-up work includes:

- Shared queues for businesses that aren't registered with NextIn
- Support for additional business categories (government services, clinics, etc.)
- More UI tests and accessibility improvements

## Project milestones

### Project Update 1

The first version was a working local queue system, connecting the Compose screens, ViewModel, repository, and Room database. Customer and staff queue flows were implemented, and local persistence was manually verified

### Project Update 2

The team added shared queues through Firebase, Google Places, QR joining, the Wear OS companion, and queue notifications

### Final Project

The final version includes a redesigned UI, recently viewed businesses, business category filtering, distance-based sorting, category-specific icons and directions. Customers can discover supported businesses through Google Places and try local demonstration queues for businesses that aren't registered with NextIn

## Attribution and licenses

- Jetpack Compose and Room are part of AndroidX. [AndroidX license](https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt)
- Authentication and Firestore use the Firebase Android SDK. [SDK license](https://github.com/firebase/firebase-android-sdk/blob/main/LICENSE)
- Nearby search uses the Places SDK for Android. [Places SDK policies and attribution](https://developers.google.com/maps/documentation/places/android-sdk/policies)

## Responsible AI usage

Lecture slides, ChatGPT, and Claude were used for our app, specifically for:

- Kotlin syntax and Jetpack Compose
- Parts of code for feature implementations, like Google Places, QR code scanning, Firebase, and notifications
- Slides and a sample Wear OS integration from GitHub
- Testing scripts and debugging issues

AI usage was reviewed and each module's functions' purpose and behaviour was understood. Generated code was heavily modified and adapted to fit our app but the design decisions and project requirements were solely ours.

Suchir used Codex to troubleshoot the Compose UI test on API 37 and draft the architecture diagram. Namratha used ChatGPT for syntax assistance and a GitHub repository to implement her features.

## Contributions

- **Namratha:** Initial architecture, navigation, nearby places, QR, Wear OS, business category filtering, distance-based sorting, category-specific icons, directions, recently viewed businesses and UI improvements
- **Suchir:** Initial customer and staff UI screens and queue workflows, integrated Firebase Auth, Firestore, and Room, and added queue unit tests and the Compose join-flow test.
- **Vijay:** Notifications, grace-period reminders and alarms, watch expiry sync, UI redesign and refinements, app icon and logo, Nearby improvements, staff dashboard suggestions, QR camera access prompt, backup demo videos, testing and bug fixes

## Final report

The final project report covers the application architecture, technical implementation, testing, quality, security, accessibility and responsible AI usage.

[NextIn Final Report](NextIn_Final_Report.pdf)
