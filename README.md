# WordWise

WordWise is an Android vocabulary flashcard app for university students. Students can test their recall, look up unfamiliar English words, and revisit words they found difficult.

## How to use WordWise

1. From **Home**, choose **Start practice**. Try to recall the word, then tap **Show definition** to check your answer.
2. Rate your recall as **Again**, **Hard**, **Good**, or **Easy**. Each rating counts as one review. Choose **Next word** to skip a card without recording a rating.
3. Open **Statistics** to see your total reviews and difficult words. Tap a word to practise it again. If its latest rating is **Good** or **Easy**, it leaves the difficult-word list. Its earlier reviews still count towards your total.
4. To expand your vocabulary, choose **Look up a word**. When you find a definition you want to study, tap **Add to practice**. The saved word is then available for offline practice.

## Online lookup and privacy

Online lookup is off by default. WordWise checks its local dictionary cache first. If a word is missing, the learner can enable online lookup in **Settings**. With that setting enabled, WordWise sends the requested word to the [Free Dictionary API](https://dictionaryapi.dev/) and caches the returned definition.

A dictionary search and a decision to practise a word are separate actions. Looking up a word caches its definition. Tapping **Add to practice** adds it to the learner's flashcards. Recall ratings and review history are stored locally in Room. No account is required.

## Implementation

- **Interface and navigation.** Kotlin, Jetpack Compose and Material 3 provide the screens and flashcards. Navigation Compose connects Home, Practice, Statistics, Settings and word lookup.
- **Review data.** `ReviewViewModel` saves ratings and manages practice progress. Room stores each review separately. Statistics uses the latest saved rating for each word to build the difficult-word list.
- **Dictionary data.** `VocabularyRepository` checks Room before making an online request. A Room migration added dictionary storage while preserving existing review records.

## Running and testing

Open the project in Android Studio, allow Gradle to sync, select an emulator or Android device running Android 8.0 (API 26) or later, and run the `app` configuration.

To run the instrumented tests from the project root on Windows, start the emulator and run:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

All four instrumented tests passed on the Medium Phone emulator. They cover the app package, showing and hiding a definition, selecting difficult words from review records, and updating Statistics after a targeted review.

Manual checks on the same emulator covered larger text, TalkBack and offline practice after restarting the app. With the font size increased by two steps, the definition of `evaluate` wrapped onto two lines and all four rating buttons remained readable. With Wi-Fi and mobile data turned off, the saved definition was still available after force-stopping and reopening WordWise.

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
