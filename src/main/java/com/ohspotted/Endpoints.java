package com.ohspotted;

import java.util.List;
import java.util.Map;

/**
 * Path, methods, response kind and parameter names of every documented operation.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class Endpoints {
  private Endpoints() {}

  /** One documented operation. */
  public record Endpoint(String path, List<String> methods, boolean json, List<String> required) {}

  /** Every documented operation keyed by its snake_case name. */
  public static final Map<String, Endpoint> ALL = Map.ofEntries(
      Map.entry("add_target", new Endpoint("/targets", List.of("POST"), true, List.of("url"))),
      Map.entry("get_target", new Endpoint("/targets/{id}", List.of("GET"), true, List.of("id"))),
      Map.entry("get_usage", new Endpoint("/usage", List.of("GET"), true, List.of())),
      Map.entry("list_signals", new Endpoint("/signals", List.of("GET"), true, List.of())),
      Map.entry("list_target_signals", new Endpoint("/targets/{id}/signals", List.of("GET"), true, List.of("id"))),
      Map.entry("list_targets", new Endpoint("/targets", List.of("GET"), true, List.of())),
      Map.entry("mark_signals_seen", new Endpoint("/signals/seen", List.of("POST"), true, List.of())),
      Map.entry("remove_target", new Endpoint("/targets/{id}", List.of("DELETE"), true, List.of("id"))),
      Map.entry("update_target", new Endpoint("/targets/{id}", List.of("PATCH"), true, List.of("id")))
  );
}
