package app.morphe.extension.shared.patches.backup.health;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.TimeZone;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Keeps the Backup Health history in an app-private preference file and shows it.
 *
 * <p>Contract: nothing is read or written while Backup Health is off, and the file is only
 * touched when the user opens the "Not backed up" list, starts a retry, or opens or clears the
 * history. No timer, service or receiver records anything in the background.
 */
public final class BackupHistoryStore {

    private static final String PREFS_NAME = "morphe_backup_health";
    private static final String KEY_HISTORY = "history_v1";
    private static final Object LOCK = new Object();

    private BackupHistoryStore() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static BackupHistory.State load(Context context) {
        try { return BackupHistory.decode(prefs(context).getString(KEY_HISTORY, null)); } catch (Throwable t) { return new BackupHistory.State(); }
    }

    private static void save(Context context, BackupHistory.State state) {
        BackupHistory.prune(state, System.currentTimeMillis(), TimeZone.getDefault());
        if (state.isEmpty()) prefs(context).edit().remove(KEY_HISTORY).apply();
        else prefs(context).edit().putString(KEY_HISTORY, BackupHistory.encode(state)).apply();
    }

    /**
     * Called off the UI thread after a successful scan: restores saved attempt counts, records
     * today's count and re-checks the items of earlier retries (read-only).
     */
    public static void onScan(Context context, BackupPendingScanner.Result result) {
        if (context == null || result == null || !result.error.isEmpty() || !BackupHealth.isEnabled(context)) return;
        try {
            synchronized (LOCK) {
                BackupHistory.State state = load(context);
                long now = System.currentTimeMillis();
                BackupHistory.prune(state, now, TimeZone.getDefault());
                BackupPendingPlanner.restoreAttempts(BackupHistory.attemptCounts(state));
                BackupHistory.recordDay(state, BackupHistory.dayOf(now, TimeZone.getDefault()), result.totalNotBackedUp, result.localTotal);
                for (BackupHistory.Retry retry : state.retries) {
                    if (!retry.accepted || retry.keys.isEmpty()) continue;
                    int[] found = BackupPendingScanner.checkKeys(context, retry.keys);
                    if (found != null) BackupHistory.resolveRetry(retry, found[0], found[1]);
                }
                save(context, state);
            }
        } catch (Throwable ignored) {}
    }

    /** Called off the UI thread after the user started a retry. */
    public static void onRetry(Context context, List<String> keys, boolean accepted) {
        if (context == null || !BackupHealth.isEnabled(context)) return;
        try {
            synchronized (LOCK) {
                BackupHistory.State state = load(context);
                BackupHistory.recordRetry(state, System.currentTimeMillis(), keys, accepted);
                save(context, state);
            }
        } catch (Throwable ignored) {}
    }

    public static void clear(Context context) {
        synchronized (LOCK) {
            prefs(context).edit().remove(KEY_HISTORY).apply();
            BackupPendingPlanner.resetAttempts();
        }
    }

    public static void show(Activity activity, Theme theme) {
        if (!BackupHealth.isEnabled(activity)) {
            Toast.makeText(activity, "Turn on Backup Health first", Toast.LENGTH_SHORT).show();
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;
        final Context app = activity.getApplicationContext();
        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, Math.max(220, (int) (dm.heightPixels / d * 0.55f)));
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 20), MorpheUiPrimitives.dp(d, 12));
        scroll.addView(layout);
        TextView body = MorpheUiPrimitives.bodyTv(activity, "Reading history…", 12.5f, theme.textPrimary);
        layout.addView(body);
        final String[] text = new String[1];
        TextView copy = MorpheUiPrimitives.pillButton(activity, d, theme, "Copy", false, () -> {
            if (text[0] != null) MorpheUiPrimitives.copyToClipboard(app, "Backup Health history", text[0], "History copied");
        });
        layout.addView(copy, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 12), 0, 0));

        MorpheUiPrimitives.createM3ActionDialog(activity, "Backup history", scroll, "Clear history", () -> {
            clear(app);
            Toast.makeText(app, "Backup history cleared", Toast.LENGTH_SHORT).show();
        }, true).show();

        Utils.runOnBackgroundThread(() -> {
            String report;
            synchronized (LOCK) { report = BackupHistory.formatReport(load(app), TimeZone.getDefault()); }
            final String shown = report;
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                text[0] = shown;
                body.setText(shown);
            });
        });
    }
}
