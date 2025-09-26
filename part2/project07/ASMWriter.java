import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class ASMWriter {
  private File asmFile;
  private FileWriter writer;

  public ASMWriter(String asmFilePath) throws IOException {
    this.asmFile = new File(asmFilePath);
    writer = new FileWriter(asmFile);
  }

  public void close() throws IOException {
    if (writer != null) {
      writer.close();
    }
  }

  // Write 
  public void writeCommand(String[] lines) throws IOException{
    if (lines == null) {
      return;
    }
    for (String line : lines) {
      writer.write(line +"\n");
    }
  }

  // Write 
  public void writeCommand(String line) throws IOException{
    writer.write(line +"\n");
  }
}
