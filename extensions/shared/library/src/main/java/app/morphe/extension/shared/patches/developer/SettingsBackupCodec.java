package app.morphe.extension.shared.patches.developer;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure text format for moving Morphe settings and flag overrides between installs.
 * One header line, then one marker line and one {@link FlagSnapshotCodec} document per section.
 * Nothing here touches Android; validation of untrusted input lives here so it can be tested offline.
 */
public final class SettingsBackupCodec {
    private SettingsBackupCodec() {}

    public static final String HEADER = "PHOTONEST-SETTINGS-V1";
    public static final String SECTION_FLAGS = "flags";
    public static final String SECTION_CUSTOM_FLAG_IDS = "custom_flag_ids";
    /** Preference files that hold Morphe's own switches. Anything else is ignored on import. */
    public static final List<String> SETTINGS_STORES = Arrays.asList(
            "morphe_settings", "morphe_privacy_prefs", "morphe_ui_prefs", "morphe_prefs");

    public static final int MAX_BYTES = 512 * 1024;
    public static final int MAX_ENTRIES_PER_SECTION = 4000;
    public static final int MAX_VALUE_CHARS = 8192;

    /** Key fragments that mark device-, account- or time-bound state, which must not travel. */
    private static final String[] EXCLUDED_FRAGMENTS = {
            "bucket", "timed_until", "last_time", "launch_", "account", "seeded", "token", "gaia",
            "media_key", "saved_creations", "snapshot", "card_", "file_", "manifest"};

    public static final class Backup {
        public final Map<String, Map<String, Object>> sections = new LinkedHashMap<>();
        public int total() { int n = 0; for (Map<String, Object> m : sections.values()) n += m.size(); return n; }
    }

    public static boolean isValidKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 120 || key.startsWith("_")) return false;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(c >= 'A' && c <= 'Z') && !(c >= '0' && c <= '9')
                    && c != '_' && c != '.' && c != '-' && c != ':') return false;
        }
        return true;
    }

    /** True when a settings key may be exported or imported (flags use {@link #isValidKey} only). */
    public static boolean isPortableSettingKey(String key) {
        if (!isValidKey(key)) return false;
        String k = key.toLowerCase(Locale.US);
        for (String f : EXCLUDED_FRAGMENTS) if (k.contains(f)) return false;
        return true;
    }

    private static boolean isPortableValue(Object v) {
        if (v instanceof Boolean || v instanceof Integer || v instanceof Long || v instanceof Float) return true;
        return v instanceof String && ((String) v).length() <= MAX_VALUE_CHARS;
    }

    /** Keeps only entries that are allowed in the given section. */
    public static Map<String, Object> filter(String section, Map<String, ?> raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (raw == null || !isKnownSection(section)) return out;
        boolean settings = SETTINGS_STORES.contains(section);
        boolean ids = SECTION_CUSTOM_FLAG_IDS.equals(section);
        for (Map.Entry<String, ?> e : raw.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (out.size() >= MAX_ENTRIES_PER_SECTION) break;
            if (!isPortableValue(v)) continue;
            if (settings ? !isPortableSettingKey(k) : !isValidKey(k)) continue;
            if (ids && !Boolean.TRUE.equals(v)) continue;
            out.put(k, v);
        }
        return out;
    }

    public static boolean isKnownSection(String section) {
        return SECTION_FLAGS.equals(section) || SECTION_CUSTOM_FLAG_IDS.equals(section) || SETTINGS_STORES.contains(section);
    }

    public static String encode(long timestampMs, Map<String, ? extends Map<String, ?>> sections) {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        if (sections != null) {
            for (Map.Entry<String, ? extends Map<String, ?>> e : sections.entrySet()) {
                if (!isKnownSection(e.getKey())) continue;
                Map<String, Object> clean = filter(e.getKey(), e.getValue());
                if (clean.isEmpty()) continue;
                sb.append('#').append(e.getKey()).append('\n')
                  .append(FlagSnapshotCodec.encode(e.getKey(), timestampMs, clean)).append('\n');
            }
        }
        return sb.toString();
    }

    /** Returns null when the text is not a settings export or breaks a size limit. */
    public static Backup decode(String text) {
        if (text == null || text.length() > MAX_BYTES) return null;
        String t = text.trim();
        if (!t.startsWith(HEADER) || t.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) return null;
        Backup backup = new Backup();
        String section = null;
        for (String line : t.split("\n")) {
            line = line.trim();
            if (line.isEmpty() || line.equals(HEADER)) continue;
            if (line.startsWith("#")) { section = line.substring(1).trim(); continue; }
            if (section == null || !isKnownSection(section) || backup.sections.containsKey(section)) { section = null; continue; }
            if (!line.startsWith("{") || !line.endsWith("}")) { section = null; continue; }
            FlagSnapshotCodec.Snapshot snap = FlagSnapshotCodec.decode(line);
            if (snap != null) {
                Map<String, Object> clean = filter(section, snap.flags);
                if (!clean.isEmpty()) backup.sections.put(section, clean);
            }
            section = null;
        }
        return backup.sections.isEmpty() ? null : backup;
    }
}
