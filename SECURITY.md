# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.0.x` | Yes |

## Reporting a Vulnerability

If you discover a security vulnerability in **NovaPlay**, please **do not** open a public GitHub issue.

Instead, email **poojamishra2388@gmail.com** with:

- A concise description of the issue
- Steps to reproduce or a proof of concept
- Affected Android version(s) or component(s)
- Suggested remediation (if known)

You can expect an initial acknowledgment within **72 hours**. We will coordinate a fix and disclosure timeline with you once validated.

## Security & Privacy Architecture Notes

- **Zero broad storage permissions:** Local media and subtitle access uses Android's Photo Picker and Storage Access Framework (SAF).
- **Private Folder PIN:** Hashed locally with SHA-256 via `PreferencesRepository.hashPin(...)` and never transmitted externally.
- **No hardcoded secrets:** Build-time variables are managed via `.env` (git-ignored) and `.env.example`.
