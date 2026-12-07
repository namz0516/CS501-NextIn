# NextIn architecture

```mermaid
flowchart TD
    UI["Customer and staff Compose screens"] --> VM["QueueViewModel"]
    VM --> Cloud["Cloud data stores"]
    Cloud --> Firestore["Firestore shared queue"]
    VM --> Room["Room local queue cache"]
    VM --> Sync["PhoneQueueSync"]
    Sync --> DataLayer["Wear OS Data Layer"]
    DataLayer --> Watch["NextIn watch app"]
    Login["Staff sign-in screen"] --> Auth["StaffAuthViewModel"]
    Auth --> FirebaseAuth["Firebase Authentication"]
    Auth --> Firestore
```

Customers and staff use Compose screens to interact with the queue.
Firestore stores shared queue data so both phones can see updates. Room stores
a local copy on the phone. The phone sends a queue status summary to the watch
through the Wear OS Data Layer. Staff sign-in uses Firebase Authentication,
and the staff account's business assignment is stored in Firestore.