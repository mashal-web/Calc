# Changelog

## 1.2.0 — 2026-11-29

### Android
- Improved numerical stability for inverse hyperbolic functions, including small and very large inputs.
- Reject tangent at mathematical poles instead of displaying misleading huge finite values.
- Added numerical differentiation and composite Simpson integration with an error estimate.
- Improved degree-minute-second formatting with rounding carry and safe handling of unsupported magnitudes.
- Added regression coverage for scientific edge cases, numerical calculus and angle formatting.
- Preserved the fixed nine-row keypad and no-vertical-scroll main screen.

### Python companion
- Corrected radian-mode symbolic integration.
- Standardized JSON object validation across API endpoints and return structured errors for malformed and oversized requests.
- Hardened local preference/history loading against malformed or unavailable browser storage.
- Improved statistics rendering for multiple modes and nonnumeric summary values.
- Added Python API and browser JavaScript regression checks.

### Build and quality
- Android unit tests, Android lint, debug APK build and artifact upload run in GitHub Actions.
- Python tests and JavaScript syntax checks run in a separate GitHub Actions workflow.

## Known limitations

See the README for the current Android and Python feature boundaries. Numerical results are approximations and should be independently verified before safety-critical engineering use.
