/*
 * A command object represents a single line of vm code.
 */
public class Command {

  // The command itself
  public static enum CommandType {
    ADD,
    SUB,
    NEG,
    EQ,
    GT,
    LT,
    AND,
    OR,
    NOT,
    POP,
    PUSH
  };

  private CommandType commandType;
  private String arg1 = "";
  private String arg2 = "";

  public CommandType getCommandType() {
    return commandType;
  }

  public String getArg1() {
    return arg1;
  }

  public String getArg2() {
    return arg2;
  }

  public Command(String command) {
    command = command.trim();
    String[] words = command.split(" +");

    switch (words[0]) {
      case "add":
        commandType = CommandType.ADD;
        break;
      case "sub":
        commandType = CommandType.SUB;
        break;
      case "neg":
        commandType = CommandType.NEG;
        break;
      case "eq":
        commandType = CommandType.EQ;
        break;
      case "gt":
        commandType = CommandType.GT;
        break;
      case "lt":
        commandType = CommandType.LT;
        break;
      case "and":
        commandType = CommandType.AND;
        break;
      case "or":
        commandType = CommandType.OR;
        break;
      case "not":
        commandType = CommandType.NOT;
        break;
      case "pop":
        commandType = CommandType.POP;
        arg1 = words[1];
        arg2 = words[2];
        break;
      case "push":
        commandType = CommandType.PUSH;
        arg1 = words[1];
        arg2 = words[2];
        break;
    }
  }

  @Override
  public String toString() {
    String result = commandType.toString().toLowerCase();
    if (!arg1.isEmpty()) result += " " + arg1;
    if (!arg2.isEmpty()) result += " " + arg2;
    return result;
  }
}
