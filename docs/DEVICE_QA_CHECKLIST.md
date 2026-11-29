# CALVORA — Physical-device QA checklist

Run this checklist on the Android phone that will be used for CALVORA. Emulator instrumentation tests are useful, but they do not replace this check on the actual device.

## Before testing
- Install the latest CALVORA debug APK from the successful GitHub Actions build.
- Use the phone's normal display size and default font size first.
- Test once in gesture navigation and, if available, once in three-button navigation.
- Record Android version, display resolution, display-size setting and font-size setting.

## Main calculator screen
- [ ] The complete header and all nine keypad rows are visible immediately after launch.
- [ ] The main calculator screen does not scroll vertically.
- [ ] No key is clipped, hidden behind system bars, or covered by another control.
- [ ] Every key responds to a single tap; adjacent keys can be tapped without accidental activation.
- [ ] The display, result and status message remain readable in both dark and light themes.
- [ ] DEG/RAD, HISTORY and theme/settings controls are reachable.
- [ ] The layout remains usable with a long expression; horizontal expression scrolling follows the cursor.
- [ ] Fraction templates remain readable and editable.
- [ ] Test with the phone's larger font/display-size setting and note any clipping.

## Calculation interaction
- [ ] Enter 78 × 2 and confirm 156.
- [ ] Enter a decimal calculation and confirm the displayed result.
- [ ] Insert a fraction, move the cursor, and edit numerator and denominator.
- [ ] Move the cursor left/right and delete characters around brackets and function templates.
- [ ] Enter an expression longer than the display width; verify the cursor remains visible.
- [ ] Open and close SHIFT, CATALOG, TOOLS, VAR and FUN menus.
- [ ] Switch DEG/RAD and verify a trigonometric calculation changes appropriately.

## History, settings and persistence
- [ ] Open history, restore a previous calculation, and close the dialog.
- [ ] Clear history and confirm it stays cleared after reopening the app.
- [ ] Disable history, calculate again, and confirm new calculations are not saved.
- [ ] Change theme, result format and angle mode; force-stop and reopen the app.
- [ ] Confirm saved settings and stored variables persist.

## Stability
- [ ] Rapidly tap several different keys; the app remains responsive.
- [ ] Open/close dialogs repeatedly; no layout or input state gets stuck.
- [ ] Background the app and return; current expression is restored as expected.
- [ ] No crash occurs during normal use.

## Record findings

| Item | Result / notes |
|---|---|
| Phone model | |
| Android version | |
| Display size / font size | |
| Main screen fit | |
| Key touch accuracy | |
| Expression editing | |
| History and settings | |
| Crashes / other defects | |

Mark a test as failed if any part of the interface is clipped or cannot be operated reliably. Capture a screenshot and note the exact steps for each failure.
