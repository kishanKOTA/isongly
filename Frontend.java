import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Frontend class which provides a text interface for the App
 * It reads user commands, sends them to the backend, and shows results.
 */
public class Frontend implements FrontendInterface{

/**
 * Scanner to read user input
 */
private final Scanner in ;

/**
 * BackendInterface reference to compute the results
 * of a command requested by the user
 */
private final BackendInterface backend;

/**
 * List of songs returned by most recent backend call
 */
private List<String> currentList = new ArrayList<>();

/**
 * Creates a Frontend object.
 * @param in scanner to read commands
 * @param backend backend to handle song data
 */
public Frontend(Scanner in , BackendInterface backend){
  this.in = in;
  this.backend = backend;
  List<String> init = backend.fiveMost();
  this.currentList = (init != null) ? init : new ArrayList<>();
}

/**
 * Shows the list of commands outside the loop and
 * Runs the main command loop for the program inside loop until the user type "quit"
 */
@Override
public void runCommandLoop(){
  // prints the available commands once at the beginning
  showCommandInstructions();
  // repeat until user quits or input ends
  while(true){
      // asking the user for a command
      System.out.print(">");
      // if there is no more input then exit loop
      if(!this.in.hasNextLine()){
          break;
      }
      // reads the user's command and remove extra spaces
      String command = this.in.nextLine().trim();
      // if the command is "quit", exit the loop
      if(command.equalsIgnoreCase("quit")){
          break;
      }
      try{
          // send the command to be parsed and executed
          processSingleCommand(command);
      }
      catch(Exception e){
          // catch any unexpected Exceptions from the backend and print with Exception message
          System.out.println("Error: "+e.getMessage());
      }
 }
}

/**
 * Prints the list of valid commands and their syntax
 * Called at the start or when the user types "help"
 */
@Override
public void showCommandInstructions() {
  // prints a list of all valid commands for the user
  System.out.println("Commands:");
  System.out.println("  load FILEPATH");
  System.out.println("  danceability MAX");
  System.out.println("  danceability MIN to MAX");
  System.out.println("  speed MAX");
  System.out.println("  show MAX_COUNT");
  System.out.println("  show most recent");
  System.out.println("  help");
  System.out.println("  quit");
}

@Override
public void processSingleCommand(String command){
   // check for empty or null command
      if (command == null || command.trim().isEmpty()) {
            System.out.println("Error: Empty command");
            return;
      }

      // Splitting the command into words(tokens) by whitespace
      String[] parts = command.trim().split("\\s+");
      // getting the first word of command in lowercase for comparison
      String cmd = parts[0].toLowerCase();

      // ---- Command Switch Section ----
      switch (cmd) {
          case "help":
              // If command is "help" Display list of valid commands
              showCommandInstructions();
              return;

          case "quit":
              // If command is "quit" return directly
              return;

          case "load":
              // If command starts with load then call helper method to handle load command
              handleLoad(parts);
              return;

          case "danceability":
              // If command starts with danceability then call helper method to handle danceability command
              handleDanceability(parts);
              return;

          case "speed":
              // If command starts with speed then call helper method to handle speed command
              handleSpeed(parts);
              return;

          case "show":
              // If command starts with show then call helper method to handle show command
              handleShow(parts);
              return;

          default:
              // If command is not recognized, print an error message for unknown commands
              System.out.println("Error: Unrecognized command. Type 'help' for options.");
              return;
        }
}


 /**
   * Handles the 'load' command.
   * Loads data from a CSV file path into the backend.
   * @param parts tokenized command arguments
   */
    private void handleLoad(String[] parts) {
        // checking whether our command is in syntax "load FILEPATH"
        if (parts.length != 2) {
            // if there is no FilePath argument then simply print an error message and return directly
            System.out.println("Error: Missing file path. Usage: load FILEPATH");
            return;
        }
        try {
            // loading the CSV data from the given file path into the backend
            backend.readData(parts[1]);
            System.out.println("Loaded: " + parts[1]);
        } catch (IOException e) {
            // if FilePath argument is invalid then print the error message
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

 /**
   * Handles the 'danceability' command.
   * Supports both 'danceability MAX' and 'danceability MIN to MAX' formats.
   * @param parts tokenized command arguments
   */
    private void handleDanceability(String[] parts) {
        // declaring minimum and maximum values
        Integer min = null, max = null;

        try {
            if (parts.length == 2) {
                // checking whether our command is in syntax "danceability MAX"
                max = Integer.parseInt(parts[1]);
            } else if (parts.length == 4 && parts[2].equalsIgnoreCase("to")) {
                // checking whether our command is in syntax "danceability MIN to MAX"
                min = Integer.parseInt(parts[1]);
                max = Integer.parseInt(parts[3]);
            } else {
                // if command format is incorrect print an error message and return directly
                System.out.println("Error: Usage 'danceability MAX' or 'danceability MIN to MAX'");
                return;
            }
        } catch (NumberFormatException e) {
            // Error message to enter valid Integer argument for "MIN/MAX"
            System.out.println("Error: MIN/MAX must be integers");
            return;
        }

        // directly passing null bounds to backend as per specification
        List<String> res = backend.getAndSetRange(min, max);
        currentList = (res != null) ? res : new ArrayList<>();
    }

 /**
   * Handles the 'speed' command.
   * Filters songs based on the given maximum speed value.
   * @param parts tokenized command arguments
   */
    private void handleSpeed(String[] parts) {
        // checking whether our command is in syntax "speed MAX"
        if (parts.length != 2) {
            // if there is missing "MAX" argument after "speed" then simply print an error message and return directly
            System.out.println("Error: expected 'speed MAX'");
            return;
        }
        try {
            // Trying to convert the MAX argument(parts[1]) to an integer speed threshold
            int threshold = Integer.parseInt(parts[1]);
            // modifying the song list or currentList based on the new speed filter
            List<String> res = backend.applyAndSetFilter(threshold);
            currentList = (res != null) ? res : new ArrayList<>();
        } catch (NumberFormatException e) {
            // Error message to enter valid Integer argument for "MAX"
            System.out.println("Error: MAX must be an integer");
        }
    }


 /**
   * Handles the 'show' command.
   * Supports both 'show MAX_COUNT' and 'show most recent' formats.
   * @param parts tokenized command arguments
   */
    private void handleShow(String[] parts) {
        // checking whether our command is in syntax "show most recent"
        if (parts.length == 3 && parts[1].equalsIgnoreCase("most") && parts[2].equalsIgnoreCase("recent")) {
            // showing the recent songs in our program
            List<String> mostRecent = backend.fiveMost();
            // checking whether our list is null or empty otherwise we will print that there are no songs to display
            if (mostRecent == null || mostRecent.isEmpty()) {
                // printing the message
                System.out.println("(no songs to display)");
                return;
            }
            // traversing through the list and displaying the recent songs with numbered format
            printNumbered(mostRecent, mostRecent.size());
            return;
        }

        // checking whether our command is in syntax "show MAX_COUNT"
        if (parts.length == 2) {
            try {
                // Trying to convert "MAX_COUNT" argument to Integer
                int count = Integer.parseInt(parts[1]);
                // if MAX_COUNT is zero or negative then printing a message and return directly
                if (count <= 0) {
                    System.out.println("(no songs to display)");
                    return;
                }
                // getting the most recent list of songs to show
                List<String> list = (currentList != null && !currentList.isEmpty())
                        ? currentList : backend.fiveMost();
                // if list is null or empty then simply print message and return
                if (list == null || list.isEmpty()) {
                    System.out.println("(no songs to display)");
                    return;
                }
                // traversing through the list and print each song in numbered pattern
                printNumbered(list, count);
            } catch (NumberFormatException e) {
                // if argument is not integer then print error message
                System.out.println("Error: MAX_COUNT must be an integer");
            }
            return;
        }

        // if command is not in proper form then print error message
        System.out.println("Error: Expected 'show MAX_COUNT' or 'show most recent'");
    }

/**
  * Utility method to print a list of songs in numbered order.
  * @param songs list of songs to display
  * @param limit number of songs to print
  */
    private void printNumbered(List<String> songs, int limit) {
        // traversing through the list and print each song in numbered pattern
        for (int i = 0; i < Math.min(limit, songs.size()); i++) {
            // printing the song number and its title
            System.out.println((i + 1) + ". " + songs.get(i));
        }
    }

    /** Main method for manual testing */
    public static void main(String[] args) {
    }

}
