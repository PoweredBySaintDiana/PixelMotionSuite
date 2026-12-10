# Classic appearance foundation

User-selected defaults: **8dp** software surface radius, Google blue accents,
white light surfaces, neutral black/gray dark surfaces. Enter a nonnegative
whole number in dp. Set 0 for square corners. Rounding and palette have independent default-on switches
under the settings page's system appearance group. This is the appearance
foundation for the forthcoming Android 10 shade port; it does not replace the
Android 17 shade layout or transplant the notification engine.

## Resource paths

`ClassicCorners` overrides only explicitly named dimension resources in SystemUI
and Pixel Launcher. The overrides are returned at read time, including after
configuration changes, and respect display density. Notification background and
outline read the same main radius. Small nested notification corners remain
`min(4dp, selected radius)`. Launcher uses `task_corner_radius_override`; its
existing interpolation to the physical fullscreen window radius remains native.
Physical screen corner resources, navigation insets, icon masks, circle-shaped
controls and shadow dimensions are not targets.

Positive notification radii use the Capsule G2 profile port in `CapsulePath`.
The port preserves the native layer bounds, paint, stroke, and animated top and
bottom radii. `NotificationCorners` changes the native background layer paths
as they are built, including where those layers supply a ripple mask. The
notification outline and content clip use the same curve with their native
clipping bounds. The notification shade's outer background and clipping path,
QS tile shapes and dialog backgrounds, and the Launcher task thumbnail, title
and task menu also use the Capsule curve. During a swipe from an app, the live
surface uses the compositor's radius-based clipping. When the swipe settles
in overview and Quickstep has a snapshot, Launcher swaps to the snapshot
with the smooth thumbnail outline.

The workspace, Dock and app drawer icon masks and the hotseat search bar
share the Launcher icon radius setting. It inherits the system radius until
a separate Launcher icon radius is saved.

SystemUI's normal `ThemeOverlayController.newFabricatedOverlay("neutral")`
additionally receives framework dialog-radius resources. This lets processes
that inherit the system dialog theme use the chosen value without expanding
LSPosed scope to every app. Dimensions use the actual Android 17
`FabricatedOverlay.setResourceValue(String, float, unit, configuration)` API.
The integer overload only accepts integer/color types and must not be passed
`TYPE_DIMENSION`. The native theme transaction registers and updates this overlay.
Framework overlay policy/application still requires real-device validation;
construction alone does not verify the system overlay manager's final mapping.

## Fixed colors

When the palette switch is on, `createOverlays` receives Google blue as the fixed
seed. A ThreadLocal confines changes to that call. The generated framework color
entries receive explicit, fixed blue and neutral values from `ClassicPalette`.
Both legacy tonal resources and Android 17 light/dark semantic roles, including
the active/inactive shade controls, are handled. Error colors retain the native
blue-seeded generation. Unrelated overlay setters are unaffected, and the
ThreadLocal is restored even when native creation fails. Known small native
callers are deoptimized once so existing dex profiles cannot bypass the hooks.

This uses the native overlay infrastructure with a fixed palette; it does not
stop the theme service. Wallpaper, theme and user changes can rebuild overlays
normally and obtain the same requested colors. There are no root background
services, polling timers or per-frame color changes. Existing wallpaper/theme
settings are not written. Disabling a switch and restarting the relevant
processes returns to native resource and palette generation. Apps that draw
their own shapes/colors independently may not follow the system theme.

The module's `classic_*` resource colors are also ready for the original-layout
shade adapter. They have explicit light/night variants and do not alias Monet.

## Reference and verification

G-VisualMod's UI Radius feature was inspected to identify framework/SystemUI
resource names and the multi-target approach. Its code/scripts/artwork are not
copied into this Apache-2.0 project. Eight dp is the user's preferred uniform
style, not a claim that every Android 11 component used one common radius.

Local tests cover palette contrast and light/dark roles, multiple wallpaper
inputs, independent toggles, exception cleanup, preservation of unrelated
resources, all six radii and density/configuration reloads. UI tests cover the
8dp default, saved values, failure rollback and switch dependencies. The device
probe constructs actual Android 17 theme objects without registering overlays;
it is separate from validation of the final live theme transaction.
