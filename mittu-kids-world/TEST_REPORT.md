# Test Report — Mittu Kids World

## Verification Environment
- Build & Test Runner: Gradle Kotlin DSL + Robolectric `4.16.1` (`@Config(sdk = [35])`) on cloud Linux container
- Note: Physical Android emulator / ADB is not present in the build container; UI flows were validated by compilation and local JVM/Robolectric unit tests.

## Automated Tests (`app/src/test/java/com/example/MittuKidsWorldTest.kt`)
1. `app name matches Mittu Kids World` — verifies Android resource string matches branding.
2. `all four languages contain complete core content` — validates A–Z letters (26), animals, daily life lessons, Class 1 quiz bank, stories, songs, and non-blank translations in English, Telugu, Tamil, and Hindi.
3. `parent PIN hashing and bedtime window logic work accurately` — verifies salted SHA-256 PIN format validation, match/mismatch checks, and overnight bedtime windows.
4. `room progress stars missions badges and garden flow persist` — validates in-memory Room DB persistence, duplicate-star protection, automatic badge unlocking (`badge_first_star`), daily mission creation, and Virtual Garden planting/watering/blooming lifecycle.

## Known Platform Notes
- Regional offline TTS voice quality depends on whether Telugu (`te-IN`), Tamil (`ta-IN`), and Hindi (`hi-IN`) voice packs are installed in Android system settings.
- SpeechRecognizer offline mode depends on device manufacturer support; graceful touch-based alternatives are always provided.
- Standard Android apps cannot block YouTube silently; App Pinning, Family Link, and Device Owner Lock Task Mode are documented accurately in `PARENT_GUIDE.md`.
