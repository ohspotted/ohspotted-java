package com.ohspotted.params;

import com.ohspotted.OhSpottedParams;
import com.ohspotted.OhSpottedSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code GET /signals}.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class ListSignalsParams implements OhSpottedParams {
  private final Map<String, Object> values;

  private ListSignalsParams(Map<String, Object> values) {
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

  /** Builder for {@link ListSignalsParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Signals returned, newest first Default: 50. */
    public Builder limit(Long value) {
      values.put("limit", value);
      return this;
    }

    /** 1 (or true) for the signals not seen yet only; 0 (the default) for all of them Default: 0. */
    public Builder unread(Long value) {
      values.put("unread", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link ListSignalsParams}. */
    public ListSignalsParams build() {
      return new ListSignalsParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
