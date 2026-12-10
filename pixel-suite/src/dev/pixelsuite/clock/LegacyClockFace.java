package dev.pixelsuite.clock;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.Rect;
import android.graphics.Color;
import android.transition.TransitionManager;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextClock;
import android.util.TypedValue;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** Inflates Q's real TextClock subtree and calls its unchanged clock-switch class. */
final class LegacyClockFace {
    static final class Host extends FrameLayout {
        View activeFace;
        ClockPlacement placement;
        Host(Context context) { super(context); }
        @Override protected void onMeasure(int width,int height) {
            super.onMeasure(width,height);
            TextClock time=(TextClock)findViewById(ClockServices.Ids.default_clock_view);
            if(time==null || time.getBaseline()<0)return;
            Rect digits=new Rect();time.getPaint().getTextBounds("0123456789:",0,11,digits);
            String text=time.getText().toString();Rect actual=new Rect();
            time.getPaint().getTextBounds(text,0,text.length(),actual);
            // Host fonts reserve more descent space than Q's font. Retain the
            // real glyphs and Q's 4dp bottom padding, then place Smartspace below
            // that visible block rather than below the unused font-line tail.
            int bottom=time.getBaseline()+Math.max(digits.bottom,actual.bottom)+time.getPaddingBottom();
            setMeasuredDimension(getMeasuredWidth(),resolveSize(Math.min(getMeasuredHeight(),bottom),height));
        }
        float digitsCenterY() {
            TextClock time=(TextClock)findViewById(ClockServices.Ids.default_clock_view);
            if(time==null || time.getBaseline()<0)return getMeasuredHeight()/2f;
            Rect bounds=new Rect();String text=time.getText().toString();
            time.getPaint().getTextBounds(text,0,text.length(),bounds);
            float top=0;
            for(View child=time;child!=this && child.getParent() instanceof View;child=(View)child.getParent())
                top+=child.getTop();
            return top+time.getBaseline()+(bounds.top+bounds.bottom)/2f;
        }
    }
    final ViewGroup view;
    private final ViewGroup clock;
    private final TextClock regular, bold;
    private final Method refresh, darkAmount, textColor, showingHeader;

    LegacyClockFace(Context host, boolean small) throws Exception {
        Context context = ClockServices.context(host);
        Class<?> type = Class.forName("dev.pixelsuite.clock.ported.KeyguardClockSwitch", true, ClockServices.class.getClassLoader());
        Constructor<?> constructor = type.getConstructor(Context.class, AttributeSet.class,
                ClockServices.StatusController.class, ClockServices.SysuiColorExtractor.class, ClockServices.Manager.class);
        refresh = type.getMethod("refresh"); darkAmount = type.getMethod("setDarkAmount", float.class);
        textColor = type.getMethod("setTextColor", int.class);
        showingHeader = type.getDeclaredMethod("setKeyguardShowingHeader", boolean.class); showingHeader.setAccessible(true);
        LayoutInflater inflater = LayoutInflater.from(host).cloneInContext(context);
        inflater.setFactory2(new LayoutInflater.Factory2() {
            @Override public View onCreateView(String name, Context c, AttributeSet attrs) { return onCreateView(null,name,c,attrs); }
            @Override public View onCreateView(View parent, String name, Context c, AttributeSet attrs) {
                if ("TextClock".equals(name) || "android.widget.TextClock".equals(name))
                    return new ClockServices.LegacyTextClock(c,attrs);
                if (!type.getName().equals(name)) return null;
                try { return (View) constructor.newInstance(c, attrs, ClockServices.STATUS,
                        new ClockServices.SysuiColorExtractor(), new ClockServices.Manager()); }
                catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
            }
        });
        clock = (ViewGroup) inflater.inflate(ClockServices.id(context.getResources(),"layout","qclock_keyguard_clock_switch"), null, false);
        // Native preview/external-display layouts read view.context.resources.
        // Their IDs belong to SystemUI, not our relocated Q resource table.
        // Keep a host-context outer face and isolate Q's assets in its subtree.
        view = new Host(host);
        view.addView(clock,new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
        view.setClipChildren(false); view.setClipToPadding(false);
        regular = (TextClock) view.findViewById(ClockServices.Ids.default_clock_view);
        bold = (TextClock) view.findViewById(ClockServices.Ids.default_clock_view_bold);
        if (regular == null || bold == null) throw new IllegalStateException("Q clock layout unavailable");
        // Honor an installed headline font overlay. Q's APK references a framework
        // family rather than carrying a font; retain the bundled light fallback if absent.
        int familyId = host.getResources().getIdentifier("config_headlineFontFamily","string","android");
        if (familyId != 0) {
            String family = host.getResources().getString(familyId);
            if (!family.trim().isEmpty()) {
                regular.setTypeface(Typeface.create(family, Typeface.NORMAL));
                bold.setTypeface(Typeface.create(family, Typeface.BOLD));
            }
        }
        // A17's compact slot means ordinary notifications. Q's small/bold face
        // instead meant a Slice header (e.g. upcoming alarm), not notifications.
        // Both API slots retain the regular Q clock; notification changes move
        // the same outer face and date row without changing type size or weight.
        showingHeader.invoke(clock, false);
        type.getMethod("setShowCurrentUserTime", boolean.class).invoke(clock, true);
        TransitionManager.endTransitions(clock);
        bold.setVisibility(View.GONE);
        // Requested display-size adaptation. Keep a single size before/after
        // notifications and trim font padding that grew with the host font.
        regular.setTextSize(TypedValue.COMPLEX_UNIT_DIP,44);
        regular.setIncludeFontPadding(false);
        // Q owned a full-width status block. A17 measures each clock face as an
        // intrinsic-size item; MATCH_PARENT here consumes the entire display.
        // Adapt only geometry, keeping the imported XML and switch code intact.
        wrapWidth(view.findViewById(ClockServices.Ids.clock_view));
        wrapWidth(regular); wrapWidth(bold);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { tick(); }
            @Override public void onViewDetachedFromWindow(View v) {
                TransitionManager.endTransitions(clock);
            }
        });
        view.measure(View.MeasureSpec.makeMeasureSpec(host.getResources().getDisplayMetrics().widthPixels,
                View.MeasureSpec.AT_MOST),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
    }

    private static void wrapWidth(View child) {
        ViewGroup.LayoutParams params = child.getLayoutParams();
        params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        child.setLayoutParams(params);
    }

    void tick() { try { refresh.invoke(clock); } catch (ReflectiveOperationException error) { ClassicClock.warn(error); } }
    void timezone(String id) { regular.setTimeZone(id); bold.setTimeZone(id); tick(); }
    void theme(int value) { updateColor(); }
    void doze(float amount) {
        float doze = Math.max(0f, Math.min(1f, amount));
        try { darkAmount.invoke(clock, doze); } catch (ReflectiveOperationException error) { ClassicClock.warn(error); }
        ((ClockServices.LegacyTextClock)regular).shadow(doze);
        ((ClockServices.LegacyTextClock)bold).shadow(doze);
        updateColor();
    }
    private void updateColor() {
        // Keep Q's digits white across wallpaper/theme changes and doze.
        try { textColor.invoke(clock, Color.WHITE); }
        catch (ReflectiveOperationException error) { ClassicClock.warn(error); }
    }
}
