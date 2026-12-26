package app.morphe.extension.shared.patches.toolkit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pure-Java matching and ordering for the Toolkit album list. */
public final class AlbumSearch {

    /** Lists shorter than this show no search box. */
    public static final int MIN_ALBUMS_FOR_SEARCH = 7;

    private AlbumSearch() {}

    /** True when every whitespace-separated word of {@code query} occurs in {@code title}, ignoring case. */
    public static boolean matches(String title, String query) {
        if (query == null) return true;
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return true;
        String t = title != null ? title.toLowerCase(Locale.ROOT) : "";
        for (String word : q.split("\\s+")) {
            if (!t.contains(word)) return false;
        }
        return true;
    }

    /**
     * Indices into {@code titles} in display order: albums that match the query, ticked ones
     * first, each group in its original order. Ticked albums that do not match are left out
     * like any other, so a search only ever shows matches.
     */
    public static List<Integer> order(List<String> titles, List<Boolean> ticked, String query) {
        List<Integer> first = new ArrayList<>(), rest = new ArrayList<>();
        if (titles == null) return first;
        for (int i = 0; i < titles.size(); i++) {
            if (!matches(titles.get(i), query)) continue;
            boolean on = ticked != null && i < ticked.size() && Boolean.TRUE.equals(ticked.get(i));
            (on ? first : rest).add(i);
        }
        first.addAll(rest);
        return first;
    }
}
