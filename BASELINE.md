# 2.4.2 development baseline

This development tree was restored from `PixelMotionSuite-v2.4.1-test38-source.zip`,
SHA-256 `0202ca77044d8bcbbcfe7625e9e8cdb90d413b2364bf02f68bd2fb5e5ea6dae6`.
The previous test68 development tree remains in `../PixelMotionSuite`.
This directory, `PixelMotionSuite-R38`, is the source for the new development line.

The only runtime changes from test38 are:

- An independent, default-off Android 11 QS artwork switch using 35 original
  vectors. Native Android 17 tile rendering owns size, color, state and actions.
- With the legacy clock enabled, daily forecast (feature 54) and paired-device
  battery (feature 25) text is placed immediately after native date/weather,
  separated by a middle dot. Template and legacy action payloads are supported.
  Headings and leading Today/今天/今日 and 已连接/电量 labels are removed.
  Unknown/incomplete cards remain native. Empty target updates remove the inline
  text. Other Smartspace targets, native date/weather and their click targets stay.
- The old forecast-card centering hook is replaced by target binding and date-row
  construction hooks. No new post/layout/draw/completion geometry hook is used.
- A compile-only `void deoptimizeMethod(Member)` signature is added for the real
  LSPosed API. Icon setup failures are isolated from subsequent feature loading.
- test2 adds the same original corner artwork/animation to the launcher window.
  Its MATCH_PARENT decoration is attached during onCreate and measured normally
  from the first frame. Native launcher state/lifecycle/focus and screen events
  control visibility, with no polling or gesture interception. Home colors follow
  native navigation-bar appearance; the lockscreen retains white corners.
- test3 changes the navigationBars provider from an empty inset to one physical
  pixel at its native gravity edge. The source keeps a direction for system hide
  handling while retaining minimal app reservation. Drawing/touch sizes stay.
- test4 hands workspace return animation ownership to horizontal page dragging.
  Before native pageBeginTransition, focused NORMAL Workspace with an accepted
  drag finishes the closing icon retained by the existing touch-continuation
  path, then clears only module workspace/Dock/row offsets and clipping leases.
  Page recognition, scrolling, snap/recoil and simple touches stay native/existing.

No test39–test68 panel, media, notification template, shade motion, scrim or
split-shade geometry implementation is imported. Baseline appearance/rounding
features remain at test38. Version codes 152–155 permit an update over test68 (151)
without uninstalling or discarding settings.

Offline device checks create no window, display or SystemUI service, and do not
install/restart the module. Final appearance still requires installation.
