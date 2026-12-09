// default package

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.Objects;

/**
 * Backend implementation for CS400 Project 1: iSongly
 * - Stores songs in the provided IterableSortedCollection<Song> tree
 * - Ranges are based on danceability
 * - Filter is based on BPM (speed) < threshold
 */
public class Backend implements BackendInterface {

    /** The ONLY data store we use (provided via constructor). */
    private final IterableSortedCollection<Song> tree;

    /** persistent range (danceability) from last getAndSetRange() */
    private Integer rangeLow = null;
    private Integer rangeHigh = null;

    /** persistent speed filter (BPM) from last applyAndSetFilter() */
    private Integer speedThreshold = null;

    // ===================== Caches for iterator bounds (KKOTA #1) =====================
    /**
     * Cache the last-applied range and corresponding Comparable proxies so that
     * we don't recreate new Comparable objects on every call when bounds
     * haven't changed. (Micro-efficiency; avoids needless allocations.)
     */
    private Integer lastAppliedLow = null;
    private Integer lastAppliedHigh = null;
    private Comparable<Song> cachedMin = null;
    private Comparable<Song> cachedMax = null;

    // ---------- Reusable comparator (SOUMPHONPHAK #1) ----------
    /**
     * Shared comparator for ordering songs by danceability, then by title.
     * Previously created per line; now defined once for efficiency.
     */
    private static final Comparator<Song> BY_DANCE_THEN_TITLE = (a, b) -> {
        int cmp = Integer.compare(a.getDanceability(), b.getDanceability());
        if (cmp != 0) return cmp;
        return a.getTitle().compareTo(b.getTitle());
    };

    /**
     * REQUIRED constructor signature:
     * Your constructor must have the signature below (per interface comment).
     */
    public Backend(IterableSortedCollection<Song> tree) {
        this.tree = tree;
    }

    // ===================== BackendInterface methods =====================

    /**
     * (SOUMPHONPHAK #2)
     * Reads song data from the given CSV file and inserts each song
     * into the internal tree. The CSV may include additional or reordered
     * columns; only the required ones are used.
     *
     * @param filename the path to the CSV file containing song data
     * @throws IOException if the file cannot be read or required columns are missing
     */
    @Override
    public void readData(String filename) throws IOException {
        // Parse CSV with flexible column order + possible extra columns.
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String headerLine = br.readLine();
            if (headerLine == null) return;

            List<String> headers = parseCsvLine(headerLine);
            Map<String, Integer> idx = mapHeaderIndices(headers);

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> cols = parseCsvLine(line);

                String title = getStr(cols, idx, "title");
                String artist = getStr(cols, idx, "artist");
                String genre = firstNonNull(
                        getStr(cols, idx, "genres"),
                        getStr(cols, idx, "genre"),
                        ""
                );
                int year = parseIntSafe(getStr(cols, idx, "year"), 0);
                int bpm = parseIntSafe(getStr(cols, idx, "bpm"), 0);

                // ===== PAMECHA #1: support abbreviated headers (nrgy/dnce/dB/live) =====
                String strEnergy = firstNonNull(getStr(cols, idx, "energy"), getStr(cols, idx, "nrgy"));
                String strDance  = firstNonNull(getStr(cols, idx, "danceability"), getStr(cols, idx, "dnce"));
                String strLoud   = firstNonNull(getStr(cols, idx, "loudness"), getStr(cols, idx, "db"));
                String strLive   = firstNonNull(getStr(cols, idx, "liveness"), getStr(cols, idx, "live"));

                if (strEnergy == null || strDance == null || strLoud == null || strLive == null) {
                    throw new IOException("Missing required columns: energy/danceability/loudness/liveness or their abbreviations (nrgy/dnce/dB/live)");
                }

                int energy = parseIntSafe(strEnergy, 0);
                int dance  = parseIntSafe(strDance,  0);
                int loud   = parseIntSafe(strLoud,   0);
                int live   = parseIntSafe(strLive,   0);

                // use static comparator instead of recreating each time
                Song s = new Song(title, artist, genre, year, bpm, energy, dance, loud, live, BY_DANCE_THEN_TITLE);
                tree.insert(s);
            }
        }
    }

    /**
     * (SOUMPHONPHAK #2)
     * Sets the danceability range for songs that should be iterated over
     * and returns the titles of songs within this range and below the
     * current BPM filter (if any).
     *
     * @param low  the lower bound of danceability (inclusive)
     * @param high the upper bound of danceability (inclusive)
     * @return list of song titles that match the current range and filter
     */
    @Override
    public List<String> getAndSetRange(Integer low, Integer high) {
        this.rangeLow = low;
        this.rangeHigh = high;
        applyIteratorBounds();
        return collectTitlesRespectingFilter();
    }

    /**
     * (SOUMPHONPHAK #2)
     * Applies a BPM threshold filter and returns the titles of all songs
     * within the previously set range that have a BPM below this threshold.
     *
     * @param threshold the BPM threshold; null to clear the filter
     * @return list of song titles that match the active filters
     */
    @Override
    public List<String> applyAndSetFilter(Integer threshold) {
        this.speedThreshold = threshold;
        applyIteratorBounds();
        return collectTitlesRespectingFilter();
    }

    @Override
    public List<String> fiveMost() {
        applyIteratorBounds();

        // Use a min-heap of fixed size 5 to keep top 5 newest songs (PAMECHA #2)
        PriorityQueue<Song> topFive = new PriorityQueue<>(5, (a, b) -> {
            int cmp = Integer.compare(a.getYear(), b.getYear());
            if (cmp != 0) return cmp; // older year = lower priority
            return a.getTitle().compareTo(b.getTitle());
        });

        for (Song s : tree) {
            if (!passesSpeedFilter(s)) continue;

            // Add to heap, and remove smallest if over 5 elements
            topFive.offer(s);
            if (topFive.size() > 5) topFive.poll();
        }

        // Convert heap to list sorted by year descending, title ascending
        List<Song> result = new ArrayList<>(topFive);
        result.sort((a, b) -> {
            int cmp = Integer.compare(b.getYear(), a.getYear());
            if (cmp != 0) return cmp;
            return a.getTitle().compareTo(b.getTitle());
        });

        List<String> titles = new ArrayList<>();
        for (Song s : result) {
            titles.add(s.getTitle());
        }
        return titles;
    }

    // ===================== Helper Methods =====================
    // Grouped by purpose for better readability (SOUMPHONPHAK #3)
    // ----------------------------------------------------------

    // ---------- (A) Filter and Iterator Helpers ----------
    /**
     * Apply iterator min/max on danceability using Comparable proxies.
     *
     * KKOTA #1 caching + PAMECHA #3 clarification:
     * The Comparable objects compare the numeric bound vs song’s danceability:
     * compareTo(song) returns negative/zero/positive depending on
     * whether (bound <, =, >) song.getDanceability().
     */
    private void applyIteratorBounds() {
        boolean lowChanged = !Objects.equals(lastAppliedLow, rangeLow);
        boolean highChanged = !Objects.equals(lastAppliedHigh, rangeHigh);

        if (lowChanged) {
            cachedMin = (rangeLow == null) ? null : new Comparable<Song>() {
                @Override public int compareTo(Song s) {
                    return Integer.compare(rangeLow, s.getDanceability());
                }
            };
            lastAppliedLow = rangeLow;
        }

        if (highChanged) {
            cachedMax = (rangeHigh == null) ? null : new Comparable<Song>() {
                @Override public int compareTo(Song s) {
                    return Integer.compare(rangeHigh, s.getDanceability());
                }
            };
            lastAppliedHigh = rangeHigh;
        }

        tree.setIteratorMin(cachedMin);
        tree.setIteratorMax(cachedMax);
    }

    private List<String> collectTitlesRespectingFilter() {
        List<String> out = new ArrayList<>();
        for (Song s : tree) {
            if (passesSpeedFilter(s)) out.add(s.getTitle());
        }
        return out;
    }

    private boolean passesSpeedFilter(Song s) {
        return (speedThreshold == null) || (s.getBPM() < speedThreshold);
    }

    // ---------- (B) CSV Header and Parsing Helpers ----------
    private Map<String, Integer> mapHeaderIndices(List<String> headers) {
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            String key = headers.get(i);
            if (key == null) continue;
            m.put(key.trim().toLowerCase(Locale.ROOT), i);
        }
        return m;
    }

    private String getStr(List<String> cols, Map<String, Integer> idx, String key) {
        Integer i = idx.get(key.toLowerCase(Locale.ROOT));
        if (i == null || i < 0 || i >= cols.size()) {
            System.err.println("[WARN] getStr: missing column '" + key + "'");
            return null;
        }
        String v = cols.get(i);
        if (v == null) {
            System.err.println("[WARN] getStr: null value for '" + key + "'");
            return null;
        }
        String t = v.trim();
        if (t.isEmpty()) {
            System.err.println("[WARN] getStr: blank value for '" + key + "'");
            return null;
        }
        return t;
    }

    private String firstNonNull(String... ss) {
        for (String s : ss) if (s != null) return s;
        return null;
    }

    // ---------- (C) Data Conversion and Parsing Utilities ----------
    // KKOTA #2: print warnings on bad integers
    private int parseIntSafe(String s, int def) {
        if (s == null || s.isBlank()) {
            System.err.println("[WARN] parseIntSafe: null/blank input; using default " + def);
            return def;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            System.err.println("[WARN] parseIntSafe: invalid integer '" + s + "'; using default " + def);
            return def;
        }
    }

    // ---------- (D) CSV Line Tokenization ----------
    /**
     * Minimal CSV parser:
     * - Handles quoted fields with commas inside quotes
     * - Doubled quotes "" inside a quoted field become one literal quote (")
     *
     * Notes (KKOTA #3):
     *   - When we are IN quotes, commas are treated as literal characters (not separators).
     *   - A pair of consecutive quotes ("") inside a quoted field means one literal '"'.
     *   - A quote that is not followed by another quote closes the quoted field.
     */
    private List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        if (line == null) return out;

        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"'); i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    out.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        out.add(sb.toString());
        return out;
    }
}
