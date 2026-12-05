package com.ohspotted.params;

import com.ohspotted.OhSpottedParams;
import com.ohspotted.OhSpottedSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code DELETE /targets/{id}}.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class RemoveTargetParams implements OhSpottedParams {
  private final Map<String, Object> values;

  private RemoveTargetParams(Map<String, Object> values) {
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

  /** Builder for {@link RemoveTargetParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Required. id returned when the page was added */
    public Builder id(String value) {
      values.put("id", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link RemoveTargetParams}. */
    public RemoveTargetParams build() {
      if (values.get("id") == null) {
        throw new OhSpottedSerializationException("The \"id\" parameter is required.", "id");
      }
      return new RemoveTargetParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
