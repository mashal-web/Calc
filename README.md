# Calc — ClassWiz-inspired scientific calculator

A native Android scientific calculator with a colorful interface inspired by the physical Casio fx-991CW layout. This project uses original Kotlin code and an independent expression evaluator.

## Current foundation

- Kotlin + Jetpack Compose + Material 3
- Five-column scientific keypad with color-coded function groups
- Expression display and answer display
- Parentheses, arithmetic, powers, factorial, trigonometry, logarithms and constants
- DEG/RAD switching
- Recursive-descent expression parser
- Pure Kotlin engine tests

## Build

Requires JDK 17 and Android SDK 35.

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

The GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Project structure

- `app/src/main/java/com/cwengineering/calculator/MainActivity.kt` — Android entry point
- `ui/CalculatorScreen.kt` — display, keypad and interaction state
- `ui/CalcPalette.kt` — color system and Material theme
- `engine/CalculatorEngine.kt` — expression parser and numerical functions
- `engine/CalculatorEngineTest.kt` — engine tests

## Scope

This is the first foundation increment. Advanced ClassWiz-style modes (equations, matrices, vectors, statistics, tables and distributions), exact fraction/surd formatting, persistent history and full physical-key secondary mappings will be added in later phases. The interface is inspired by the calculator form factor; it is not Casio software or an official Casio product.
