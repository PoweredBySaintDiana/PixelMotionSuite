package dev.pixelsuite.status;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;

final class StatusIconTint {
    static void apply(Drawable drawable, ColorStateList tint) {
        // DrawableContainer.setColorFilter(null) still sets mHasColorFilter=true.
        // On the next LevelList child change, that flag prevents tint propagation.
        // A fresh Q signal has no filter; never "clear" an absent one.
        if (drawable.getColorFilter() != null) drawable.setColorFilter(null);
        drawable.setTintList(tint);
        drawable.invalidateSelf();
    }
}
