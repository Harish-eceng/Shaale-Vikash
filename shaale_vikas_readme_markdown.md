# Shaale-Vikas 📚🏫
### School-Alumni Bridge App for Rural Communities

Shaale-Vikas is a modern Android application developed using **Kotlin** and **Firebase** that connects rural schools with alumni and donors. The platform helps schools publish infrastructure needs while allowing alumni to pledge support and track the impact transparently.

This project focuses on improving rural school infrastructure through community participation and transparency.

---

# 📌 Project Overview

Many rural schools face infrastructure problems such as:
- Broken desks
- Damaged classrooms
- Lack of toilets
- Poor electrical facilities
- Lack of educational resources

Government funding often takes time, while alumni who are willing to help lack visibility into the school's current needs.

Shaale-Vikas solves this problem by:
- Listing school infrastructure needs
- Showing real-time progress
- Allowing pledge simulation
- Displaying donor contributions
- Providing before/after impact photos

---

# 🚀 Features

## 🔐 Authentication
- Firebase Login & Signup
- Admin and Alumni roles
- Forgot Password
- Session Management

## 🏠 Dashboard
- School statistics
- Active needs
- Completed projects
- Recent activity

## 📋 Needs Management
- Add/Edit/Delete infrastructure needs
- Cost estimation
- Progress tracking
- Category filtering
- Search functionality

## 🤝 Pledge System
- Simulated donations
- Resource contribution tracking
- Dynamic progress updates

## 🏆 Donor Hall of Fame
- Leaderboard for contributors
- Contribution recognition

## 🖼 Impact Gallery
- Before & After photos
- Fullscreen image preview

## 👤 Profile Management
- User details
- Contribution history
- Logout functionality

## ⚙ Settings
- Dark mode
- Notification settings
- Privacy policy

---

# 🛠 Tech Stack

| Technology | Usage |
|---|---|
| Kotlin | Main programming language |
| Android Studio | IDE |
| Firebase Authentication | User login/signup |
| Firebase Firestore | Real-time database |
| Firebase Storage | Image uploads |
| Material Design 3 | Modern UI |
| MVVM Architecture | Clean architecture |
| RecyclerView | Dynamic lists |
| Glide/Coil | Image loading |
| Navigation Component | App navigation |

---

# 🏗 Architecture

The app follows **MVVM Architecture**.

```text
UI Layer (Activities / Fragments)
        ↓
ViewModel Layer
        ↓
Repository Layer
        ↓
Firebase Firestore / Storage
```

---

# 📂 Project Structure

```text
com.shaalevikas
│
├── activities
├── fragments
├── adapters
├── models
├── repositories
├── viewmodels
├── firebase
├── utils
├── layouts
└── navigation
```

---

# 📱 Screens Included

- Splash Screen
- Login Screen
- Signup Screen
- Home Dashboard
- Needs Dashboard
- Need Details
- Add/Edit Need Screen
- Donor Hall of Fame
- Impact Gallery
- Notifications
- Profile Screen
- Settings Screen

---

# 🔥 Firebase Setup

## Step 1: Create Firebase Project
1. Open Firebase Console
2. Create a new project
3. Add Android App
4. Download `google-services.json`
5. Place it inside:

```text
app/google-services.json
```

---

## Step 2: Enable Firebase Services

Enable:
- Firebase Authentication
- Firestore Database
- Firebase Storage

---

## Step 3: Authentication Setup

Enable:
- Email/Password Authentication

---

# ⚙ Gradle Dependencies

## Project Level

```gradle
classpath 'com.google.gms:google-services:4.4.0'
```

## App Level

```gradle
implementation platform('com.google.firebase:firebase-bom:32.7.0')

implementation 'com.google.firebase:firebase-auth-ktx'
implementation 'com.google.firebase:firebase-firestore-ktx'
implementation 'com.google.firebase:firebase-storage-ktx'

implementation 'androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0'
implementation 'androidx.navigation:navigation-fragment-ktx:2.7.6'
implementation 'androidx.navigation:navigation-ui-ktx:2.7.6'

implementation 'com.github.bumptech.glide:glide:4.16.0'
implementation 'com.google.android.material:material:1.11.0'
```

---

# 🗄 Database Structure

## Users Collection

```text
Users
│
├── uid
├── name
├── email
├── role
└── profileImage
```

## Needs Collection

```text
Needs
│
├── id
├── title
├── description
├── estimatedCost
├── progress
├── imageUrl
├── category
├── deadline
└── status
```

## Pledges Collection

```text
Pledges
│
├── userId
├── needId
├── amount
└── timestamp
```

---

# 🎯 Functional Requirements

- Admin can manage school needs
- Users can view all listed needs
- Users can pledge support
- Progress bars update dynamically
- Before & After images are displayed
- Hall of Fame shows contributors
- Authentication protects admin operations

---

# 📊 Non-Functional Requirements

- Fast loading UI
- Mobile-friendly interface
- One-hand usability
- Real-time updates
- Offline error handling
- Secure Firebase rules
- Maintainable codebase

---

# 📈 Future Enhancements

## Planned for v2.0
- Real payment gateway integration
- AI-based need prioritization
- Multi-language support
- Push notifications
- Analytics dashboard
- GPS-based alumni-school matching

---

# ▶ How to Run the Project

## Requirements
- Android Studio Hedgehog or later
- Minimum SDK: API 26
- Kotlin support enabled

## Steps
1. Clone the repository
2. Open project in Android Studio
3. Connect Firebase
4. Sync Gradle
5. Run the app on emulator or physical device

---

# 👨‍💻 Developed Using
- Kotlin
- Firebase
- Material Design 3
- MVVM Architecture

---

# 📌 Note

This application currently uses a **simulated pledge system** and does not include a real payment gateway in version 1.0.

---

# ❤️ Vision

“To empower rural schools through transparency, alumni engagement, and community-driven development.”

