package dev.cv.bracelog;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Stands for {@code Mapped Diagnostic Context}.
 *
 * <p>A utility class that manages a collection of key-value pairs stored within a {@link
 * ThreadLocal}. All key-value pairs that are saved here are then visible throughout the lifecycle
 * of the thread, and all of them are injected automatically as extra attributes into each log. This
 * is useful if specific information is desired to be logged throughout the lifecycle of the thread
 * in addition to the basic metadata without the need to track that information across the
 * application's code and manually appending it to every log invocation.
 *
 * <p>NOTE: Ensure that you (the caller) are performing your due diligence and cleaning up after
 * yourselves when MDC variables are no longer needed by invoking {@link MDC#clear()} at the end of
 * your thread's life or shutdown hooks. Failure to do so can result in memory leaks and data
 * bleeding into subsequent threads in your code, especially in long-running applications like web
 * servers.
 */
public final class MDC {

  private static final ThreadLocal<Map<String, String>> contextProperties =
      ThreadLocal.withInitial(HashMap::new);

  private MDC() {
    // No instantiation allowed
  }

  /**
   * Adds the specified key and value into the MDC.
   *
   * @param key The key (must not be null).
   * @param value The associated value.
   * @throws IllegalArgumentException If the key is null.
   */
  public static void put(String key, String value) {

    if (key == null) {
      throw new IllegalArgumentException("The MDC key cannot be null!");
    }
    contextProperties.get().put(key, value);
  }

  /**
   * Returns the object associated with the specified key currently maintained in the MDC. If no
   * such key exists, then {@code null} is returned.
   *
   * @param key The key to fetch.
   * @return The associated value, or null if no key exists.
   * @throws IllegalArgumentException If the key is null.
   */
  public static String get(String key) {

    if (key == null) {
      throw new IllegalArgumentException("The MDC key cannot be null!");
    }
    return contextProperties.get().get(key);
  }

  /**
   * Removes the key-value pairing currently maintained in the MDC, given the key, and returns the
   * associated value (if it existed in the first place). If no such pairing exists, then {@code
   * null} is returned.
   *
   * @param key The key to remove.
   * @return The associated value that was removed.
   * @throws IllegalArgumentException If the key is null.
   */
  public static String remove(String key) {

    if (key == null) {
      throw new IllegalArgumentException("The MDC key cannot be null!");
    }
    return contextProperties.get().remove(key);
  }

  /** Clears out the MDC of all key-value pairings. */
  public static void clear() {
    contextProperties.remove();
  }

  /**
   * Sets the map for the MDC to the specified key-value map, replacing the currently existing one
   * entirely (if one is present).
   *
   * @param contextMap The key-value map to set into the MDC.
   * @throws IllegalArgumentException If the map provided is null.
   */
  public static void setContextMap(Map<String, String> contextMap) {

    if (contextMap == null) {
      throw new IllegalArgumentException("The context map cannot be null!");
    }
    contextProperties.set(contextMap);
  }

  /**
   * Returns an immutable copy of all of the current key-value pairings currently in the MDC.
   *
   * @return Copy of the key-values in the MDC.
   */
  public static Map<String, String> getCopyOfContextMap() {
    return Collections.unmodifiableMap(contextProperties.get());
  }
}
