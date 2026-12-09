// default package

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.io.IOException;
/**
 * Backend tests using the provided Tree_Placeholder.
 * The placeholder iterator exposes three fixed songs:
 *  - "A L I E N S" (dance=43, bpm=148, year=2017)
 *  - "BO$$" (dance=81, bpm=103, year=2015)
 *  - "Cake By The Ocean" (dance=77, bpm=119, year=2016)

 * Plus the last song inserted via readData (if any).
 */
public class BackendTests {
     /**
     * backendTest1:
     * - Call readData("songs.csv") (covers readData).
     * - Then set a danceability range [70, 80] (covers getAndSetRange).
     * - Expect "Cake By The Ocean" (dance 77) to appear;
     *   "BO$$"(81) excluded; "A L I E N S"(43) excluded.
     */
    @Test
    public void backendTest1()throws IOException {
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface be = new Backend(tree);

        be.readData("songs.csv");
        List<String> inRange = be.getAndSetRange(70, 80);

        assertTrue(inRange.contains("Cake By The Ocean"), "dance 77 should be included");
        assertFalse(inRange.contains("BO$$"), "dance 81 should be excluded");
        assertFalse(inRange.contains("A L I E N S"), "dance 43 should be excluded");
    }
     /**
     * backendTest2:
     * - Apply speed filter threshold = 80 BPM (covers applyAndSetFilter).
     *   With placeholder BPMs 148/103/119, threshold=80 filters out all -> empty.
     * - Then threshold=120 allows BO$$(103) and Cake(119), but filters out ALIENS(148).
     */
    @Test
    public void backendTest2() {
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface be = new Backend(tree);

        List<String> filtered = be.applyAndSetFilter(80);
	// Since the placeholder songs have BPMs 148/103/119, threshold=80 should filter out all of them
        assertTrue(filtered.isEmpty(), "With threshold=80, all songs (148/103/119) should be filtered out");

        // Extra check: with a higher threshold, some songs should pass
        filtered = be.applyAndSetFilter(120);
        // Threshold=120 allows songs with BPM<120: BO$$ (103) and Cake (119) pass, ALIENS (148) fails
        assertTrue(filtered.contains("BO$$"), "BPM 103 < 120 should pass");
        assertTrue(filtered.contains("Cake By The Ocean"), "BPM 119 < 120 should pass");
        assertFalse(filtered.contains("A L I E N S"), "BPM 148 >= 120 should be filtered out");
    }

    /**
     * backendTest3:
     * - ensure fiveMost() returns up to five titles ordered by recency (we only check top presence)
     * - with no range and no filter, the most recent among the placeholder set is "A L I E N S" (2017)
     * - covers fiveMost()
     */
    @Test
    public void backendTest3() {
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface be = new Backend(tree);

        // Make sure there is no restrictive range or speed filter:
        be.getAndSetRange(null, null);      // unbounded
        be.applyAndSetFilter(null);         // no speed filter

        List<String> top = be.fiveMost();
        assertFalse(top.isEmpty(), "should return at least one title");
        assertTrue(top.contains("A L I E N S"), "most recent (2017) should be among results");
        // And size should be <= 5
        assertTrue(top.size() <= 5, "should return at most five");
    }
}

