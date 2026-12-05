package com.ohspotted;

/** The client configuration is missing or unusable. */
public final class OhSpottedConfigurationException extends OhSpottedException {
  private static final long serialVersionUID = 1L;

  /** Creates the exception. */
  public OhSpottedConfigurationException(String message) {
    super(message, null);
  }

  /** Creates the exception with a cause. */
  public OhSpottedConfigurationException(String message, Throwable cause) {
    super(message, cause);
  }
}
