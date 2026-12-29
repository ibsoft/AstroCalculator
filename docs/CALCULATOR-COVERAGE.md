# Reference coverage

Reference index inspected 29 December 2026: https://astronomy.tools/calculators

| Reference tool | Native AstroCalculator equivalent |
|---|---|
| Focal length / ratio | Focal length; effective focal ratio |
| Magnification | Magnification / exit pupil; choose eyepiece; maximum magnification |
| Field of view calculations | True visual field; field-stop field |
| Telescope capabilities | Dawes/Rayleigh; limiting magnitude; light grasp |
| Binoculars | Linear/angular conversion; simple/angular apparent field |
| CCD calculators | Pixel scale; pixel size; sensor dimensions |
| CCD suitability | Sampling band from seeing bounds |
| CCD filter size | Minimum clear filter diameter |
| Dust / reflection | Distance calculator + native image pixel measurement |
| Annotate solar images | Date-based Sun scale and draggable Earth scale symbol; PNG export |
| Solar features | Date-based distance, line/circle image measurements; PNG export |
| Lunar features | Date-based distance, line/circle image measurements; PNG export |
| Guidescope suitability | Independent imaging/guide scales and ratio |
| Unit conversion | Inches ↔ millimetres |
| Field-of-view simulator | Native angular diagram with rotated camera/visual frames and multiple comparisons |

## Deliberate distinctions

- This app implements calculations independently in Kotlin. It does not redistribute website scripts, descriptions, equipment database or survey photographs.
- Equipment specifications are entered manually and calculator setups can be saved locally. There is no bundled branded-equipment catalogue.
- The FOV planner is a labelled angular-scale diagram with user-entered target dimensions, not an online sky-survey or planet-image simulator.
- Sensor dimensions use pixel size multiplied by pixel count; the reference page’s displayed division formula is dimensionally incorrect.
- Both the reference binocular convention and symmetric full-angle geometry are displayed.
- Sun/Moon distances use the existing MIT-licensed Astronomy Engine source. Dates mean 12:00 UTC, geocentric distance, 1900–2100. Solar nominal radius 695,700 km, lunar mean radius 1,737.4 km, Earth mean diameter 12,742 km.
- Solar/lunar feature lengths are projected distances, with no limb foreshortening, libration or surface correction. Whole-disk pixel calibration overrides equipment scale when supplied. Exports are downsampled to at most 2048 pixels per side, retaining measurement geometry in original-image pixels. Earth is a scale symbol, not a photograph.
- No network permission. All formulas, ephemerides, image measurements and exports run locally. Android document providers may themselves offer cloud files; choose on-device images for offline use.

## Formula sources

Individual pages under the reference index document the elementary optical formulae. The filter model is d(1−L/F)+LD/F; the guidance sampling band is seeing_min/3 through seeing_max/2. All explanatory text in the app is original.
Astronomy Engine: https://github.com/cosinekitty/astronomy (MIT; licence bundled in app).
