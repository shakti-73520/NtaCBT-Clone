# MemoNeet Question Bank — Android App (Phase 1)

Native offline Android (Portrait Tablet) Question Bank & Test Configuration application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Coroutines/StateFlow**, **SQLite**, and **DataStore**.

## Integrated Offline Databases (`app/src/main/assets/db/`)

| Database File | Subject / Source | `questions` | `npcm` | Total |
| --- | --- | --- | --- | --- |
| `memoneet_biology.db` | Biology | 17,356 | 456 | 17,812 |
| `memoneet_chemistry.db` | Chemistry | 15,800 | 626 | 16,426 |
| `memoneet_physics.db` | Physics | 15,444 | 69 | 15,513 |
| `nta_mock_2019.db` | NTA Official Mock 2019 (integrated from `web-simulator/`) | 178 | 0 | 178 |
| **Total** | | **48,778** | **1,151** | **49,929** |

- Question images for `nta_mock_2019.db` are bundled under `app/src/main/assets/questions/`.
- `SourceDatabaseManager` discovers all `.db` files in `assets/db/` dynamically—drop any future compatible `.db` file there and it will be indexed automatically.
- `AppStateDatabase` (`memoneet_app_state.db`) maintains independent **CBT** and **Stylus** zero-repeat consumption pools, bookmarks, and saved test configurations.

## Build & Run
Open `/storage/emulated/0/aWebExtension/CBT` in **Android Studio** (with Android SDK 35 & JDK 17+) and click **Run** on a portrait Android tablet or emulator.
*(Note: Termux does not include the Android SDK/Gradle build-tools, so APK compilation is performed in Android Studio.)*
