import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Scanner;

/**
 * FrontendTests
 *
 * Behavioral tests for the command-line Frontend.
 *
 * These tests rely on a TextUITester utility that captures System.out so we can
 * assert against printed output.
 */
public class FrontendTests {

    /**
     * roleTest1: end-to-end happy path for loading a file and showing the most recent song.
     * Act: Run the Frontend command loop on the provided input.
     *
     * Assert: Verify both specific substrings appear in the captured output.
     */
    @Test
    public void frontendTest1() {
        // Use placeholder tree/backend so results are deterministic for tests
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface backend = new Backend_Placeholder(tree);

        // Scripted input that the Frontend must read from its Scanner, one command per line
        String input = String.join(System.lineSeparator(),
                "load songs.csv",
                "show most recent",                "quit") + System.lineSeparator();

        // Capture System.out during the run
        TextUITester t = new TextUITester(input);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        // Drive the UI loop until "quit"
        fe.runCommandLoop();

        // Retrieve everything printed by the Frontend
        String out = t.checkOutput();
        assertTrue(out.contains("Loaded: songs.csv"),
                "load must print exactly 'Loaded: songs.csv'");
        assertTrue(out.contains("DJ Got Us Fallin' In Love (feat. Pitbull)"),
                "show most recent must include the Usher/Pitbull track");
    }

    /**
     * roleTest2: filter commands shouldn't print numbered results; 'show N' should.
     *
     * 1. Running "danceability 10 to 20" should print only a confirmation
     * but not result lines
     *
     * 2. Running "show 3" should print at least one numbered line.
     * 3 is no required; just a result list is shown with numbering.
     */
    @Test
    public void frontendTest2() {
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface backend = new Backend_Placeholder(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        // Ensure data exists for show N
        TextUITester t0 = new TextUITester("");
        fe.processSingleCommand("load songs.csv");
        t0.checkOutput(); // we don't assert here; just priming data

        // 1) filter should not print results
        TextUITester t1 = new TextUITester("");
        fe.processSingleCommand("danceability 0 to 20");
        String out1 = t1.checkOutput();
        assertFalse(out1.contains("1."), "Filter command should not print results");

        // 2) show 3 should print at least one numbered line
        TextUITester t2 = new TextUITester("");
        fe.processSingleCommand("show 3");
        String out2 = t2.checkOutput();
        assertTrue(out2.contains("1."), "show 3 should print at least one numbered line");
    }


    /**
     * roleTest3: help and speed commands, plus bounded results for show N.
     *
     * Arrange:
     * - "help" must print "Commands:"
     * - "speed 120" should not print any numbered results
     * - "show 2" should print between 1 and 2 numbered lines
     */
    @Test
    public void frontendTest3() {

        // Initialize instances
        IterableSortedCollection<Song> tree = new Tree_Placeholder();
        BackendInterface backend = new Backend_Placeholder(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        // help must include "Commands:" in its output
        TextUITester th = new TextUITester("");
        fe.processSingleCommand("help");
        assertTrue(th.checkOutput().contains("Commands:"));

        // speed should not print numbers
        TextUITester t1 = new TextUITester("");
        fe.processSingleCommand("speed 120");
        assertFalse(t1.checkOutput().contains("1."));

        // show 2 should print 1 or 2 results each on its number line
        TextUITester t2 = new TextUITester("");
        fe.processSingleCommand("show 2");
        String out = t2.checkOutput();

        // Count lines that start with a number and a dot after trimming leading whitespace
        int lines = 0;
        for (String line : out.split("\\R"))
            if (line.trim().matches("^\\d+\\.\\s+.*")) lines++;
        assertTrue(lines >= 1 && lines <= 2);
    }

   /**
     * Integration: handles bad command, then loads CSV and shows numbered results.
     * This does not assume any specific song titles.
     *
     * Steps:
     * 1) Issue an unknown command -> expect an error message (and loop continues).
     * 2) Load the real songs.csv -> expect exact "Loaded: songs.csv".
     * 3) Show 2 -> expect 1–2 numbered result lines like "1. ...".
     */
    @Test
    public void frontendIntegration1() throws Exception {

        // Script the interaction
        String script = String.join(System.lineSeparator(),
            "wat is this",      // unknown command
            "load songs.csv",   // real load
            "show 2",           // should print numbered results
            "quit") + System.lineSeparator();

        // Capture console I/O
        TextUITester t = new TextUITester(script);

        // Initializing required fields
        IterableSortedCollection<Song> tree = new RBTreeIterable<>();
        BackendInterface backend = new Backend(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        // Run the app loop
        fe.runCommandLoop();

        // Output to assert against
        String out = t.checkOutput();

        // 1. Unknown command error should appear
        assertTrue(out.contains("Error: Unrecognized command"),
            "Expected error for unknown command.");

        // 2. Load confirmation
        assertTrue(out.contains("Loaded: songs.csv"),
            "Expected load confirmation for songs.csv.");

        // 3. Count numbered lines from 'show 2'
        int numbered = 0;
        for (String line : out.split("\\R")) {
            if (line.trim().matches("^\\d+\\.\\s+.*")) {
                numbered++;
            }
        }
        assertTrue(numbered >= 1 && numbered <= 2,
            "Expected 1–2 numbered results from 'show 2', found: " + numbered);



    }

        
    /**
     * Verifies 'help' still works in the integrated app.
     */
    @Test
    public void frontendIntegration2() {

        // Capture console I/O
        TextUITester t = new TextUITester("help\nquit\n");

        // Initialzing the required fields
        IterableSortedCollection<Song> tree = new RBTreeIterable<>();
        BackendInterface backend = new Backend(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);


        fe.runCommandLoop();
        assertTrue(t.checkOutput().contains("Commands:")); // Check if output contains commands

    }

    /**
     * Sets a danceability range, then 'show 3' prints numbered lines.
     * (We don't validate the full filter semantics here—just that the pipeline runs.)
     */
    @Test
    public void frontendIntegration3() throws Exception {

        // Creating a script of commands
        String script = String.join(System.lineSeparator(),
            "load songs.csv",
            "danceability 60 to 80",
            "show 3",
            "quit") + System.lineSeparator();

        TextUITester t = new TextUITester(script); // Capture console I/O

        // Initialzing the required fields
        IterableSortedCollection<Song> tree = new RBTreeIterable<>();
        BackendInterface backend = new Backend(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        fe.runCommandLoop(); // Running the App
        String out = t.checkOutput(); 
        // Check for the expected number
        assertTrue(out.contains("1. "),"Expected numbered show output after filter.");
    }

    /**
     * Applies a speed threshold, then 'show most recent' prints at least one line.
     */
    @Test
    public void frontendIntegration4() throws Exception {

        // Create a script with the required variables
        String script = String.join(System.lineSeparator(),
        "load songs.csv",
        "speed 130",
        "show most recent",
        "quit") + System.lineSeparator();

        // Capture console I/O
        TextUITester t = new TextUITester(script);

        // Initialzing the required fields
        IterableSortedCollection<Song> tree = new RBTreeIterable<>();
        BackendInterface backend = new Backend(tree);
        Frontend fe = new Frontend(new Scanner(System.in), backend);

        fe.runCommandLoop(); // Running command loop
        String out = t.checkOutput();

        // Check that at least one number line is printed somewhere
        boolean hasNumbered = false;
        for (String line : out.split("\\R")) {
            if (line.trim().matches("^\\d+\\.\\s+.*")) {
                hasNumbered = true; break;
                }
        }
        assertTrue(hasNumbered, "Expected numbered lines from 'show most recent'.");
    }
}

