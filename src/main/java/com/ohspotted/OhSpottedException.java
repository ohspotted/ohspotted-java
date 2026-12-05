package com.ohspotted;

/** Base class for every SDK-defined exception. */
public class OhSpottedException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public OhSpottedException(String message, Throwable cause) {
    super(message, cause);
  }
}
