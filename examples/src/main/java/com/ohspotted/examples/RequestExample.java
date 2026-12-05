package com.ohspotted.examples;

import com.ohspotted.ApiResponse;
import com.ohspotted.OhSpottedApiException;
import com.ohspotted.OhSpottedClient;
import java.util.Map;

/** Run with OHSPOTTED_API_KEY set. */
public final class RequestExample {
  private RequestExample() {}

  public static void main(String[] args) throws Exception {
    OhSpottedClient client = OhSpottedClient.fromEnv();
    try {
      ApiResponse response = client.request("GET", "/account", Map.of());
      System.out.println(response.text());
    } catch (OhSpottedApiException e) {
      System.err.println("HTTP " + e.status() + ": " + e.getMessage());
    }
  }
}
