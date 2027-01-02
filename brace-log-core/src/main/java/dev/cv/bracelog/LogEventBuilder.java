package dev.cv.bracelog;

/**
 * An interface representing a builder used for chaining commands to attach attributes to the
 * current log event. Callers than invoke {@link Logger#atLevel(LogLevel)} (or any of the other log
 * builder methods) to start a log event and use the below methods to chain as many properties as
 * needed to the current log. Finally, a terminal operator can be invoked to signal the end of the
 * event and send the log event to the appenders.
 */
public interface LogEventBuilder {

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, CharSequence value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, String value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, short value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, int value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, long value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, float value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, double value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, boolean value);

  /**
   * Attaches the specified key-value pairing to the current log event.
   *
   * @param key The JSON key.
   * @param value The associated JSON value.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder addKeyValue(String key, Object value);

  /**
   * Attaches the throwable cause to the current log event.
   *
   * @param cause The thrown exception.
   * @return This builder instance, for chaining commands.
   */
  LogEventBuilder setCause(Throwable cause);

  /** Terminal operator to log this current event. */
  void log();

  /**
   * Terminal operator to log this current event with the specified message.
   *
   * @param message The message to log.
   */
  void log(String message);

  /**
   * Terminal operator to log this current event with the specified formatted message and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  void log(String message, Object arg);

  /**
   * Terminal operator to log this current event with the specified formatted message and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  void log(String message, Object arg1, Object arg2);

  /**
   * Terminal operator to log this current event with the specified formatted message and arguments.
   *
   * @param message The formatted string to log.
   * @param args A list of 3 or more arguments to log.
   */
  void log(String message, Object... args);
}
