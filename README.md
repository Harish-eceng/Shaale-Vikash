# Shaale-Vikas

Shaale-Vikas is a Kotlin Android application for the Education/Infrastructure category. It connects rural schools with alumni and supporters by publishing school infrastructure needs and simulating pledges. No real payment gateway is used.

## Tech Stack

- Kotlin
- MVVM with Repository layer
- Material Design 3 XML UI
- Firebase Authentication
- Firebase Firestore with offline persistence
- Firebase Storage hooks for images
- Firebase Cloud Messaging service stub
- Navigation Component
- RecyclerView
- ViewBinding
- Glide image loading

## Main Screens

- Splash
- Login and signup with Admin and Alumni/User roles
- Home dashboard with statistics and recent activity
- Needs dashboard with search, category filter, urgency sorting, swipe refresh, and empty states
- Need details with timeline, before/after images, supporter list, share, and pledge simulation
- Admin panel for add/edit/delete/complete needs
- Donor Hall of Fame leaderboard
- Impact gallery with preview dialog
- Notifications
- Profile
- Settings with dark mode and notification toggles

## Firebase Setup

1. Create a Firebase project in the Firebase Console.
2. Add an Android app with package name `com.shaalevikas`.
3. Download the real `google-services.json`.
4. Replace `app/google-services.json` with the downloaded file.
5. Enable Email/Password in Firebase Authentication.
6. Create Firestore Database.
7. Enable Firebase Storage.
8. Optional: enable Firebase Cloud Messaging for production notifications.

The checked-in `google-services.json` is a demo placeholder so the project structure is complete. Replace it before using real Firebase services.

## Firestore Collections

```text
Users
- uid
- name
- email
- role
- profileImage

Needs
- id
- title
- description
- estimatedCost
- progress
- imageUrl
- category
- deadline
- status
- currentPledged
- pledgeCount

Pledges
- userId
- needId
- amount
- timestamp
- name
- supportType
- quantity

Gallery
- beforeImage
- afterImage
- description

Notifications
- title
- message
- type
- timestamp
```

## Suggested Firestore Rules For Demo

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function signedIn() {
      return request.auth != null;
    }

    match /Users/{userId} {
      allow read: if signedIn();
      allow create, update: if signedIn() && request.auth.uid == userId;
    }

    match /Needs/{needId} {
      allow read: if true;
      allow create, update, delete: if signedIn();
    }

    match /Pledges/{pledgeId} {
      allow read: if true;
      allow create: if signedIn();
    }

    match /Gallery/{itemId} {
      allow read: if true;
      allow write: if signedIn();
    }

    match /Notifications/{itemId} {
      allow read: if signedIn();
      allow write: if signedIn();
    }
  }
}
```

For production, restrict Admin-only writes by custom claims or a server-validated role model.

## Run

Open this folder in Android Studio, sync Gradle, replace Firebase config if needed, and run the `app` module.
