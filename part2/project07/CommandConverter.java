public class CommandConverter {
  int jumpCount = 0;
  String fileName;

  public CommandConverter(String fileName) {
    this.fileName = fileName;
  }

  public String[] convertCommand(Command c) {

    String[] result = null;
    switch (c.getCommandType()) {
      case Command.CommandType.ADD:
        result = convertAddCommand(c);
        break;
      case Command.CommandType.SUB:
        result = convertSubCommand(c);
        break;
      case Command.CommandType.NEG:
        result = convertNegCommand(c);
        break;
      case Command.CommandType.EQ:
        result = convertEqCommand(c);
        break;
      case Command.CommandType.GT:
        result = convertGtCommand(c);
        break;
      case Command.CommandType.LT:
        result = convertLtCommand(c);
        break;
      case Command.CommandType.AND:
        result = convertAndCommand(c);
        break;
      case Command.CommandType.OR:
        result = convertOrCommand(c);
        break;
      case Command.CommandType.NOT:
        result = convertNotCommand(c);
        break;
      case Command.CommandType.PUSH:
      result = convertPushCommand(c);
        break;
      case Command.CommandType.POP:
      result = convertPopCommand(c);
        break;
    }

    // Make all jumps unique per command
    for (int i = 0; i < result.length; i++) {
      result[i] = result[i].replace("JUMP1", "JUMP1_" + jumpCount);
      result[i] = result[i].replace("JUMP2", "JUMP2_" + jumpCount);
    }
    jumpCount++;

    return result;
  }

  private String[] convertAddCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "M=D+M"
    };
  }

  private String[] convertSubCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "M=M-D"
    };
  }

  private String[] convertNegCommand(Command c) {
    return new String[] {
        "@SP",
        "A=M-1",
        "M=-M"
    };
  }

  private String[] convertEqCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "D=D-M",
        "@JUMP1",
        "D;JEQ",
        "D=0",
        "@JUMP2",
        "0;JMP",
        "(JUMP1)",
        "D=-1",
        "(JUMP2)",
        "@SP",
        "A=M",
        "A=A-1",
        "M=D"
    };
  }

  private String[] convertGtCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "D=M-D",
        "@JUMP1",
        "D;JGT",
        "D=0",
        "@JUMP2",
        "0;JMP",
        "(JUMP1)",
        "D=-1",
        "(JUMP2)",
        "@SP",
        "A=M",
        "A=A-1",
        "M=D"
    };
  }

  private String[] convertLtCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "D=D-M",
        "@JUMP1",
        "D;JGT",
        "D=0",
        "@JUMP2",
        "0;JMP",
        "(JUMP1)",
        "D=-1",
        "(JUMP2)",
        "@SP",
        "A=M",
        "A=A-1",
        "M=D"
    };
  }

  private String[] convertAndCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "M=D&M"
    };
  }

  private String[] convertOrCommand(Command c) {
    return new String[] {
        "@SP",
        "M=M-1",
        "A=M",
        "D=M",
        "A=A-1",
        "M=D|M"
    };
  }

  private String[] convertNotCommand(Command c) {
    return new String[] {
        "@SP",
        "A=M-1",
        "M=!M"
    };
  }

  private String[] convertPushCommand(Command c) {

    // Const - just hard-code the number
    // local, argument, this, that - use address var to get stack base
    // static - convert to variable based on file name
    // temp - use RAMx where x=index
    // pointer - edits values of THIS and THAT variables

    if (c.getArg1().equals("constant")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@" + value,
          "D=A",
          "@SP",
          "A=M",
          "M=D",
          "@SP",
          "M=M+1"
      };
    }

    if (c.getArg1().equals("temp")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@R" + (value+5),
          "D=M",
          "@SP",
          "A=M",
          "M=D",
          "@SP",
          "M=M+1"
      };
    }

    if (c.getArg1().equals("pointer")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@R" + (value+3),
          "D=M",
          "@SP",
          "A=M",
          "M=D",
          "@SP",
          "M=M+1"
      };
    }

    if (c.getArg1().equals("static")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@" + fileName + "." + value,
          "D=M",
          "@SP",
          "A=M",
          "M=D",
          "@SP",
          "M=M+1"
      };
    }

    if (c.getArg1().equals("local") || c.getArg1().equals("argument") || c.getArg1().equals("this") || c.getArg1().equals("that")) {
      int value = Integer.parseInt(c.getArg2());
      String argName = "LCL";
      if (c.getArg1().equals("argument")) argName = "ARG";
      if (c.getArg1().equals("this")) argName = "THIS";
      if (c.getArg1().equals("that")) argName = "THAT";
      return new String[] {
          "@" + value,
          "D=A",
          "@" + argName,
          "A=D+M",
          "D=M",
          "@SP",
          "A=M",
          "M=D",
          "@SP",
          "M=M+1"
      };
    }

    return null;
  }

  private String[] convertPopCommand(Command c) {

    // local, argument, this, that - use address var to get stack base
    // static - convert to variable based on file name
    // temp - use RAMx where x=index
    // pointer - edits values of THIS and THAT variables

    if (c.getArg1().equals("temp")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@SP",
          "M=M-1",
          "A=M",
          "D=M",
          "@R" + (value+5),
          "M=D"
      };
    }

    if (c.getArg1().equals("pointer")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@SP",
          "M=M-1",
          "A=M",
          "D=M",
          "@R" + (value+3),
          "M=D"
      };
    }

    if (c.getArg1().equals("static")) {
      int value = Integer.parseInt(c.getArg2());
      return new String[] {
          "@SP",
          "M=M-1",
          "A=M",
          "D=M",
          "@" + fileName + "." + value,
          "M=D"
      };
    }

    if (c.getArg1().equals("local") || c.getArg1().equals("argument") || c.getArg1().equals("this") || c.getArg1().equals("that")) {
      int value = Integer.parseInt(c.getArg2());
      String argName = "LCL";
      if (c.getArg1().equals("argument")) argName = "ARG";
      if (c.getArg1().equals("this")) argName = "THIS";
      if (c.getArg1().equals("that")) argName = "THAT";
      return new String[] {
          "@" + value,
          "D=A",
          "@" + argName,
          "M=D+M",
          "@SP",
          "M=M-1",
          "A=M",
          "D=M",
          "@" + argName,
          "A=M",
          "M=D",
          "@" + value,
          "D=A",
          "@" + argName,
          "M=M-D"
      };
    }

    return null;
  }

  
}
