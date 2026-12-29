# AstroCalculator

Native Android astronomy calculations, in English and Greek, with the navy/amber style of MarsEvents and Seeing. Package `org.ibsoft.astrocalculator`; Android 8.0+.

## Features

- 23 calculator screens: focal length/ratio, magnification and exit pupil, eyepiece choice, maximum magnification, visual and field-stop FOV, resolving power, limiting magnitude, light grasp, binocular fields, pixel scale/size, sensor size, camera FOV, sampling suitability, filter size, dust distance, guidescope ratio and unit conversions.
- Original formula explanations, validated inputs, decimal comma support and saved per-calculator setups.
- Native field comparison diagram with rotatable imaging frames, visual circles, target dimensions and multiple equipment comparisons.
- Import local images, measure solar/lunar features or dust-shadow diameters, place Earth-scale symbols, remove annotations and export PNG.
- Local Sun/Moon distance and angular diameter from Astronomy Engine; manual whole-disk calibration for resized images.
- English/Greek, night colours, local settings and creator credits.

No network permission, WebView, analytics or remote calculation service. No branded-equipment database or downloaded sky-survey imagery is bundled. Enter specifications and target sizes manually. See [calculator coverage](docs/CALCULATOR-COVERAGE.md) for precise differences and scientific assumptions.

## Build

JDK 17, Android SDK 37.2, Gradle wrapper included:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew :app:assembleRelease :app:lintRelease
```

The release signing helper retains the same local Android debug certificate used for the earlier test apps. It creates a non-debuggable APK suitable for direct testing, not Google Play publication. Private signing keys are not in the project.

## Credits

Ioannis (Yannis) A. Bouhras · IBSoft.
Independent implementation inspired by the collection at https://astronomy.tools/calculators . Astronomy Engine © Don Cross, MIT licence bundled in the app. No website scripts or page text are redistributed.
