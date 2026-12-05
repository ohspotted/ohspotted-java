package com.ohspotted;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Function;
import com.ohspotted.params.*;

/**
 * Official OhSpotted API client. Create one instance and reuse it; it is thread-safe.
 *
 * <pre>{@code
 * OhSpottedClient client = OhSpottedClient.fromEnv(); // reads OHSPOTTED_API_KEY
 * ApiResponse response = client.addTarget(AddTargetParams.builder().url("https://www.linkedin.com/company/linkedin").build());
 * }</pre>
 */
public final class OhSpottedClient {
  /** Production API origin. */
  public static final String DEFAULT_BASE_URL = "https://www.ohspotted.com/api/v1";

  /** Default client-side deadline per request. */
  public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(120);

  /** Environment variable read by {@link #fromEnv()}. */
  public static final String API_KEY_ENVIRONMENT_VARIABLE = "OHSPOTTED_API_KEY";

  /** SDK version sent in the User-Agent header. */
  public static final String VERSION = "0.1.0";

  /** Tasks run at the same time by {@link #batch}. */
  public static final int DEFAULT_CONCURRENCY = 10;

  /** Retries after a network error or a 408, 500, 502, 503 or 504 response. */
  public static final int MAX_RETRIES = 3;

  /** Each retry waits this many times longer than the previous one (a Retry-After header wins). */
  public static final double RETRY_BACKOFF_FACTOR = 1.5;

  /** Delay before the first retry. */
  public static final Duration DEFAULT_RETRY_DELAY = Duration.ofSeconds(1);

  /** Longest delay between two attempts. */
  public static final Duration MAX_RETRY_DELAY = Duration.ofSeconds(30);

  private static final Set<Integer> RETRYABLE_STATUSES = Set.of(408, 500, 502, 503, 504);

  private static final List<String> ERROR_MESSAGE_KEYS = List.of("error", "message", "error_message", "detail");

  private final String apiKey;
  private final String baseUrl;
  private final Duration timeout;
  private final Map<String, String> headers;
  private final OhSpottedTransport transport;
  private final int maxRetries;
  private final Duration retryDelay;

  private OhSpottedClient(Builder builder) {
    String key = builder.apiKey;
    if (key == null || key.isBlank()) {
      throw new OhSpottedConfigurationException(
          "A non-blank OhSpotted API key is required. Pass apiKey(...) or set " + API_KEY_ENVIRONMENT_VARIABLE + ".");
    }
    if (key.indexOf('\r') >= 0 || key.indexOf('\n') >= 0) {
      throw new OhSpottedConfigurationException("The OhSpotted API key cannot be used in an HTTP header.");
    }
    String base = builder.baseUrl.replaceAll("/+$", "");
    URI uri;
    try {
      uri = URI.create(base);
    } catch (IllegalArgumentException e) {
      throw new OhSpottedConfigurationException("baseUrl must be an absolute http or https URL.", e);
    }
    if (!("https".equals(uri.getScheme()) || "http".equals(uri.getScheme())) || uri.getHost() == null) {
      throw new OhSpottedConfigurationException("baseUrl must be an absolute http or https URL.");
    }
    if (builder.timeout != null && (builder.timeout.isNegative() || builder.timeout.isZero())) {
      throw new OhSpottedConfigurationException("timeout must be positive, or null to disable it.");
    }
    this.apiKey = key;
    this.baseUrl = base;
    this.timeout = builder.timeout;
    this.headers = Map.copyOf(builder.headers);
    if (builder.maxRetries < 0) {
      throw new OhSpottedConfigurationException("maxRetries must be zero or more.");
    }
    if (builder.retryDelay == null || builder.retryDelay.isNegative()) {
      throw new OhSpottedConfigurationException("retryDelay must be zero or more.");
    }
    this.maxRetries = builder.maxRetries;
    this.retryDelay = builder.retryDelay;
    this.transport = builder.transport != null ? builder.transport : OhSpottedTransport.defaultTransport();
  }

  /** Creates a client that reads the API key from {@value #API_KEY_ENVIRONMENT_VARIABLE}. */
  public static OhSpottedClient fromEnv() {
    return builder().build();
  }

  /** Creates a client with an explicit API key. */
  public static OhSpottedClient of(String apiKey) {
    return builder().apiKey(apiKey).build();
  }

  /** Returns a new builder. The API key defaults to {@value #API_KEY_ENVIRONMENT_VARIABLE}. */
  public static Builder builder() {
    return new Builder();
  }

  /**
   * Sends any request, including endpoints released after this SDK version. GET parameters travel
   * in the query string; POST parameters travel in a JSON body.
   */
  public ApiResponse request(String method, String path, Map<String, ?> params) {
    return request(method, path, params, RequestOptions.defaults());
  }

  /** {@link #request(String, String, Map)} with per-request options. */
  public ApiResponse request(String method, String path, Map<String, ?> params, RequestOptions options) {
    String verb = method == null ? "" : method.toUpperCase(Locale.ROOT);
    return send(verb, path, params == null ? Map.of() : params, options, false);
  }

  /**
   * Follow a page. Adds a LinkedIn profile, company page or job to the list. The first read happens shortly after, usually within minutes, and only takes the starting picture: signals are what changes after it, once a day. Needs the credits of one read (2 fo…
   *
   * <p>{@code POST /targets}
   */
  public ApiResponse addTarget(AddTargetParams params) {
    return addTarget(params, RequestOptions.defaults());
  }

  /** {@code POST /targets} with per-request options. */
  public ApiResponse addTarget(AddTargetParams params, RequestOptions options) {
    return call("add_target", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * Get a page you follow. One target, with its latest signal.
   *
   * <p>{@code GET /targets/{id}}
   */
  public ApiResponse getTarget(GetTargetParams params) {
    return getTarget(params, RequestOptions.defaults());
  }

  /** {@code GET /targets/{id}} with per-request options. */
  public ApiResponse getTarget(GetTargetParams params, RequestOptions options) {
    return call("get_target", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * Get your plan and credits. The plan, the credits left, how many pages are followed and how many the plan allows, and the credits the active pages use in 30 days. Everything here uses the account's own list and credits, like the app: each page followed is read once a…
   *
   * <p>{@code GET /usage}
   */
  public ApiResponse getUsage() {
    return getUsage(RequestOptions.defaults());
  }

  /** {@code GET /usage} with per-request options. */
  public ApiResponse getUsage(RequestOptions options) {
    return call("get_usage", Map.of(), options);
  }

  /**
   * Read what changed on all your pages. The signals found on every page of the list since each was added, newest first: the same as The Tea in the app.
   *
   * <p>{@code GET /signals}
   */
  public ApiResponse listSignals(ListSignalsParams params) {
    return listSignals(params, RequestOptions.defaults());
  }

  /** {@code GET /signals} with per-request options. */
  public ApiResponse listSignals(ListSignalsParams params, RequestOptions options) {
    return call("list_signals", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * Read what changed on a page. The signals found on one page since the account added it, newest first. A signal is a change between two daily reads: nothing is found between them, and a change made and undone between two reads is never seen.
   *
   * <p>{@code GET /targets/{id}/signals}
   */
  public ApiResponse listTargetSignals(ListTargetSignalsParams params) {
    return listTargetSignals(params, RequestOptions.defaults());
  }

  /** {@code GET /targets/{id}/signals} with per-request options. */
  public ApiResponse listTargetSignals(ListTargetSignalsParams params, RequestOptions options) {
    return call("list_target_signals", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * List the pages you follow. The account's list, newest first, with each page's state and its latest signal. A target is a LinkedIn profile, company page or job followed by the account. Send url to find out whether one LinkedIn page is on the list.
   *
   * <p>{@code GET /targets}
   */
  public ApiResponse listTargets(ListTargetsParams params) {
    return listTargets(params, RequestOptions.defaults());
  }

  /** {@code GET /targets} with per-request options. */
  public ApiResponse listTargets(ListTargetsParams params, RequestOptions options) {
    return call("list_targets", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * Mark everything as seen. Marks every signal found so far as seen, on every page of the list. No body is needed. For one page, send seen: true to PATCH /targets/{id}.
   *
   * <p>{@code POST /signals/seen}
   */
  public ApiResponse markSignalsSeen() {
    return markSignalsSeen(RequestOptions.defaults());
  }

  /** {@code POST /signals/seen} with per-request options. */
  public ApiResponse markSignalsSeen(RequestOptions options) {
    return call("mark_signals_seen", Map.of(), options);
  }

  /**
   * Stop following a page. Takes the page off the list. Its signals are no longer shown to the account; nothing else changes for the people who follow it too.
   *
   * <p>{@code DELETE /targets/{id}}
   */
  public ApiResponse removeTarget(RemoveTargetParams params) {
    return removeTarget(params, RequestOptions.defaults());
  }

  /** {@code DELETE /targets/{id}} with per-request options. */
  public ApiResponse removeTarget(RemoveTargetParams params, RequestOptions options) {
    return call("remove_target", params == null ? Map.of() : params.toMap(), options);
  }

  /**
   * Pause, resume, mute or mark a page as seen. Send paused, muted and/or seen. A paused page isn't read and costs nothing; a muted page is still read and its signals are kept, but it isn't in the daily email. seen: true marks every signal found on the page so far as seen. A page paused…
   *
   * <p>{@code PATCH /targets/{id}}
   */
  public ApiResponse updateTarget(UpdateTargetParams params) {
    return updateTarget(params, RequestOptions.defaults());
  }

  /** {@code PATCH /targets/{id}} with per-request options. */
  public ApiResponse updateTarget(UpdateTargetParams params, RequestOptions options) {
    return call("update_target", params == null ? Map.of() : params.toMap(), options);
  }

  private ApiResponse call(String name, Map<String, Object> params, RequestOptions options) {
    Endpoints.Endpoint endpoint = Endpoints.ALL.get(name);
    RequestOptions opts = options == null ? RequestOptions.defaults() : options;
    String method = opts.method() == null ? endpoint.methods().get(0) : opts.method();
    if (!endpoint.methods().contains(method)) {
      throw new OhSpottedConfigurationException(
          endpoint.path() + " supports " + String.join(", ", endpoint.methods()) + ", not " + method + ".");
    }
    for (String required : endpoint.required()) {
      if (params.get(required) == null) {
        throw new OhSpottedSerializationException("The \"" + required + "\" parameter is required.", required);
      }
    }
    return send(method, endpoint.path(), params, opts, endpoint.json());
  }

  private ApiResponse send(
      String method, String path, Map<String, ?> params, RequestOptions options, boolean expectJson) {
    if (!List.of("GET", "POST", "PATCH", "DELETE").contains(method)) {
      throw new OhSpottedConfigurationException("Unsupported HTTP method: " + method + ".");
    }
    if (path == null || !path.startsWith("/")) {
      throw new OhSpottedConfigurationException("The request path must start with \"/\".");
    }
    RequestOptions opts = options == null ? RequestOptions.defaults() : options;
    Serialization.Serialized serialized = Serialization.serialize(method, path, params);
    String url = baseUrl + serialized.path() + (serialized.query().isEmpty() ? "" : "?" + serialized.query());

    Map<String, String> requestHeaders = new LinkedHashMap<>();
    requestHeaders.put("Accept", "application/json, */*;q=0.8");
    requestHeaders.put("User-Agent", "ohspotted-java/" + VERSION);
    requestHeaders.putAll(headers);
    requestHeaders.putAll(opts.headers());
    requestHeaders.put("Authorization", "Bearer " + apiKey);
    byte[] body = null;
    if (serialized.body() != null) {
      requestHeaders.put("Content-Type", "application/json");
      body = Serialization.toJson(serialized.body());
    }
    Duration requestTimeout = opts.timeout() != null ? opts.timeout() : timeout;

    int retries = opts.maxRetries() != null ? Math.max(opts.maxRetries(), 0) : maxRetries;
    RawResponse raw;
    for (int attempt = 0; ; attempt++) {
      String retryAfter = null;
      try {
        raw = transport.send(new OhSpottedTransport.Request(method, URI.create(url), requestHeaders, body, requestTimeout));
        if (raw.status() >= 200 && raw.status() <= 299) {
          break;
        }
        if (attempt >= retries || !isRetryable(raw)) {
          throw apiException(raw);
        }
        List<String> values = raw.headers().get("retry-after");
        retryAfter = values == null || values.isEmpty() ? null : values.get(0);
      } catch (HttpTimeoutException e) {
        throw new OhSpottedTransportException("OhSpotted request timed out.", e);
      } catch (IOException e) {
        if (attempt >= retries) {
          throw new OhSpottedTransportException("OhSpotted request failed before an HTTP response was received.", e);
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new OhSpottedTransportException("OhSpotted request was interrupted.", e);
      }
      pause(retryDelay(attempt, retryAfter));
    }
    ApiResponse response = new ApiResponse(raw);
    if (response.isJson()) {
      try {
        response.json();
      } catch (OhSpottedResponseDecodingException e) {
        throw new OhSpottedResponseDecodingException(
            "OhSpotted returned a successful JSON response that could not be decoded.", raw, e);
      }
    } else if (expectJson) {
      throw new OhSpottedResponseDecodingException(
          "OhSpotted returned a successful non-JSON response for a JSON operation.", raw, null);
    }
    return response;
  }

  private static boolean isRetryable(RawResponse raw) {
    return RETRYABLE_STATUSES.contains(raw.status());
  }

  private Duration retryDelay(int attempt, String retryAfter) {
    if (retryAfter != null) {
      try {
        double seconds = Double.parseDouble(retryAfter.trim());
        if (seconds >= 0) {
          return Duration.ofMillis((long) (Math.min(seconds, 60) * 1000));
        }
      } catch (NumberFormatException e) {
        // An HTTP date: fall back to exponential backoff.
      }
    }
    double millis = retryDelay.toMillis() * Math.pow(RETRY_BACKOFF_FACTOR, attempt);
    return Duration.ofMillis((long) Math.min(millis, MAX_RETRY_DELAY.toMillis()));
  }

  private static void pause(Duration delay) {
    try {
      Thread.sleep(delay.toMillis());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new OhSpottedTransportException("OhSpotted request was interrupted while waiting to retry.", e);
    }
  }

  /**
   * Runs {@code task} for every item on {@code concurrency} threads and returns one {@link BatchResult} per
   * item, in input order. A failing item never stops the others; the client is thread-safe.
   *
   * <pre>{@code
   * List<BatchResult<ApiResponse>> results = client.batch(ids, 5, id -> client.someEndpoint(...));
   * }</pre>
   */
  public <I, T> List<BatchResult<T>> batch(Collection<? extends I> items, int concurrency, Function<? super I, ? extends T> task) {
    if (concurrency < 1) {
      throw new OhSpottedConfigurationException("concurrency must be a positive integer.");
    }
    List<I> list = new ArrayList<>(items);
    if (list.isEmpty()) {
      return List.of();
    }
    ExecutorService pool = Executors.newFixedThreadPool(Math.min(concurrency, list.size()), runnable -> {
      Thread thread = new Thread(runnable, "ohspotted-batch");
      thread.setDaemon(true);
      return thread;
    });
    try {
      List<Future<T>> futures = new ArrayList<>(list.size());
      for (I item : list) {
        futures.add(pool.submit(() -> task.apply(item)));
      }
      List<BatchResult<T>> results = new ArrayList<>(list.size());
      for (int i = 0; i < futures.size(); i++) {
        try {
          results.add(new BatchResult<>(i, futures.get(i).get(), null));
        } catch (ExecutionException e) {
          results.add(new BatchResult<>(i, null, e.getCause()));
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          throw new OhSpottedTransportException("batch was interrupted.", e);
        }
      }
      return results;
    } finally {
      pool.shutdownNow();
    }
  }

  /** {@link #batch(Collection, int, Function)} with {@link #DEFAULT_CONCURRENCY} threads. */
  public <I, T> List<BatchResult<T>> batch(Collection<? extends I> items, Function<? super I, ? extends T> task) {
    return batch(items, DEFAULT_CONCURRENCY, task);
  }

  private static OhSpottedApiException apiException(RawResponse raw) {
    JsonNode body = null;
    String message = null;
    String code = null;
    try {
      body = Serialization.MAPPER.readTree(raw.body());
    } catch (IOException e) {
      body = null;
    }
    if (body != null && body.isObject()) {
      // The API answers {"error": {"code", "message"}}.
      JsonNode nested = body.path("error").path("message");
      if (nested.isTextual()) {
        message = nested.asText();
      }
      JsonNode nestedCode = body.path("error").path("code");
      if (nestedCode.isTextual()) {
        code = nestedCode.asText();
      }
      for (String key : ERROR_MESSAGE_KEYS) {
        JsonNode value = body.get(key);
        if (value != null && value.isTextual() && !value.asText().isEmpty()) {
          message = value.asText();
          break;
        }
      }
    }
    return new OhSpottedApiException(raw, body, message, code);
  }

  /** Builder for {@link OhSpottedClient}. */
  public static final class Builder {
    private String apiKey = System.getenv(API_KEY_ENVIRONMENT_VARIABLE);
    private String baseUrl = DEFAULT_BASE_URL;
    private Duration timeout = DEFAULT_TIMEOUT;
    private final Map<String, String> headers = new LinkedHashMap<>();
    private OhSpottedTransport transport;
    private int maxRetries = MAX_RETRIES;
    private Duration retryDelay = DEFAULT_RETRY_DELAY;

    private Builder() {}

    /** Retries after a network error or a 408/5xx response; 0 disables retries. Default 3. */
    public Builder maxRetries(int maxRetries) {
      this.maxRetries = maxRetries;
      return this;
    }

    /** Delay before the first retry, growing 1.5x per retry. Default 1 second. */
    public Builder retryDelay(Duration retryDelay) {
      this.retryDelay = retryDelay;
      return this;
    }

    /** API key sent as a Bearer token in the {@code Authorization} header. */
    public Builder apiKey(String apiKey) {
      this.apiKey = apiKey;
      return this;
    }

    /** API origin, for tests or proxies. */
    public Builder baseUrl(String baseUrl) {
      this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl");
      return this;
    }

    /** Client-side deadline per request; null disables it. */
    public Builder timeout(Duration timeout) {
      this.timeout = timeout;
      return this;
    }

    /** Header sent with every request. */
    public Builder header(String name, String value) {
      headers.put(name, value);
      return this;
    }

    /** Custom transport; defaults to {@link java.net.http.HttpClient} without redirects. */
    public Builder transport(OhSpottedTransport transport) {
      this.transport = transport;
      return this;
    }

    /** Validates the configuration and creates the client. */
    public OhSpottedClient build() {
      return new OhSpottedClient(this);
    }
  }
}
