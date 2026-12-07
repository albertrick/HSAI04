# HSAI04 - "שאל את ג'מיני" (Ask Gemini) Trivia Game

## Overview

HSAI04 is an interactive Android trivia game powered by Google's Gemini AI. 

In this app, Gemini acts as the game host, generating dynamic questions about Android UI components (such as `TextView`, `Button`, `ImageView`, etc.). 

**Key Features:**
* **Dynamic Question Generation:** The AI creates engaging questions with varying levels of difficulty based on the user's progress.
* **Intelligent Answer Analysis:** The app analyzes user input to determine if the answer is correct, completely wrong, or close enough to allow another try.
* **Instant Feedback & Explanations:** Users receive immediate feedback on their answers along with detailed, educational explanations of Android concepts.
* **Adaptive Difficulty:** The AI automatically adjusts the difficulty of the questions depending on how well the user is answering.

## Setup Instructions

This project uses Firebase (specifically Vertex AI for Firebase) to communicate with the Gemini API. For the app to compile and run successfully, you need to add your own `google-services.json` configuration file.

### How to add `google-services.json`

1. **Go to the Firebase Console:** Navigate to [console.firebase.google.com](https://console.firebase.google.com/).
2. **Create or Open a Project:** Create a new Firebase project or select an existing one.
3. **Register your App:** Click the Android icon on the project overview page to add an Android app.
   * Enter the package name: `com.example.hsai04`
   * Click **Register app**.
4. **Download the Config File:** Click the **Download google-services.json** button.
5. **Add the File to the Project:**
   * Move the downloaded `google-services.json` file into the `app/` directory of this Android Studio project.
   * The file path must be exactly: `HSAI04/app/google-services.json`.
6. **Enable Vertex AI (Gemini):**
   * In your Firebase console's left navigation menu, go to **Build > Vertex AI in Firebase**.
   * Click **Get started** or **Enable** to turn on the AI capabilities for your Firebase project.
7. **Sync & Run:** 
   * Open the project in Android Studio.
   * Click **Sync Project with Gradle Files**.
   * Build and run the app on an emulator or a physical device.