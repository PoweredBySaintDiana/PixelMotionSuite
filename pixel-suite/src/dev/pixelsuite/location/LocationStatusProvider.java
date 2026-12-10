package dev.pixelsuite.location;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Bundle;

/** Counts and state only; never persists locations, Wi-Fi identities or accounts. */
public final class LocationStatusProvider extends ContentProvider {
    public static final String URI = "content://dev.pixelmotion.a10.recents.location_status";
    private SharedPreferences prefs() {
        return getContext().createDeviceProtectedStorageContext().getSharedPreferences("location_status", Context.MODE_PRIVATE);
    }
    @Override public boolean onCreate() { return true; }
    private boolean permitted() {
        int uid = Binder.getCallingUid();
        if (uid == 0 || uid == 2000 || uid == getContext().getApplicationInfo().uid) return true;
        try { return uid == getContext().getPackageManager().getPackageUid("com.google.android.gms", 0); }
        catch (PackageManager.NameNotFoundException ignored) { return false; }
    }
    @Override public Bundle call(String method, String arg, Bundle extras) {
        if (!permitted()) throw new SecurityException("Caller is not Google Play services or the module");
        if ("report".equals(method) && extras != null) {
            prefs().edit().putString("state", extras.getString("state", "UNKNOWN"))
                    .putString("reason", extras.getString("reason", "none"))
                    .putLong("checked", extras.getLong("checked")).putLong("rejected", extras.getLong("rejected"))
                    .putLong("cell_selected", extras.getLong("cell_selected"))
                    .putLong("gms_version", extras.getLong("gms_version"))
                    .putInt("boot", extras.getInt("boot", -1)).putInt("pid", extras.getInt("pid", -1)).apply();
        }
        Bundle out = new Bundle(); SharedPreferences p = prefs();
        out.putString("state", p.getString("state", "NOT_INJECTED"));
        out.putString("reason", p.getString("reason", "none"));
        out.putLong("checked", p.getLong("checked", 0)); out.putLong("rejected", p.getLong("rejected", 0));
        out.putLong("cell_selected", p.getLong("cell_selected", 0)); out.putLong("gms_version", p.getLong("gms_version", 0));
        out.putInt("boot", p.getInt("boot", -1)); out.putInt("pid", p.getInt("pid", -1)); return out;
    }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { throw new UnsupportedOperationException(); }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException(); }
}
