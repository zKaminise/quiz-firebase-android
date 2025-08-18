// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Define the Android application plugin.
    id("com.android.application") version "8.4.1" apply false

    // Define the Kotlin Android plugin.
    id("org.jetbrains.kotlin.android") version "1.9.23" apply false

    // Define the Google Services plugin.
    id("com.google.gms.google-services") version "4.4.1" apply false

    // Define the Firebase Crashlytics plugin.
    id("com.google.firebase.crashlytics") version "2.9.9" apply false
}
