package dev.cv.bracelog.core;

import dev.cv.bracelog.LogEventBuilder;

/**
 * A no-op implementation for {@link LogEventBuilder}. None of the implementing functions do
 * anything.
 */
public class NoopLogEventBuilder implements LogEventBuilder {

  // An instance of this class to return for the fluent APIs
  private static final NoopLogEventBuilder INSTANCE = new NoopLogEventBuilder();

  private NoopLogEventBuilder() {
    // No instantiation allowed - use the static reference only.
  }

  /**
   * Returns
   *
   * @return
   */
  public static NoopLogEventBuilder getInstance() {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, CharSequence value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, String value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, short value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, int value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, long value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, float value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, double value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, boolean value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder addKeyValue(String key, Object value) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public LogEventBuilder setCause(Throwable cause) {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  @Override
  public void log() {
    // NOOP - does nothing
  }

  /** {@inheritDoc} */
  @Override
  public void log(String message) {
    // NOOP - does nothing
  }

  /** {@inheritDoc} */
  @Override
  public void log(String message, Object arg) {
    // NOOP - does nothing
  }

  /** {@inheritDoc} */
  @Override
  public void log(String message, Object arg1, Object arg2) {
    // NOOP - does nothing
  }

  /** {@inheritDoc} */
  @Override
  public void log(String message, Object... args) {
    // NOOP - does nothing
  }
}
