package com.ohspotted.params;

import com.ohspotted.OhSpottedParams;
import com.ohspotted.OhSpottedSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code POST /targets}.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class AddTargetParams implements OhSpottedParams {
  private final Map<String, Object> values;

  private AddTargetParams(Map<String, Object> values) {
    this.values = values;
  }

  /** Returns a new builder. */
  public static Builder builder() {
    return new Builder();
  }

  @Override
  public Map<String, Object> toMap() {
    return values;
  }

  /** Builder for {@link AddTargetParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Required. The page's LinkedIn address, as copied from a browser (with or without https and www) */
    public Builder url(String value) {
      values.put("url", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link AddTargetParams}. */
    public AddTargetParams build() {
      if (values.get("url") == null) {
        throw new OhSpottedSerializationException("The \"url\" parameter is required.", "url");
      }
      return new AddTargetParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
