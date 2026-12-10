# Android 10 assistant corner hints

## test2 desktop extension

HomeAssistCorners installs only in the Pixel Launcher process under the existing
assistant-corner preference. It puts the same CornerOverlay/ported Q views inside
a MATCH_PARENT, non-interactive child of the launcher's DecorView at onCreate.
Normal Android parent measurement/layout supplies final portrait/landscape bounds
from the first frame. No post/layout-listener/draw/completion geometry correction
is added. Configuration changes rebuild the corner views before their next measure.

Native StateManager start/complete callbacks and activity resume/pause/window focus
control appearance. Only resumed, focused, settled NORMAL home in gesture navigation
on the awake, unlocked primary display can draw. Apps, drawer, overview, keyguard,
shade/assistant focus loss, hidden window and screen-off/doze hide the hints and
cancel their animations. State listeners and the screen receiver are removed at
activity destruction. There is no polling, new gesture recognizer or wakelock.

Native SystemUiController appearance changes supply black/white home colors using
the unchanged Q updateDarkness calculation. Lockscreen colors remain white. The
existing switch controls both hosts; restart Launcher and SystemUI after changing.
`test/home_assist.py` exercises lifecycle/failure/cleanup with fixtures; actual host
ABI, original pixels/animation and first-measure parent placement are checked by
`test/assist_assets_device.py` in an isolated app_process without a phone window.

The following notes describe the original lockscreen host, retained by this build.

Extracted from the user-provided `系统界面_10.apk`, SHA-256
`d0e694c96be84ac82e00e0ce463354eef5163d0c18e928a18122feb4bba6bbc6`.
Android Open Source Project, Apache License 2.0; see the root LICENSE and NOTICE.

`CornerHandleView.smali` retains the entire original curved path, stroke, rounded
ends and color calculation. `HandleAnimations.smali` contains the exact `fade`
and `getHandleAnimator` method bodies from `ScreenDecorations`, with a new empty
constructor. The appear animation retains all four stages: 750ms to 1.1 progress,
400ms to .97, 400ms to 1.02, 400ms to 1, with the original Bezier interpolators,
scale and side-specific translation.

Only the namespace and external ABI references are relocated. The synthetic
dimension IDs resolve the current display's physical corner radius, falling back
to framework round-corner resources; the original 15dp fallback remains. Theme
and MathUtils helpers reuse the existing back-arrow adapters. ArgbEvaluator's
hidden singleton maps to a cached evaluator. AnimatorSet.start maps to a helper
that records and starts the original animation, allowing cancellation on unlock.
The provenance file records all aliases and original class/method hashes.

The Android 17 adapter is new: it observes native lockscreen/doze state and
display events. Two original views are placed in the notification-shade root's
non-interactive ViewGroupOverlay at rotations 270 and 180 degrees. View bounds
expand for modern physical corner radii; the Q drawing path is unchanged.
The handles stay visible on an awake, unoccluded lockscreen in gesture navigation,
including the bouncer. They hide immediately on unlock, occlusion, screen-off or
doze, cancelling animation rather than continuing Q's retained 250ms hide fade.
They are absent in AOD, so no new static AOD elements are introduced.

No original reminder-learning policy, assistant service, gesture recognizer or
touch interception is transplanted. From test37, the native NavBarHelper receives
a scoped resource default of `true` for `config_assistTouchGestureEnabledDefault`.
The tested ROM defaults it to false, causing Quickstep's `assistantAvailable=false`
despite a configured and running Google voice interaction service. Only that
helper's stored Context is adapted after construction; unrelated resources,
the system-wide setting and other processes are unchanged. An explicit
`assist_touch_gesture_enabled=0` or `1` still takes precedence. The original helper
retains its selected-user, configured-component and gesture-navigation checks,
and notifies the original Quickstep assistant input consumer. Angle, distance,
timing, touch ownership, haptics and invocation stay native. The configured Google
assistant decides whether to show Gemini, including its normal lockscreen policy.
The independent switch defaults on; changing it requires a
SystemUI restart. There is no polling, repeating animator or wakelock. Listeners
and animation references are released when the host root detaches.

Validation:

- `test/classic_assist.py`: recover original class/method hashes by reversing aliases.
- `test/assist_assets_device.py`: isolated real-device rendering, host ABI, native
  animation stages/cancellation, portrait/landscape geometry and AOD visibility rules.
- `test/motion-ui.js`, `test/FeatureConfigTest.java`: switch persistence, rollback
  and isolation from the lockscreen clock.
