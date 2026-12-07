## NextIn

NextIn is a virtual queue app for customers and business staff, built with Kotlin, Jetpack Compose, and Material 3. Customers can join queues, check their wait times and confirm their arrival, while staff can manage waiting parties and restaurant seating. Queues for registered businesses are shared across devices using Firebase

### Things done:
- Welcome screen with customer and staff options
- Customer screens to browse businesses, view details, and join a queue
- Current queue screen showing position, estimated wait time and grace period countdown
- Staff sign-in and dashboard to manage queues, add walk-ins, and call the next party
- Queue management with FCFS and seating rules
- Arrival confirmation and grace period handling
- Shared queues using Firebase Authentication and Firestore
- Queue data cached locally using Room
- Notifications when it's your turn, 60 seconds before the grace period ends, when it ends, and when removed from the queue
- Grace period notifications also arrive when the app is closed
- Nearby places and place search using the Google Places API
- Business category filtering to prevent unsupported places from being treated as queue-enabled businesses
- Business photographs using Google Places with fallback icons
- Directions to businesses using an external mapping application
- Recently viewed businesses
- Local demonstration queues for supported businesses found through Google Places
- QR code and link to open a business's join form
- Wear OS app showing the customer's queue status
- Redesigned UI with light and dark mode support
- Unit tests for queue management, validation, persistence, seating rules and notifications
- Nearby businesses sorted by distance from the customer's location
- Business search results ranked by name relevance and distance

### Supported businesses
- Restaurants and fast food establishments
- Cafés and coffee shops
- Bubble tea and juice bars
- Bakeries and dessert shops
- Ice cream shops
- Hair salons and barbershops
- Nail and beauty salons
- Spas and massage centres

Businesses found through Google Places that aren't registered with NextIn will use local demonstration queues, these queues aren't connected to the actual businesses and aren't shared across devices

### How it works:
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

### Open and run
1. Open NextIn in Android Studio
2. Use Android Studio's embedded JDK 17 or 21 and install Android SDK 35
3. Add Google Places API key to `local.properties` as `PLACES_API_KEY=your_key`
4. Allow Gradle sync, then run the `app` configuration on an emulator
5. For the watch, pair a Wear OS emulator with the phone and run the `wear` configuration on it

The Places API key isn't in the repository because we made Git ignore `local.properties`. Without the key the app still runs but Google Places business discovery won't load. The API key and setup instructions have been provided separately.

To build the app from Terminal:

`./gradlew :app:assembleDebug`

To build the Wear OS app:

`./gradlew :wear:assembleDebug`

To run the unit tests:

`./gradlew :app:testDebugUnitTest`

To run the UI tests with an emulator running:

`./gradlew :app:connectedDebugAndroidTest`

To open a join form with a link:

`adb shell am start -a android.intent.action.VIEW -d "nextin://join/olive-ember"`

### Staff demo login

Staff accounts are created by the business in Firebase. A staff demo account was created in Firebase to test the staff-side features for a demo business, Olive & Ember

- Email: suchir01@bu.edu
- Password: [password sent on piazza]

This account can be used to manage the queue, add walk-ins, call the next party and manage restaurant seating

### Testing
- Queue joining and leaving
- Input validation and party size limits
- FCFS and table-fit seating rules
- Staff queue operations and walk-ins
- Arrival confirmation and grace period handling
- Notification scheduling
- Room persistence and data mapping
- Handling failed database operations

### Not implemented yet
- Notifications from the server when the app is fully closed using Firebase Cloud Messaging
- Shared queues for businesses that aren't registered with NextIn
- Support for additional business categories (government services, clinics, etc)
- More UI tests and accessibility improvements

### Project Update 1

The first version was a working local queue system, connecting the Compose screens, ViewModel, repository, and Room database. Customer and staff queue flows were implemented, and local persistence was manually verified

### Project Update 2

Queues now run on Firebase, so customers and staff on different phones see the same queue. Google Places, QR code joining, a Wear OS app and queue notifications were added.

### Final Project

The final version includes a redesigned UI, recently viewed businesses, business category filtering, business photographs and directions. Customers can discover supported businesses through Google Places and try local demonstration queues for businesses that aren't registered with NextIn

The final project report covers the application architecture, technical implementation, testing, quality, security, accessibility and responsible AI usage.

### Contributions
- Namratha: initial architecture, navigation, nearby places, QR, Wear OS, business category filtering, business photographs, directions, recently viewed businesses and UI improvements
- Suchir: Firebase, customer and staff workflows, Room persistence, queue models
- Vijay: notifications, grace period reminders and alarms, watch expiry sync, UI redesign, testing
