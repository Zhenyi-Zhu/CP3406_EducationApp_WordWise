# WordWise

WordWise is an Android vocabulary flashcard app being developed for
CP3406 Assignment 3.

## Purpose

The app is designed to help university students review English vocabulary
through flashcards and self-rated recall difficulty.

The design builds on my Assessment 2 research into privacy and
accessibility in educational mobile apps.

## Current Status

- Created the Android project using Kotlin and Jetpack Compose.
- Successfully built and ran the starter app.
- Added the first vocabulary flashcard. Learners can reveal and hide the definition of “resilient”.

## Planned Features

- Home, Review, Statistics and Settings screens.
- Online dictionary lookup and local storage using Room.
- Offline review of saved vocabulary.
- Again, Hard, Good and Easy recall ratings.
- Review scheduling and learning statistics.
- Accessible controls and a TalkBack-compatible review flow.
- Local learning records without accounts, advertising or analytics SDKs.

## Development Log

### 19-23 November 2026
- Created the GitHub repository and Android Studio project.
- Verified that the starter app builds and runs.
- Documented the initial scope and design goals.

### 23-24 November 2026
- Added `resilient` and `adapt` to the local vocabulary list.
- Added a Compose UI test for showing and hiding a flashcard definition.
- Verified that the test passes on the Android emulator.

### 25 November 2026
- Added a Next word button to cycle between `resilient` and `adapt`. Each new card starts with its definition hidden.
- Added navigation from Home to Practice, Statistics and Settings. The Statistics and Settings screens currently show their titles.
- Updated the flashcard UI test to start from Home. Both instrumented tests passed on the Android emulator.

### 26 November 2026
- Added four recall ratings: Again, Hard, Good and Easy. Choosing a rating saves the review in Room and advances to the next word.
- Updated Statistics to show the total number of saved reviews.
- Verified on the emulator that rating a word increases the count by one, skipping a word leaves it unchanged, and the count persists after restarting the app.
- Ran both existing instrumented tests. Both passed.

### 27 November 2026
- Added a Room migration to store dictionary entries alongside existing review records.
- Added an opt-in setting for online dictionary lookup. WordWise checks the local cache before contacting Free Dictionary API.
- Looked up `evaluate`, added it to practice, and verified that its definition was available in airplane mode.
- Ran both existing instrumented tests on the emulator. Both passed.

### 28 November 2026
- Updated Statistics to list words whose latest recall rating is Again or Hard.
- Added targeted practice from Statistics so learners can select a difficult word and rate it again.
- Added a Room test to check that rating a word Good or Easy removes it from the difficult-word list while preserving its review history.
- Ran all three instrumented tests on the Android emulator. All three passed.
