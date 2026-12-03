<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="Tend app icon" width="128" />
</p>

<div align="center">
  <h1>Tend</h1> 

<img alt="GitHub Downloads (all assets, all releases)" src="https://img.shields.io/github/downloads/jksalcedo/tend/total">

<img alt="GitHub Release" src="https://img.shields.io/github/v/release/jksalcedo/tend?include_prereleases&display_name=release&logo=GitHub&color=green">


A gentle Android app for tending the relationships that matter. Tend helps you remember to check in
with friends, family, and loved ones.
</div>

## Screenshots

|                                                       Dashboard                                                        |                                                         Connection Details                                                         |                                                         Import Contacts                                                          |
|:----------------------------------------------------------------------------------------------------------------------:|:----------------------------------------------------------------------------------------------------------------------------------:|:--------------------------------------------------------------------------------------------------------------------------------:|
|  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/dashboard.png" alt="Dashboard Screen" width="250">  |          <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/details.png" alt="Details Screen" width="250">          | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/import_contacts.png" alt="Import Contacts Screen" width="250"> |
|                                                     **Management**                                                     |                                                        **Share Connection**                                                        |                                                                                                                                  |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/management.png" alt="Management Screen" width="250"> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/share_connection.png" alt="Share Connection Screen" width="250"> |                                                                                                                                  |

## Features

- **People** — Add contacts with phone, email, social links, and notes
- **Check-in frequency** — Set weekly, bi-weekly, monthly, or custom reach-out intervals
- **Important dates** — Track birthdays and other events
- **Home dashboard** — See who is due soon and how many connections you are tending
- **Person details** — View contact info and relationship context at a glance
- **Offline-first** — Data stays on your device

## Interaction logging preview

Choose **Log interaction** for a connection. Select the date and any contact methods, then optionally add a note. Saving again for the same connection and local day combines the methods into one entry.

The [Issue-25 APK](https://github.com/amanfucci/tend/releases/tag/Issue-25) builds this feature line. This branch's JSON export covers connections. The [automatic daily backup branch](https://github.com/amanfucci/tend/tree/feature/automatic-daily-backup) also saves interaction history.

## Tech stack

- Kotlin
- Jetpack Compose & Material 3
- Koin
- Room
- Navigation Compose
- MVVM

## Community

**Telegram**: https://t.me/tend_community

## Requirements

- Android Studio Panda or newer (recommended)
- JDK 11+
- Android SDK 36
- minSdk 26

## Getting started

1. Clone the repository
   ```bash
   git clone https://github.com/jksalcedo/Tend.git
   cd Tend
   ```
2. Open the project in Android Studio
3. Sync Gradle and run the app configuration on a device or emulator

