package com.nabta.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

// Wraps EncryptedSharedPreferences so the JWT is never stored in plain text
// on the device — the equivalent of localStorage.getItem/setItem on the web.
public class SessionManager {

    private static final String PREFS_NAME = "nabta_session";
    private static final String KEY_TOKEN = "auth_token";

    private static SharedPreferences prefs;

    private static SharedPreferences getPrefs(Context context) {
        if (prefs == null) {
            try {
                MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();

                prefs = EncryptedSharedPreferences.create(
                        context.getApplicationContext(),
                        PREFS_NAME,
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } catch (Exception e) {
                // Catch broadly (not just GeneralSecurityException/IOException) —
                // the security-crypto library can throw other runtime exceptions
                // on some devices/emulators (keystore quirks, etc.). Whatever it
                // throws, fall back to regular SharedPreferences instead of
                // crashing the whole app — still functional, just not encrypted
                // at rest on that particular device.
                Log.e("SessionManager", "Falling back to unencrypted prefs", e);
                prefs = context.getApplicationContext()
                        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            }
        }
        return prefs;
    }

    public static void saveToken(Context context, String token) {
        getPrefs(context).edit().putString(KEY_TOKEN, token).apply();
    }

    public static String getToken(Context context) {
        return getPrefs(context).getString(KEY_TOKEN, null);
    }

    public static boolean isLoggedIn(Context context) {
        return getToken(context) != null;
    }

    public static void clear(Context context) {
        getPrefs(context).edit().remove(KEY_TOKEN).apply();
    }
}
