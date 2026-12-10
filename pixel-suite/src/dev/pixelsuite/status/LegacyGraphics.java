package dev.pixelsuite.status;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;

/** External resource/Kotlin ABI bridges; original graphic instructions remain in smali. */
public final class LegacyGraphics {
    static Context context(Context host) {
        Resources source = StatusIconAssets.resources(host);
        Resources adapted = new Resources(source.getAssets(), host.getResources().getDisplayMetrics(), host.getResources().getConfiguration()) {
            private int mapped(int id) { return StatusIconAssets.legacyId(host, id); }
            @Override public String getString(int id) { return source.getString(mapped(id)); }
            @Override public int getInteger(int id) { return source.getInteger(mapped(id)); }
            @Override public boolean getBoolean(int id) { return source.getBoolean(mapped(id)); }
            @Override public float getFloat(int id) { return source.getFloat(mapped(id)); }
            @Override public float getDimension(int id) { return source.getDimension(mapped(id)); }
            @Override public int getDimensionPixelSize(int id) { return source.getDimensionPixelSize(mapped(id)); }
            @Override public TypedArray obtainTypedArray(int id) { return source.obtainTypedArray(mapped(id)); }
            @Override public Drawable getDrawable(int id, Resources.Theme theme) {
                // Home, keyguard and shade use opposite tints at the same time.
                // Isolate nested LevelList/Vector state before the Q constructor
                // applies its initial tint, not only after wrapping the drawable.
                return source.getDrawable(mapped(id), theme).mutate();
            }
        };
        return new ContextWrapper(host) { @Override public Resources getResources() { return adapted; } };
    }

    public static final class ColorIds {
        public static final int batterymeter_plus_color=0x7efc0001;
        public static final int dark_mode_icon_color_single_tone=0x7efc0002;
        public static final int light_mode_icon_color_single_tone=0x7efc0003;
    }
    public static final class ArrayIds {
        public static final int batterymeter_color_levels=0x7efc0004, batterymeter_color_values=0x7efc0005;
    }
    public static final class DimenIds { public static final int signal_icon_size=0x7efc0006; }
    public static final class SystemDimenIds { public static final int status_bar_horizontal_padding=0x7efc0009; }
    public static final class DrawableIds { public static final int ic_cast=0x7efc0007,ic_cast_connected_fill=0x7efc0008; }
    public static final class Utils {
        public static int getThemeAttributeId(TypedArray values,int index,int fallback) {
            android.util.TypedValue value=new android.util.TypedValue();
            return values.getValue(index,value)&&value.type==android.util.TypedValue.TYPE_ATTRIBUTE?value.data:fallback;
        }
        public static int getColorStateListDefaultColor(Context context,int id) {
            return StatusIconAssets.resources(context).getColorStateList(StatusIconAssets.legacyId(context,id),context.getTheme()).getDefaultColor();
        }
        public static int getColorAttrDefaultColor(Context context,int attr) {
            TypedArray values=context.obtainStyledAttributes(new int[]{attr});
            try{return values.getColor(0,0xfff44336);}finally{values.recycle();}
        }
    }
    public interface Function0 { Object invoke(); }
    public static abstract class Lambda implements Function0 { public Lambda(int ignored){} }
    public static final class Marker { }
    public static final class Unit { public static final Unit INSTANCE=new Unit(); }
    public static final class Checks {
        public static void checkParameterIsNotNull(Object value,String name) { if(value==null)throw new IllegalArgumentException(name); }
        public static void checkExpressionValueIsNotNull(Object value,String name) { if(value==null)throw new IllegalStateException(name); }
    }
    public static final class Paths {
        private static java.lang.reflect.Method parse;
        public static synchronized android.graphics.Path createPathFromPathData(String data) {
            try {
                if(parse==null)parse=Class.forName("dev.pixelsuite.status.ported.androidx.core.graphics.PathParser",true,
                        LegacyGraphics.class.getClassLoader()).getMethod("createPathFromPathData",String.class);
                return (android.graphics.Path)parse.invoke(null,data);
            }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        }
    }
}
