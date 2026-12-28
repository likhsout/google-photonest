package app.morphe.extension.shared.patches.branding;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;

import app.morphe.extension.shared.Logger;

/**
 * Switches the launcher icon between the entries the "Custom branding" patch added.
 *
 * <p>Contract: nothing here runs until the user picks an icon in Morphe Settings. Until then every
 * launcher entry stays in the state the manifest gives it, so the app shows the icon it was patched
 * with. The choice is read back from the package manager, not from a preference, so it can never
 * disagree with what the launcher shows. No permission is needed: an app may always enable or
 * disable its own components.
 */
public final class AppIconSwitcher {

    @SuppressWarnings("deprecation")
    private static final int WITH_DISABLED = PackageManager.GET_DISABLED_COMPONENTS;

    private AppIconSwitcher() {}

    private static ComponentName component(Context context, String className) {
        return new ComponentName(context.getPackageName(), className);
    }

    private static boolean exists(Context context, String className) {
        try {
            context.getPackageManager().getActivityInfo(component(context, className), WITH_DISABLED);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * True when this build carries the patch's launcher entries. Adaptive icons need Android 8, so
     * the switcher stays hidden below it. Also puts the default entry back if a build change left
     * the app with no visible launcher entry.
     */
    public static boolean isAvailable(Context context) {
        try {
            if (context == null || Build.VERSION.SDK_INT < 26) return false;
            if (!exists(context, AppIconPlanner.DEFAULT_ALIAS)) return false;
            repair(context);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void repair(Context context) {
        PackageManager pm = context.getPackageManager();
        boolean defaultHidden = pm.getComponentEnabledSetting(component(context, AppIconPlanner.DEFAULT_ALIAS))
                == PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        if (!defaultHidden) return;
        boolean anyStyleOn = false;
        for (String style : AppIconPlanner.styles()) {
            String cls = AppIconPlanner.aliasClass(style);
            if (exists(context, cls) && pm.getComponentEnabledSetting(component(context, cls)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) anyStyleOn = true;
        }
        if (AppIconPlanner.needsRepair(true, anyStyleOn)) {
            pm.setComponentEnabledSetting(component(context, AppIconPlanner.DEFAULT_ALIAS),
                    PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
        }
    }

    /** The style whose launcher entry is switched on, or {@link AppIconPlanner#STYLE_DEFAULT}. */
    public static String current(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            for (String style : AppIconPlanner.styles()) {
                String cls = AppIconPlanner.aliasClass(style);
                if (exists(context, cls) && pm.getComponentEnabledSetting(component(context, cls)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) return style;
            }
        } catch (Throwable ignored) {}
        return AppIconPlanner.STYLE_DEFAULT;
    }

    public static String summary(Context context) { return AppIconPlanner.summary(current(context)); }

    /** Preview of a style, or of the patched default icon for {@link AppIconPlanner#STYLE_DEFAULT}. */
    public static Drawable preview(Context context, String style) {
        try {
            String res = AppIconPlanner.iconResourceName(style);
            if (res != null) {
                int id = context.getResources().getIdentifier(res, "mipmap", context.getPackageName());
                return id != 0 ? context.getResources().getDrawable(id, context.getTheme()) : null;
            }
            ActivityInfo info = context.getPackageManager().getActivityInfo(component(context, AppIconPlanner.DEFAULT_ALIAS), WITH_DISABLED);
            return info.loadIcon(context.getPackageManager());
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Makes {@code style} the only launcher entry. Returns false and changes nothing when the
     * switcher is not available in this build or the chosen style has no entry.
     */
    public static boolean apply(Context context, String style) {
        try {
            if (!isAvailable(context)) return false;
            String chosen = AppIconPlanner.normalize(style);
            if (!chosen.isEmpty() && !exists(context, AppIconPlanner.aliasClass(chosen))) return false;
            PackageManager pm = context.getPackageManager();
            for (AppIconPlanner.Step step : AppIconPlanner.plan(chosen)) {
                // Only the patch's own launcher aliases are ever switched, never a real activity.
                if (!AppIconPlanner.isAlias(step.className) || !exists(context, step.className)) continue;
                int state = step.state == AppIconPlanner.ENABLE ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : step.state == AppIconPlanner.DISABLE ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
                ComponentName name = component(context, step.className);
                if (pm.getComponentEnabledSetting(name) == state) continue;
                pm.setComponentEnabledSetting(name, state, PackageManager.DONT_KILL_APP);
            }
            return true;
        } catch (Throwable t) {
            Logger.printException(() -> "Error switching launcher icon", t);
            return false;
        }
    }

    /**
     * Restarts Google Photos through the launcher entry that is now switched on.
     *
     * <p>Recents remembers the entry a task was started through. A task started through an entry
     * that has since been switched off shows a blank icon or a blank name, so every task of this app
     * is removed first and a fresh one is started through the current entry.
     */
    public static void restartThroughCurrentEntry(Context context) {
        try {
            String style = current(context);
            String cls = style.isEmpty() ? AppIconPlanner.DEFAULT_ALIAS : AppIconPlanner.aliasClass(style);
            Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(component(context, cls))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            try {
                ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null) for (ActivityManager.AppTask task : am.getAppTasks()) task.finishAndRemoveTask();
            } catch (Throwable ignored) {}
            context.startActivity(intent);
            android.os.Process.killProcess(android.os.Process.myPid());
        } catch (Throwable t) {
            Logger.printException(() -> "Error restarting through the new launcher entry", t);
            try { app.morphe.extension.shared.Utils.restartApp(context); } catch (Throwable ignored) {}
        }
    }
}
