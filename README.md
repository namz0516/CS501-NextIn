# NextIn

NextIn is a virtual queue app for customers and business staff, built with Kotlin,
Jetpack Compose, and Material 3. Customers can join queues, check their wait
times, and confirm their arrival. Staff can manage waiting parties and restaurant
seating. Queues are shared across devices using Firebase.

## Features

- Customer screens to browse businesses, view details, and join a queue
- Queue status with position, estimated wait time, and grace-period countdown
- Staff sign-in and dashboard to manage queues, add walk-ins, and call the next party
- First-come, first-served queue management and seating rules
- Arrival confirmation and grace-period handling
- Shared queues using Firebase Authentication and Firestore
- Local queue caching with Room
- Notifications when it is your turn, when the grace period is about to end or
  has ended, and when you are removed from the queue
- Scheduled grace-period reminders while the app is in the background
- Nearby places and place search using the Google Places API
- QR codes and deep links that open a business's join form
- Wear OS companion app that displays the customer's queue status

## Architecture

Jetpack Compose and Navigation Compose handle screens and navigation.
`QueueViewModel` exposes UI state through `StateFlow`. Firestore stores shared
queue data, and Room keeps a local cache on the phone. `QueueNotifier` displays
notifications, and `AlertScheduler` schedules grace-period reminders.
`PlacesRepository` handles Google Places searches. `PhoneQueueSync` sends queue
status to the watch through the Wear OS Data Layer.

See the [architecture diagram](ARCHITECTURE.md) for the data flow.

## Open and run

1. Open the NextIn project in Android Studio.
2. Use Android Studio's embedded JDK and install Android SDK 35.
3. To enable Nearby Places, add `PLACES_API_KEY=your_key` to `local.properties`
   in the project root. Keep this file out of Git. The rest of the app can run
   without a Places key.
4. Sync Gradle, select the `app` configuration, and run it on a phone emulator.
5. To run the companion app, pair a Wear OS emulator with the phone emulator
   and run the `wear` configuration on the watch.

Build both modules from the project root:

```bash
./gradlew :app:assembleDebug :wear:assembleDebug
```

## Tests

Run the phone unit tests:

```bash
./gradlew :app:testDebugUnitTest
```

Start a phone emulator and run the Compose UI test:

```bash
./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.example.nextin.JoinQueueFlowTest
```

Verified results: 68 unit tests passed. The Compose UI test passed on Android 17
(API 37) and verified that entering a name and party size creates a waiting
queue entry.

## Demo setup

- **Staff sign-in.** The team creates demo accounts in Firebase Authentication
  and assigns each account to a business in Firestore. Use the same business
  on the customer and staff phones during the demo. Share credentials privately.
- **Firestore rules.** The team manages the deployed rules in the Firebase Console.
- **Live QR scan.** Display [Olive-Ember-QR.png](Olive-Ember-QR.png) on another
  screen and scan it from NextIn. The code opens the Olive & Ember join form.

To open the same join form from a terminal with the phone emulator running:

```bash
adb shell am start -a android.intent.action.VIEW -d "nextin://join/olive-ember"
```

## Limitations

NextIn uses local alarms for scheduled grace-period reminders. Server-initiated
notifications through Firebase Cloud Messaging are future work. Other follow-up
work includes sorting nearby places by distance, adding more UI tests, and
improving accessibility.

## Project milestones

**Project Update 1.** The first version connected the Compose screens, ViewModel,
repository, and Room database. The team implemented the local customer and staff
queue flows and manually verified persistence.

**Project Update 2.** The team added shared queues through Firebase, Google
Places, QR joining, the Wear OS companion, and queue notifications.

## Attribution and licenses

- Jetpack Compose and Room are part of AndroidX. [AndroidX license](https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt)
- Authentication and Firestore use the Firebase Android SDK. [SDK license](https://github.com/firebase/firebase-android-sdk/blob/main/LICENSE)
- Nearby search uses the Places SDK for Android. [Places SDK policies and attribution](https://developers.google.com/maps/documentation/places/android-sdk/policies)

## Responsible AI usage

Lecture slides, ChatGPT, and Claude were used for our app, specifically for:

- Kotlin syntax and Jetpack Compose
- Parts of code for feature implementations, like Google Places, QR code scanning, Firebase, Notifications
- Slides and a sample Wear OS integration from GitHub was used
- Testing scripts and debugging issues

AI usage was reviewed and each module’s functions’ purpose and behaviour was understood. Generated code was heavily modified and adapted to fit our app but the design decisions and project requirements were solely ours.

Suchir used Codex to troubleshoot the Compose UI test on API 37 and draft the architecture diagram.

## Contributions

- **Namratha** — Initial architecture, navigation, nearby places, QR, and Wear OS
- **Suchir** — Firebase, customer and staff workflows, Room persistence, and queue models
- **Vijay** — Notifications, grace-period reminders and alarms, watch expiry sync, and testing

## Final report

[NextIn Final Report](NextIn_Final_Report.docx)