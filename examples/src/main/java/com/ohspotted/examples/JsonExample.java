package com.ohspotted.examples;

import com.ohspotted.ApiResponse;
import com.ohspotted.OhSpottedClient;
import com.ohspotted.params.AddTargetParams;

/** Run with OHSPOTTED_API_KEY set. */
public final class JsonExample {
  private JsonExample() {}

  public static void main(String[] args) throws Exception {
    OhSpottedClient client = OhSpottedClient.fromEnv();
    ApiResponse response = client.addTarget(AddTargetParams.builder().url("https://www.linkedin.com/company/linkedin").build());
    System.out.println(response.json().toPrettyString());
  }
}
