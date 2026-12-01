package util;

import java.io.IOException;

public abstract class AOCException extends RuntimeException {
  protected AOCException(String message) {
    super(message);
  }

  protected AOCException(String message, Throwable cause) {
    super(message, cause);
  }

  public static class FileIsNotAListOfIntegers extends AOCException {
    public FileIsNotAListOfIntegers() {
      super("File is not a list of integers");
    }
  }

  public static class FileCouldNotBeRead extends AOCException {
    public FileCouldNotBeRead(IOException cause) {
      super("File could not be read", cause);
    }
  }
}
