package com.ohspotted;

/** The request failed before a complete HTTP response was received (network error, timeout). */
public final class OhSpottedTransportException extends OhSpottedException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public OhSpottedTransportException(String message, Throwable cause) {
    super(message, cause);
  }
}
