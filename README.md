# Calculator — Android

A phone calculator for Android, written in **Kotlin** with an
**HTML/CSS/JavaScript** interface running in a `WebView`. It does two things:
evaluates arithmetic expressions, and converts between 34 pairs of units across
seven categories.

**[Download the latest APK →](https://github.com/pandasuryanarayan/CALCULATOR/releases/latest)**
(signed, Android 7.0+, standard & optimized builds)

| | |
|---|---|
| Package | `com.suryanarayan.calculator.kotlin` |
| Version | 0.7.2 (versionCode 10) |
| Minimum Android | 7.0 (SDK 24) |
| APK variants | Standard R8 release & optimized (R8 + minified assets + level-9 ZIP) |
| Licence | GPL-3.0 |

## Install

1. Download `Calculator-Kotlin-0.7.2-android-optimized.apk` (recommended) or
   `Calculator-Kotlin-0.7.2-android.apk` from the
   [latest release](https://github.com/pandasuryanarayan/CALCULATOR/releases/latest).
2. Copy it to the phone and open it, or run `adb install Calculator-Kotlin-0.7.2-android-optimized.apk`.
3. Allow "install unknown apps" for your browser or file manager when prompted.

It is signed with a real release key, not a debug key, so updates install over
the top of each other.

## The two screens

### Calculator

A 4×6 keypad with a live preview of the running expression.

- `+ − × ÷ ^ %`, brackets, unary minus, `√`, `±`
- implicit multiplication: `2(3+4)`, `3sqrt(9)`
- functions: `sqrt`, `cbrt`, `abs`, `sin`, `cos`, `tan`, `ln`, `log`, `exp`
- constants: `pi`, `e`
- live `= result` preview as you type, and chained evaluation after `=`:
  `2+3=` then `×2=` gives `10`
- **history**: the clock button in the top-right corner opens a sheet with the
  last 20 calculations, newest first. It survives restarts (stored in the
  WebView's local storage), tapping a plain-number result puts it back into the
  expression, and **Clear** needs two taps ("Tap again") so a stray tap cannot
  wipe it. The badge on the button shows how many entries are stored. Each row
  has a **copy button** that puts that result on the clipboard.
- results formatted to at most ten decimals, scientific notation outside
  `1e-9 .. 1e12`
- **selectable display**: long-press the number to get Android's selection
  handles and a small menu with **Copy** (the selection, or the whole
  expression) and **Paste** (clipboard text, normalised — `×`→`*`, `÷`→`/`,
  `√`→`sqrt`, anything the engine cannot read dropped). Both go through
  Android's ClipboardManager via the bridge, so no WebView clipboard limits.

### Converter

34 conversions in seven categories, result updating as you type.

| Category | Conversions |
|---|---|
| Length | cm→m, m→cm, cm→km, m→km, mm→cm, cm→mm |
| Time | hr→sec, sec→hr, hr→min, min→hr |
| Data | bytes→bits, bits→bytes, KB→bytes, MB→KB, GB→MB, bytes→KB, KB→MB, MB→GB |
| Area | m²→cm², cm²→m² |
| Volume | litres→ml, ml→litres, m³→cm³, cm³→m³ |
| Mass | kg→g, g→kg, tons→kg, kg→tons |
| Temperature | °C→K, K→°C, °C→°F, °F→°C, °F→K, K→°F |

## Languages

The globe button in the top-right corner switches between **English and 14
Indian languages**: Assamese, Bengali, Gujarati, Hindi, Kannada, Kashmiri,
Malayalam, Marathi, Nepali, Odia, Punjabi, Sanskrit, Tamil and Telugu. The app
opens in your device language when it is one of them, and remembers your choice.

Three things are localised:

- **Interface text** — tabs, history sheet, Clear / Tap again / Close, the empty
  state, Copy / Paste.
- **Numerals** — the display, result preview, history and the keypad digits use
  the language's own digits: `०१२३` Devanagari, `০১২৩` Bengali/Assamese,
  `੦੧੨੩` Gurmukhi, `૦૧૨૩` Gujarati, `୦୧୨୩` Odia, `௦௧௨௩` Tamil, `౦౧౨౩` Telugu,
  `೦೧೨೩` Kannada, `൦൧൨൩` Malayalam, `۰۱۲۳` Kashmiri.
- **Unit names** — the 34 conversions show real words, not abbreviations:
  `cm → m` reads `सेंटीमीटर → मीटर`, `சென்டிமீட்டர் → மீட்டர்`,
  `চেণ্টিমিটাৰ → মিটাৰ`, and so on.

The engine itself never sees a translated character: numbers are localised only
when drawn, and pasted text is mapped back from native digits before it is
evaluated (`१२.५*२` pastes as `12.5*2`). All the strings live in one file,
`app/src/main/assets/i18n.js`.

## How it works

One Kotlin `Activity` hosts a `WebView` that loads assets bundled inside the
APK — nothing is fetched from the network, and the app declares no `INTERNET`
permission. The UI is plain HTML/CSS/JS; all arithmetic and every conversion
happen in Kotlin, behind a `@JavascriptInterface`:

```js
JSON.parse(window.AndroidCalc.evaluate("2+3"))       // { ok: true, value: "5" }
JSON.parse(window.AndroidCalc.convert("c_f", "100")) // { ok: true, value: "212" }
JSON.parse(window.AndroidCalc.catalog())             // the converter catalogue
```

The catalogue is handed to the UI as JSON, so the conversion list is defined in
exactly one place — `UnitConverter.kt` — and never duplicated in JavaScript.

## Appearance (Glassmorphism + Day / Night Mode)

The interface uses frosted translucent glass surfaces (`backdrop-filter: blur`),
specular rim highlights, soft ambient depth orbs, and high-contrast typography
across every screen — tabs, display card, keypad, unit converter, history sheet,
language picker, and floating Copy/Paste menu.

- Follows the Android system day/night theme automatically via `prefers-color-scheme`
  and native `values/` + `values-night/` resources.
- Sun/moon button in the top toolbar toggles between day and night mode manually
  and saves your choice across restarts.
- `MainActivity` and `CalculatorBridge` sync the Android status bar, navigation
  bar, icon polarity, and WebView background with the active theme.

## Project layout

```
android-kotlin/
    app/src/main/java/com/suryanarayan/calculator/kotlin/
        CalculatorEngine.kt    tokenizer + recursive-descent parser
        UnitConverter.kt       the 34 conversions, grouped by category
        CalculatorBridge.kt    the @JavascriptInterface the UI talks to
        MainActivity.kt        WebView host & system theme sync
    app/src/main/assets/
        index.html styles.css main.js i18n.js   the glassmorphism UI
    app/src/test/java/...      JVM unit tests
.github/workflows/
    android-kotlin.yml         CI: test, build standard + optimized signed APKs, upload artifacts
    release-apk.yml            Release: download artifacts and publish GitHub Release with notes
```

## Build

Requires JDK 17, Android SDK 34 and Gradle 8.7+.

```bash
cd android-kotlin
gradle test             # 16 JVM unit tests
gradle assembleRelease  # app/build/outputs/apk/release/app-release-unsigned.apk
```

Or open `android-kotlin/` in Android Studio and press Run.

## Tests

`gradle test` runs 16 JVM tests: eight for the expression engine (precedence,
right-associative `^`, unary minus, unicode operators, percent, functions,
constants, every error path, number formatting) and eight for the converter
(each category, the temperature offsets, the JSON catalogue, unknown ids).

Every conversion factor was also checked against the original Python
implementation at 204 sample points, with no mismatches.

## CI, optimization, and releases

- **`.github/workflows/android-kotlin.yml`** runs unit tests and web asset checks,
  builds both the **standard release APK** (`R8` full mode, resource shrinking,
  PNG crunching, stripped VCS/dependency metadata) and an **optimized release APK**
  (adds minified JS/CSS via `esbuild`, collapsed HTML, and zlib level-9 ZIP
  recompression keeping `resources.arsc` uncompressed for Android 11+), `zipalign`s
  and signs both with `apksigner`, generates `SHA256SUMS.txt` and
  `release-metadata.json`, and uploads them as GitHub Actions artifacts.
- **`.github/workflows/release-apk.yml`** runs automatically after
  `Build Kotlin APK` succeeds on `main` (or via manual `workflow_dispatch`),
  downloads the signed APK artifacts, generates release notes with exact sizes,
  savings, and SHA-256 checksums, and publishes them to the repository's GitHub
  Releases section.

Release builds keep ProGuard rules for the JavaScript bridge — the WebView
resolves those methods reflectively, so the class and its `@JavascriptInterface`
methods must survive. The signing key lives in repository secrets —
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD` — and is never committed. Every future release must be
signed with the same key, or Android refuses to upgrade in place.

## Branches

- `main` — this Android app.
- `python-calc` — the original command-line Python calculator
  (`CALCULATOR.py`), kept for reference. The unit conversions in this app were
  ported from it.

## Licence

GPL-3.0 — see [LICENSE](LICENSE).
