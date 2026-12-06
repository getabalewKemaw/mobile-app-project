# 📱 College Alert App

A real-time notification system for college students and administrators. Built with Kotlin and Firebase.

## ✨ Features

### For Students
- 📝 **Real-time Alerts**: Receive instant updates for exams, seminars, holidays, notices, and emergencies.
- 📰 **News Feed**: Engage with campus news through likes, dislikes, and comments.
- 🔔 **Push Notifications**: Get notified even when the app is closed.
- 📊 **Alert Tracking**: Keep track of read and unread alerts.
- 🌙 **Dark Mode**: Personalized UI with theme switching support.
- 🔐 **Secure Auth**: Firebase-powered authentication for data safety.

### For Administrators
- 📢 **Broadcast Alerts**: Create and send alerts to the entire student body.
- 🎯 **Categorization**: Organize alerts by type (Exam, Seminar, Holiday, Notice, Urgent).
- ⚡ **Priority Control**: Set priority levels (High, Medium, Low) for critical updates.
- 📋 **Management**: View, manage, and delete alert and news history.

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| Local Database | Room (Alert Caching & Personal Reminders) |
| Backend | Firebase (Auth, Realtime DB, FCM) |
| Task Scheduling | WorkManager (Reminder Notifications) |
| UI | Material Design 3, ViewBinding |
| Preferences | SharedPreferences (Theme Settings) |
| Async | Coroutines & LiveData |

## 🚀 Key Functionalities
### 📰 Campus News & Social
- **Interactive Feed**: Post updates, share news, and see what's happening on campus.
- **Engagement**: Built-in system for Liking, Disliking, and Commenting on posts.
- **Sharing**: Easily share important news to external apps.
- **Smart Notifications**: Receive alerts when users interact with your posts.

### ⚙️ Account & Settings
- **Profile Customization**: Update your display name and view account details.
- **Security Management**: Update your password directly within the app.
- **UI Preferences**: Toggle between Dark and Light mode for better accessibility.

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17
- Firebase account

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/tsediworku123/mobile-app-project/.git
   ```

2. **Open in Android Studio**
    - File → Open → Select the project folder

3. **Set up Firebase**
    - Add `google-services.json` to the `app/` folder.
    - Enable **Email/Password** Authentication in Firebase Console.
    - Create a **Realtime Database**.

4. **Build and run**
    - Click the **Run** button or use `./gradlew installDebug`.

## 📱 How to Use

### Demo Account Setup
For local testing, create accounts through the app's Sign Up screen or set up demo users in Firebase Console:
- **Student Demo**: `student@college.edu` *(Register via Sign Up or Firebase Auth)*
- **Admin Demo**: `admin@college.edu` *(Grant `admin` role in Firebase Realtime Database at `/users/{uid}/role`)*

> 🔒 **Security Note**: Plain-text passwords and credentials should never be checked into source control. Copy `.env.example` to configure local secrets.

## 🎯 Future Enhancements
- 🏢 Department-specific alert channels.
- 📅 Calendar integration for exam schedules.
- 📎 Image and file attachments for alerts.
- 📈 Admin analytics dashboard for student engagement.
- ⏰ Personal Reminders private tasks with local background notifications.

## 🤝 Contributing
Contributions are welcome! Feel free to open an issue or submit a pull request.

## 🙏 Acknowledgments
- Firebase Documentation
- Android Developers
- Material Design

## Group Members
- Tsedenia Worku
- Amanuel Gezahgn
- Kidist Kinfe
- Kalkidan Asdro
- Hailemeskel Getaneh
- Biruktawit Yalew

