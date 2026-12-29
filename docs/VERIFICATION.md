# Verification — 29 December 2026

- Eight numerical test groups passed, including all 23 calculator defaults, independent reference cases, invalid numbers, domain constraints, decimal comma, binning and date-dependent Sun/Moon geometry.
- Build and Android release lint passed after the design update.
- Emulator checks with networking disabled passed for home/calculator access, save/load, persistence after restart, field comparison, solar ephemeris and English/Greek screens. Networking restored afterward.
- Native image import, line/circle marking and Earth-scale placement tested with a labelled synthetic 1000×1000 PNG. Export produced a valid 1000×1000 annotated PNG; source pixel coordinates were retained. The known 200-pixel span produced 110628.035 km under the default solar calibration.
- Signed release installed successfully on emulator, preserving app data. Signature v2/v3 and ZIP alignment verified. Manifest has no INTERNET permission; release is non-debuggable.
- Xiaomi installation was attempted but the device was disconnected. No Xiaomi installation or visual verification is claimed for this app.

The broad UI regression run precedes the final icon-only changes. Final home/settings screenshots visually verify the polished build. See CALCULATOR-COVERAGE.md for intentional differences from the online tool.

## 1.0.1 support button

Release build and lint passed. Signed with the existing key and installed successfully as an update on Xiaomi. Settings support button opens the previously supplied PayPal account with 4 EUR in an external browser; English and Greek labels provided. No payment initiated. The app itself retains no internet permission.
