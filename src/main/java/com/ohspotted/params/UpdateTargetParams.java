package com.ohspotted.params;

import com.ohspotted.OhSpottedParams;
import com.ohspotted.OhSpottedSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code PATCH /targets/{id}}.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class UpdateTargetParams implements OhSpottedParams {
  private final Map<String, Object> values;

  private UpdateTargetParams(Map<String, Object> values) {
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

  /** Builder for {@link UpdateTargetParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Required. id returned when the page was added */
    public Builder id(String value) {
      values.put("id", value);
      return this;
    }

    /** true to pause, false to resume */
    public Builder paused(Boolean value) {
      values.put("paused", value);
      return this;
    }

    /** true to leave it out of the email */
    public Builder muted(Boolean value) {
      values.put("muted", value);
      return this;
    }

    /** true to mark its signals as seen; false is refused */
    public Builder seen(Boolean value) {
      values.put("seen", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link UpdateTargetParams}. */
    public UpdateTargetParams build() {
      if (values.get("id") == null) {
        throw new OhSpottedSerializationException("The \"id\" parameter is required.", "id");
      }
      return new UpdateTargetParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
