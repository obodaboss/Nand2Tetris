import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

/*
 * This Class takes in a VM file, converts the commands to object
 * form, and makes commands accessible to another class
 */
public class VMReader {
  private File vmFile;
  private Scanner reader;

  public VMReader(String vmFilePath) throws FileNotFoundException{
    this.vmFile = new File(vmFilePath);
    this.reader = new Scanner(this.vmFile);
  }

  /*
   * Retuns the next line of vm code from the file
   * Skips over comments and whitespace lines
   * Return value of empty string means end of file has been reached
   */
  private String getLine() {
    if (reader == null || !reader.hasNextLine()) {
      return "";
    }

    // Loop until we find an appropriate line
    // (skip comments and whitespace lines)
    String line = "";
    while (line == "" && reader.hasNextLine()) {
      line = reader.nextLine().trim();

      if (line.isEmpty() || (line.charAt(0) == '/' && line.charAt(1) == '/')) {
        line = "";
        continue;
      }
    }

    return line;
  }

  // Returns the next command line in the file, parsed into an object
  public Command getCommand() {
    String line = getLine();
    if (line.isEmpty()) {
      reader.close();
      return null;
    }
    return new Command(line);
  }

}
