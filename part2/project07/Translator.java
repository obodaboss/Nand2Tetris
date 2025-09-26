import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOError;
import java.io.IOException;

public class Translator {
  VMReader reader;
  ASMWriter writer;
  String fileName; // (excluding file extension)

  public Translator(String vmCodePath) throws FileNotFoundException, IOException {
    this.reader = new VMReader(vmCodePath);
    this.writer = new ASMWriter(vmCodePath.replace(".vm", ".asm"));
    File f = new File(vmCodePath);
    this.fileName = f.getName();
  }

  public void printCommands() {
    Command c = reader.getCommand();
    while (c != null) {
      System.out.println(c.toString());
      c = reader.getCommand(); // Next command
    }
  }

  public void translate() throws IOException{

    CommandConverter converter = new CommandConverter(fileName);

    Command c = reader.getCommand();
    while (c != null) {
      writer.writeCommand("// " + c.toString());
      String[] assembly = converter.convertCommand(c);
      writer.writeCommand(assembly);

      c = reader.getCommand(); // Next command
    }
    writer.close();
  }

  public static void main(String[] args) {

    if (args.length != 1) {
      System.err.println("Expected exactly 1 argument, got " + args.length);
      return;
    }
    String path = args[0];
    Translator t;
    try {
      t = new Translator(path);
      t.translate();
    } catch (Exception e) {
      System.err.println(e.getMessage());
      e.printStackTrace();
      return;
    }
    
  }

}