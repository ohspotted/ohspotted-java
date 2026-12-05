package com.ohspotted;

import java.util.Map;

/** Parameters of one endpoint, in wire order. Implemented by every class in {@code com.ohspotted.params}. */
public interface OhSpottedParams {
  /** Wire name to value; null values are omitted from requests. */
  Map<String, Object> toMap();
}
