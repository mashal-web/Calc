# CALVORA — Scientific Calculator

CALVORA is a native Android scientific calculator with a natural mathematical display and an original interface inspired by the general scientific-calculator form factor. The app is written in Kotlin with Jetpack Compose and uses an independent expression evaluator.

**Author:** Emir Durrani

## Current foundation

- Native Android application using Kotlin, Jetpack Compose and Material 3
- Nine-row, 44-position keypad prototype inspired by the fx-991CW control groups
- Color-coded number, scientific, operator, system and action keys
- Expression and result display
- Degree/radian switching
- Cursor movement, clear and delete controls
- Fraction-entry template
- Scientific expression parser with operator precedence
- Trigonometric and inverse trigonometric functions, logarithms, roots, factorial, percent, constants and powers
- Implicit multiplication for expressions such as `2π`, `3(2+2)` and `2sin(30)`
- Unit tests for core calculation behavior
- GitHub Actions workflow for unit tests and debug APK build

## Build

Requires JDK 17, Android SDK 35 and Gradle 8.11.1 or compatible.

```bash
gradle testDebugUnitTest
gradle assembleDebug
```

The GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Project structure

- `app/src/main/java/com/cwengineering/calculator/MainActivity.kt` — Android entry point
- `ui/CalculatorScreen.kt` — display, keypad and interaction state
- `ui/CalcPalette.kt` — color system and Material theme
- `engine/CalculatorEngine.kt` — expression parser and numerical functions
- `app/src/test/.../CalculatorEngineTest.kt` — engine tests

## Planned next phases

- Accurate physical-key spacing, sizing and secondary key legends
- Full variable storage and assignment
- Persistent calculation history
- Exact fractions and surd formatting
- Equation, inequality, matrix, vector, statistics, table, spreadsheet, complex and Base-N modes
- Settings, format conversion, catalog and tools screens
- Accessibility and small-screen layout verification

## Brand identity

- App name: CALVORA
- Product: Scientific Calculator
- Author: Emir Durrani

## Scope and attribution

This is an independent implementation inspired by the general scientific-calculator form factor. It is not Casio software, is not affiliated with Casio, and does not include Casio firmware or proprietary source code.
