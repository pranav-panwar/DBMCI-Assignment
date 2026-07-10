# RO - MCQ Quiz App

An interactive and premium Android Quiz App built using **Kotlin**, **Jetpack Compose (Material 3)**, and **MVVM architecture**.

## Features

1. **Launch & Load with Error Recovery (Splash Screen)**:
   - On launch, the app dynamically prepares and pulls quiz questions.
   - Shows a warm light-orange splash/loading screen with custom pulse animations.
   - **Resilience / Retry Loop**: If loading completely fails (e.g. offline and local files are corrupted), the spinner is replaced by an error message and a working **"Retry" button** to re-trigger the load.

2. **Retrofit Fetching with Robust Offline Fallback**:
   - Fetches questions from the remote Gist URL API: `https://gist.githubusercontent.com/dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw` using **Retrofit**.
   - If the network fails, it catches the exception and falls back to a pre-bundled local `assets/questions.json` file (**offline-first support**).
   - **Null & Type Protection**: Deserialized objects are rigorously validated. If options are incomplete or the correct answer index is invalid, that item is safely ignored instead of causing a crash.

3. **Interactive Quiz Flow**:
   - Displays questions with four options.
   - Immediate feedback upon tapping an option (Light green for correct, Light red for incorrect, and other options fading out).
   - Automatically advances to the next question after a 2-second delay.
   - "Skip" button immediately advances to the next question.

4. **Directional Swipe-to-Skip Gesture**:
   - Drag or swipe the question card horizontally.
   - **Right-to-Left Swipe**: Dragging the card to the left past a threshold of **150 pixels** triggers a skip action immediately, resetting the streak, advancing to the next question, and displaying the sliding transition.
   - **Left-to-Right Swipe**: Dragging the card to the right bounces the card smoothly back to the center on release using a spring animation, without skipping the question.

5. **Streak System & Dimmed Celebration Popup**:
   - Tracks consecutive correct answers.
   - Displays a row of custom-drawn vector flames at the top that light up (orange/yellow) as the streak increases.
   - Renders a "Questions Streak Achieved !! 🔥" banner once the streak reaches 3 or more.
   - **Celebration Overlay**: Triggered on a 3x streak, showing a smooth scale-and-fade star badge on top of a dark, translucent dimmed overlay background (`alpha = 0.6f`). Text elements appear in clean white and light slate for high legibility, keeping the celebration smooth while the underlying card remains partially visible.
   - Any incorrect answer or manual/gesture skip resets the streak to 0.

6. **Detailed Results Summary**:
   - Animating circular progress chart showing the score (e.g. `8/10`) with an orange gradient.
   - Cards showing highest streak and skipped questions (clean, emoji-free stats).
   - Score-based encouragement message.
   - Solid orange "Restart Quiz" button (no gradient) to reset counters and play again.

7. **Double Back Press Exit**:
   - To prevent accidental app closures, pressing the back button displays a Toast notification ("Press back once again to close").
   - Pressing back a second time within 2 seconds cleanly exits the app.

8. **Clean Resource Separation (Localization)**:
   - All user-facing text, button labels, content descriptions, formats (e.g. `%d%% Completed`, `Question %d of %d`, `%d Questions Streak Achieved !! 🔥`), and error alerts are separated cleanly into `strings.xml`.

## Tech Stack & Architecture

- **UI Framework**: Jetpack Compose (Material 3)
- **Design Theme**: Custom Light Theme (White & Orange)
- **Programming Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel) with structured StateFlow ui-state updates
- **Asynchronous Operations**: Coroutines & Flow
- **Networking**: Retrofit 2 with Gson Converter Factory
- **Dependencies Management**: Gradle Version Catalog (`gradle/libs.versions.toml`)

## Project Structure

```
app/src/main/java/com/example/dbmciassignment/
├── MainActivity.kt               # Entry Point (loads ViewModel and UI Theme)
├── model/
│   └── Question.kt               # Data Model for quiz questions
├── data/
│   └── QuizRepository.kt         # Data Repository (Retrofit API fetch + Local fallback)
├── viewmodel/
│   └── QuizViewModel.kt          # ViewModel (State management, timers, streak rules)
└── ui/
    ├── QuizApp.kt                # Root Compose navigation coordinator
    └── components/
        ├── SplashComponent.kt    # Loading & Splash view (Retry options)
        ├── QuestionComponent.kt  # Question, options, flame canvas, swipe gestures, streak
        └── ResultsComponent.kt   # Circular chart, final statistics, restart
```
