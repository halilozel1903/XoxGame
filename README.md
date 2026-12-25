# XOX Game

[![CI](https://github.com/halilozel1903/XoxGame/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/XoxGame/actions/workflows/ci.yml)
![Kotlin 2.5](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)

Tic-tac-toe for two players on one phone, written in Kotlin with Jetpack Compose. The app is small on purpose: it shows how to split a game into rules, state and screen, and how to test each part.

| Next move | Three in a row | Finished board | Dark theme |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/turn.png" width="220" alt="Next move"> | <img src="docs/screenshots/win.png" width="220" alt="Three in a row"> | <img src="docs/screenshots/board.png" width="220" alt="Finished board"> | <img src="docs/screenshots/dark.png" width="220" alt="Dark theme"> |

## Features

- Two players take turns, X always starts
- The three winning cells are highlighted
- A score for X and O that is kept from game to game
- Light and dark theme, with the colors of your wallpaper on Android 12 and newer
- Every cell has a description, and TalkBack announces whose turn it is

## How it works

```mermaid
flowchart LR
    UI[XoxGameScreen] -->|tap| VM[GameViewModel]
    VM --> UC[Use cases]
    UC --> Repo[GameRepository]
    Repo --> Board[Board]
    VM -->|GameUiState| UI
```

| Package | Contents |
| --- | --- |
| [`domain`](app/src/main/java/com/halil/ozel/xoxgame/domain) | `Board` with all the rules, the repository interface and one use case per action |
| [`data`](app/src/main/java/com/halil/ozel/xoxgame/data) | The repository that holds the current board in memory |
| [`presentation`](app/src/main/java/com/halil/ozel/xoxgame/presentation) | `GameViewModel`, its state and the Compose screen |
| [`di`](app/src/main/java/com/halil/ozel/xoxgame/di) | Creates the view model by hand, without a library |

[`Board`](app/src/main/java/com/halil/ozel/xoxgame/domain/model/Board.kt) is immutable and stores only the nine cells. Whose turn it is, who has won and whether it is a draw are calculated from them, so these facts can never disagree with what is on the screen.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/XoxGame.git
cd XoxGame
./gradlew installDebug
```

Run the tests of the rules, the repository and the view model with `./gradlew testDebugUnitTest`.
