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
- Added targeted practice from Statistics. Words rated `Again` or `Hard` appear in the difficult-word list and can be reviewed directly.
- Redesigned the practice flashcard and arranged the four recall ratings in two rows. The `Next word` action is separate from the rating buttons.
- Updated Statistics to show total reviews and the number of difficult words side by side.
- Added a Room test to verify that each word's latest rating determines whether it appears in the difficult-word list while all ratings count towards total reviews.
- Added a Compose UI test that rates a word `Hard`, opens it from Statistics, and rates it `Good`. It checks that the word leaves the list and both reviews are counted.
- Ran all four instrumented tests on the Android emulator. All four passed.

### 29 November 2026
- Increased the emulator font size by two steps and checked `resilient`, `adapt`, and `evaluate`. All three words and their definitions were fully visible. The definition of `evaluate` wrapped onto two lines, all four rating labels remained readable, and `Next word` was visible without scrolling.
- Completed the vocabulary review flow with TalkBack enabled on the Medium Phone emulator.
- Enabled airplane mode, turned off Wi-Fi and mobile data, and force-stopped WordWise. After reopening the app, I reached `evaluate` after two taps on `Next word` and revealed its saved definition offline.
