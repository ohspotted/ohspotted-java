package com.ohspotted.params;

import com.ohspotted.OhSpottedParams;
import com.ohspotted.OhSpottedSerializationException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Parameters for {@code GET /targets}.
 *
 * <p>Generated from the OhSpotted OpenAPI document. Do not edit by hand.
 */
public final class ListTargetsParams implements OhSpottedParams {
  private final Map<String, Object> values;

  private ListTargetsParams(Map<String, Object> values) {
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

  /** Builder for {@link ListTargetsParams}. */
  public static final class Builder {
    private final Map<String, Object> values = new LinkedHashMap<>();

    private Builder() {}

    /** Only the target that follows this LinkedIn address (with or without https, www or tracking parameters): one item, or none when the page isn't on the list */
    public Builder url(String value) {
      values.put("url", value);
      return this;
    }

    /** Only this kind of page Allowed values: profile, company, job. */
    public Builder kind(String value) {
      values.put("kind", value);
      return this;
    }

    /** Page number Default: 1. */
    public Builder page(Long value) {
      values.put("page", value);
      return this;
    }

    /** Targets per page Default: 50. */
    public Builder limit(Long value) {
      values.put("limit", value);
      return this;
    }

    /** Validates required parameters and returns the immutable {@link ListTargetsParams}. */
    public ListTargetsParams build() {
      return new ListTargetsParams(java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values)));
    }
  }
}
