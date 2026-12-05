package com.ohspotted;

import com.fasterxml.jackson.databind.JsonNode;

/** OhSpotted returned a non-success HTTP status. */
public final class OhSpottedApiException extends OhSpottedException {
  private static final long serialVersionUID = 1L;
  private final transient RawResponse rawResponse;
  private final transient JsonNode responseBody;
  private final String errorMessage;
  private final String errorCode;

  /** Creates the exception. */
  public OhSpottedApiException(RawResponse rawResponse, JsonNode responseBody, String errorMessage) {
    this(rawResponse, responseBody, errorMessage, null);
  }

  /** Creates the exception with the API's error code. */
  public OhSpottedApiException(RawResponse rawResponse, JsonNode responseBody, String errorMessage, String errorCode) {
    super(errorMessage != null ? errorMessage : "OhSpotted API request failed with status " + rawResponse.status() + ".", null);
    this.rawResponse = rawResponse;
    this.responseBody = responseBody;
    this.errorMessage = errorMessage;
    this.errorCode = errorCode;
  }

  /** HTTP status code. */
  public int status() {
    return rawResponse.status();
  }

  /** The "error" (or "message") field of the JSON body, or null. */
  public String errorMessage() {
    return errorMessage;
  }

  /**
   * The API's error code ({@code error.code} of the JSON body, such as "no_credits", "not_found" or
   * "rate_limited"), or null when the body has none.
   */
  public String errorCode() {
    return errorCode;
  }

  /** The parsed JSON body, or null when the body is not JSON. */
  public JsonNode responseBody() {
    return responseBody;
  }

  /** The buffered response. */
  public RawResponse rawResponse() {
    return rawResponse;
  }
}
