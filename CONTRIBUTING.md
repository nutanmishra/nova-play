# Contributing to NovaPlay

Thank you for your interest in contributing to **NovaPlay**! Follow these guidelines to keep the codebase clean, accessible, and easy to review.

## Development Workflow

1. **Fork & Clone** the repository.
2. **Create a branch** from `main`:
   ```bash
   git checkout -b feat/your-feature-name
   ```
3. **Keep changes focused** and avoid modifying unrelated files, Gradle signing configurations, or `metadata.json`.
4. **Test your changes** locally using Robolectric:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```
5. **Open a Pull Request** using the provided PR template and describe what changed and how it was verified.

## Code & Design Standards

- **Kotlin & Jetpack Compose:** Use modern Material 3 components and centralized theme tokens from `ui/theme/`.
- **Accessibility:** Ensure interactive controls have at least a `48.dp` touch target, clear `contentDescription` labels, and `Modifier.testTag(...)` on primary actions.
- **Privacy & Play Policy:** Do **not** add broad storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_VIDEO`, `READ_MEDIA_IMAGES`). Use `PickVisualMedia`, `OpenDocument`, and `OpenDocumentTree`.
- **Architecture:** Follow MVVM with `StateFlow` / `collectAsStateWithLifecycle()`. Keep screen files modular and concise.
- **No Secrets:** Never commit `.env`, API keys, keystores (`*.jks`), or signed release artifacts.

## Reporting Bugs & Requesting Features

- Use the **Bug Report** issue template for crashes, playback issues, or UI glitches. Include Android version, device model, and reproduction steps.
- Use the **Feature Request** issue template to suggest improvements.
