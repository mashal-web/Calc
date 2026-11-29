# CALVORA — Scientific Calculator

CALVORA is an independent scientific-calculator project by **Emir Durrani**. The repository contains a native Android calculator and a Python/SymPy companion interface.

## Android application

Current development release: **1.2.0** (version code 3).

- Kotlin, Jetpack Compose and Material 3; min SDK 24, target SDK 35.
- Fixed nine-row, 50-position keypad layout (two intentionally blank positions); responsive sizing with no vertical scrolling on the main calculator screen.
- Monochrome graphite/silver identity with dark and light themes.
- Natural expression display, cursor editing, fraction templates and long-expression horizontal navigation.
- Arithmetic, precedence, implicit multiplication, powers, factorial, percent, constants, variables, trigonometric/inverse/hyperbolic functions, roots and logarithms.
- DEG/RAD modes and standard/scientific/fixed result formatting.
- Exact rational results for arithmetic-only expressions, shown separately from their decimal approximations.
- Statistics (mean, median, modes, population/sample variance and standard deviation), linear regression (slope, intercept, correlation and R²), and bounded value tables.
- Real equation solving with Newton iteration from an initial estimate or bracketed bisection over a sign-changing interval.
- Matrices up to 6×6: addition, subtraction, multiplication, transpose, determinant, inverse and linear-system solving (A·x=b).
- 2D/3D vector magnitude, dot/cross product, angle, addition, subtraction, unit direction and projection.
- Complex-number arithmetic, magnitude, square root, conjugate, argument, reciprocal, integer powers and polar representation.
- Numerical differentiation (five-point central difference) and definite integration (composite Simpson method with an estimated error).
- Symbolic differentiation and integration for real polynomials in x up to degree 12.
- QR export for the current expression.
- Optional on-device calculation history and persistent variable memory/settings.

## Python companion

The Flask/SymPy companion provides:
- Allowlisted expression evaluation with exact and approximate output.
- Symbolic differentiation and integration, with numerical evaluation for supported definite integrals.
- Equation solving, matrices, statistics, vectors, unit conversions and base conversions.
- Responsive monochrome web interface and a service-worker offline shell.
- Web tools for equation solving, matrices, statistics, vectors, complex arithmetic, bounded function tables, calculus, unit conversion and number-base conversion.
- Complex expressions use dedicated real/imaginary component inputs; the primary expression parser remains a real-valued calculator.

Run it locally from the repository root:

~~~bash
python -m pip install -r requirements.txt
python app/src/main/python/app.py
~~~

Then open http://127.0.0.1:5000.

## Build and test

Requires JDK 17, Android SDK 35 and Gradle 8.11.1 or compatible.

~~~bash
gradle testDebugUnitTest
gradle assembleDebug
python -m pytest
~~~

GitHub Actions runs the Android unit tests and debug APK build, and separately runs the Python test suite. The APK is uploaded as a workflow artifact.

## Known limitations

- Android symbolic calculus is deliberately limited to real polynomials in one variable, degree 12 or lower. Other expressions use numerical calculus or report that symbolic handling is unsupported.
- Android numerical differentiation and integration are approximations; the integration screen shows an error estimate.
- The Android Newton equation solver returns one root near the supplied initial guess and may fail for unsuitable guesses. Bisection requires a valid sign-changing interval and finds one root inside that interval; neither method enumerates all roots.
- Android complex arithmetic is provided in a separate component-based mode; complex expressions are not yet accepted by the main real-valued expression parser.
- Linear regression is ordinary least squares for one independent variable. It does not imply causation and is not a multivariable model.
- Matrix and vector calculations use finite-precision real numbers; ill-conditioned systems may be rejected rather than returning an unreliable result.
- Exact rational display currently covers arithmetic-only expressions. Transcendental functions and general surds use numerical results.
- The OFF key exits the calculator app; it does not power off the device.

## Attribution

CALVORA is an independent project inspired by the general form factor of scientific calculators. It is not Casio software, is not affiliated with Casio, and does not include Casio firmware or proprietary source code.
