package app.morphe.extension.shared.patches.toolkit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Optional "Toolkit" button on the Photos album screen. One tap opens the Toolkit on the Albums
 * source with that album ticked. OFF by default: while off, the album screen is left untouched
 * and this class does nothing beyond reading one preference.
 */
public final class AlbumToolkitShortcut {

    private static final String PREFS = "morphe_settings", KEY_ENABLED = "morphe_album_toolkit_shortcut";
    private static final String BUTTON_TAG = "morphe_album_toolkit_button";
    /** Extras the album screen is opened with (Google Photos 8.x). */
    private static final String[] KEY_EXTRAS = {"envelope_media_key", "album_media_key"};
    private static final String COLLECTION_EXTRA = "com.google.android.apps.photos.core.media_collection";
    private static final int MAX_TEXTS = 200, MAX_DEPTH = 3;

    private AlbumToolkitShortcut() {}

    public static boolean isEnabled(Context context) {
        try {
            return context != null && context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false);
        } catch (Throwable t) { return false; }
    }

    public static void setEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    /** Injected at the start of the album screen's {@code onCreate}. */
    public static void onAlbumCreate(Activity activity) {
        try {
            if (activity == null || !ToolkitBindings.isPatchIncluded() || !isEnabled(activity)) return;
            // The screen has no content yet; add the button once this launch has been laid out.
            new Handler(Looper.getMainLooper()).post(() -> attach(activity, true));
        } catch (Throwable ignored) {}
    }

    private static void attach(Activity activity, boolean mayRetry) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            View found = activity.findViewById(android.R.id.content);
            if (!(found instanceof FrameLayout) || found.getHeight() == 0) {
                if (mayRetry) new Handler(Looper.getMainLooper()).postDelayed(() -> attach(activity, false), 600);
                return;
            }
            FrameLayout content = (FrameLayout) found;
            if (content.findViewWithTag(BUTTON_TAG) != null) return;

            float d = activity.getResources().getDisplayMetrics().density;
            TextView button = MorpheUiPrimitives.pillButton(activity, d, Theme.get(activity), "Toolkit", true, () -> open(activity));
            button.setTag(BUTTON_TAG);
            button.setContentDescription("Open this album in the Toolkit");
            button.setElevation(6 * d);
            int side = MorpheUiPrimitives.dp(d, 16);
            button.setPadding(side, MorpheUiPrimitives.dp(d, 10), side, MorpheUiPrimitives.dp(d, 10));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
            lp.setMarginStart(side);
            lp.bottomMargin = MorpheUiPrimitives.dp(d, 20) + navigationBarOverlap(activity, content);
            content.addView(button, lp);
        } catch (Throwable ignored) {}
    }

    /** How much of the bottom of {@code content} sits under the navigation bar, in pixels. */
    private static int navigationBarOverlap(Activity activity, View content) {
        try {
            WindowInsets insets = content.getRootWindowInsets();
            View decor = activity.getWindow().getDecorView();
            if (insets == null || decor.getHeight() == 0) return 0;
            int[] at = new int[2];
            content.getLocationInWindow(at);
            int gapBelowContent = decor.getHeight() - (at[1] + content.getHeight());
            return Math.max(0, insets.getSystemWindowInsetBottom() - gapBelowContent);
        } catch (Throwable t) { return 0; }
    }

    private static void open(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed() || !isEnabled(activity)) return;
        List<String> texts = albumTexts(activity);
        Context app = activity.getApplicationContext();
        Utils.runOnBackgroundThread(() -> {
            String found = null;
            try {
                StorageScanner.AccountInfo account = StorageScanner.getActiveAccount(app);
                List<String> keys = new ArrayList<>();
                for (StorageScanner.AlbumInfo album : StorageScanner.getAvailableAlbums(account)) keys.add(album.mediaKey);
                found = AlbumSearch.pickKey(keys, texts);
            } catch (Throwable ignored) {}
            String key = found;
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (key == null) MorpheUiPrimitives.toast(activity, "Could not tell which album this is. Pick it under Select Albums.", true);
                NativeToolkitDialog.showForAlbum(activity, key);
            });
        });
    }

    /** Every string the album screen was opened with: the key extras first, then whatever its collection object holds. */
    private static List<String> albumTexts(Activity activity) {
        List<String> out = new ArrayList<>();
        try {
            Intent intent = activity.getIntent();
            if (intent == null) return out;
            intent.setExtrasClassLoader(activity.getClassLoader());
            Bundle extras = intent.getExtras();
            if (extras == null) return out;
            for (String name : KEY_EXTRAS) {
                String value = extras.getString(name);
                if (value != null && !value.isEmpty()) out.add(value);
            }
            Object collection = extras.get(COLLECTION_EXTRA);
            if (collection != null) {
                out.add(String.valueOf(collection));
                collectStrings(collection, 0, out, new IdentityHashMap<>());
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static void collectStrings(Object value, int depth, List<String> out, Map<Object, Boolean> seen) {
        if (value == null || depth > MAX_DEPTH || out.size() >= MAX_TEXTS || seen.put(value, Boolean.TRUE) != null) return;
        for (Class<?> c = value.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String owner = c.getName();
            if (owner.startsWith("java.") || owner.startsWith("android.") || owner.startsWith("kotlin.")) return;
            for (Field field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    Object inner = field.get(value);
                    if (inner instanceof String) {
                        if (!((String) inner).isEmpty() && out.size() < MAX_TEXTS) out.add((String) inner);
                    } else {
                        collectStrings(inner, depth + 1, out, seen);
                    }
                } catch (Throwable ignored) {}
            }
        }
    }
}
