# Android 11 quick-settings artwork

These 35 vectors come from the supplied Android 11 SystemUI and framework-res
APKs. `provenance.json` records both APK hashes, original resource files and
adapted-resource hashes. `tools/import_rtile_icons.py` reproduces the import.

Only white resource references are resolved to literals and per-asset tint is
removed. Paths, viewport, intrinsic dimensions and path alpha are unchanged.
The Android 17 native renderer owns size, tint and state presentation. This is
an artwork port; animated material-symbol transitions are replaced by static R
vectors where mapped. No panel geometry or old animation code is transplanted.

`RTileIcons` scopes its resource mapping to the native QS `TileKt.getTileIcon`
boundary and the provider read within that call. It returns native `Icon.Loaded`
objects without editing the tile's state, icon, supplier or actions. Supplier
reads are observed, not repeated. Unknown resources and third-party drawables
retain their native path, including the module's network-mode text tile. The
adapter is opt-in and independent of the full classic-panel switch.

Supported native resource names cover Wi-Fi levels/no-internet/off, Bluetooth,
airplane, rotation, battery saver, torch, hotspot, location, inversion, dark mode,
night light, DND, data saver, screen recording, cast and NFC. Native cellular
SignalDrawable levels, newly introduced features and unknown resources remain
native. It does not replace editor/category or status-bar icons.

Source: Android Open Source Project, Apache License 2.0; see root LICENSE/NOTICE.
`test/rtile_sources.py` verifies source paths and permitted substitutions.
`RTileIconsDeviceTest` calls real A17 TileKt and providers in a separate process
and draws the vectors in software; it opens no window or virtual display.
