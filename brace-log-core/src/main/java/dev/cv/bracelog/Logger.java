package dev.cv.bracelog;

public abstract class Logger {

  private final String name;
  private volatile LogLevel effectiveLevel;
  private LogLevel explicitLevel;

  protected Logger(String name) {
    this.name = name;
  }

  protected Logger(String name, LogLevel logLevel) {
    this.name = name;
    this.explicitLevel = logLevel;
  }

  protected Logger(Class<?> clazz) {
    this.name = clazz.getCanonicalName();
  }

  protected Logger(Class<?> clazz, LogLevel logLevel) {
    this.name = clazz.getCanonicalName();
    this.explicitLevel = logLevel;
  }

  /**
   * Returns this logger instance's name.
   *
   * @return This logger's name.
   */
  public String getLoggerName() {
    return this.name;
  }

  /**
   * Returns the explicitly set logging level for this logger instance.
   *
   * <p>An explicit logging level is a logging level set only for this logger instance, and not
   * inherited from a parent logger or the root configuration. For most use cases, loggers will
   * inherit from the root configuration, and hence will be {@code null}.
   *
   * @return The explicit logging level for this logger, or {@code null} if unset.
   */
  public LogLevel getLevel() {
    return this.explicitLevel;
  }

  /**
   * Returns the effective logging level of this logger.
   *
   * <p>The effective logging level is the ultimate logging level that is configured for this logger
   * instance. This can either be the explicit logging level (if set) that is returned from {@link
   * #getLevel()}, or will be the closest inherited logging level, either from a parent logger or
   * external/root configuration. Unlike the method {@link #getLevel()}, return value will never be
   * null.
   *
   * @return The effective logging level for this logger.
   */
  public LogLevel getEffectiveLevel() {
    return (this.explicitLevel != null) ? this.explicitLevel : this.effectiveLevel;
  }

  // Helper method to check if the specified level is enabled for this logger or not
  private boolean isLevelEnabled(LogLevel logLevel) {
    if (this.explicitLevel != null) {
      return this.explicitLevel.compareTo(logLevel) <= 0;
    }
    return this.effectiveLevel.compareTo(logLevel) <= 0;
  }

  /**
   * Returns {@code true} if this logger is currently emitting logs, false otherwise. A logger will
   * emit logs if its logging level is set to anything other than {@link LogLevel#OFF}.
   *
   * @return {@code true} if logging is enabled for this logger instance, {@code false} otherwise.
   */
  public boolean isLoggerEnabled() {
    return isLevelEnabled(LogLevel.OFF);
  }

  /**
   * Returns {@code true} if this logger currently emits logs with the specified severity level
   * {@code logLevel} or lower, {@code false} otherwise.
   *
   * @param logLevel The logging level to check.
   * @return {@code true} if this logger's level is set to this level (or lower), {@code false} if
   *     not.
   */
  public boolean isEnabled(LogLevel logLevel) {
    return isLevelEnabled(logLevel);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#TRACE} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#TRACE} passed.
   *
   * @return {@code true} if trace level is enabled (or lower), {@code false} if not.
   */
  public boolean isTraceEnabled() {
    return isLevelEnabled(LogLevel.TRACE);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#DEBUG} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#DEBUG} passed.
   *
   * @return {@code true} if debug level is enabled (or lower), {@code false} if not.
   */
  public boolean isDebugEnabled() {
    return isLevelEnabled(LogLevel.DEBUG);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#INFO} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#INFO} passed.
   *
   * @return {@code true} if info level is enabled (or lower), {@code false} if not.
   */
  public boolean isInfoEnabled() {
    return isLevelEnabled(LogLevel.INFO);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#WARN} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#WARN} passed.
   *
   * @return {@code true} if warn level is enabled (or lower), {@code false} if not.
   */
  public boolean isWarnEnabled() {
    return isLevelEnabled(LogLevel.WARN);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#ERROR} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#ERROR} passed.
   *
   * @return {@code true} if error level is enabled (or lower), {@code false} if not.
   */
  public boolean isErrorEnabled() {
    return isLevelEnabled(LogLevel.ERROR);
  }

  /**
   * Returns {@code true} if this logger currently emits {@link LogLevel#FATAL} logs, {@code false}
   * otherwise. Similar to {@link isEnabled(LogLevel)} with {@link LogLevel#FATAL} passed.
   *
   * @return {@code true} if fatal level is enabled (or lower), {@code false} if not.
   */
  public boolean isFatalEnabled() {
    return isLevelEnabled(LogLevel.FATAL);
  }

  /**
   * Logs the specified message to {@link LogLevel#TRACE} level.
   *
   * @param message The message to log.
   */
  public void trace(String message) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#TRACE} level.
   *
   * @param message The message to log.
   */
  public void trace(CharSequence message) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#TRACE} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void trace(String message, Object arg) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#TRACE} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void trace(String message, Object arg1, Object arg2) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#TRACE} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void trace(String message, Object... args) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#TRACE} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void trace(String message, Throwable thrown) {
    if (isTraceEnabled()) {
      dispatch(LogLevel.TRACE, message, thrown);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#DEBUG} level.
   *
   * @param message The message to log.
   */
  public void debug(String message) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#DEBUG} level.
   *
   * @param message The message to log.
   */
  public void debug(CharSequence message) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#DEBUG} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void debug(String message, Object arg) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#DEBUG} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void debug(String message, Object arg1, Object arg2) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#DEBUG} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void debug(String message, Object... args) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#DEBUG} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void debug(String message, Throwable thrown) {
    if (isDebugEnabled()) {
      dispatch(LogLevel.DEBUG, message, thrown);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#INFO} level.
   *
   * @param message The message to log.
   */
  public void info(String message) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#INFO} level.
   *
   * @param message The message to log.
   */
  public void info(CharSequence message) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#INFO} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void info(String message, Object arg) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#INFO} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void info(String message, Object arg1, Object arg2) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#INFO} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void info(String message, Object... args) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#INFO} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void info(String message, Throwable thrown) {
    if (isInfoEnabled()) {
      dispatch(LogLevel.INFO, message, thrown);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#WARN} level.
   *
   * @param message The message to log.
   */
  public void warn(String message) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#WARN} level.
   *
   * @param message The message to log.
   */
  public void warn(CharSequence message) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#WARN} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void warn(String message, Object arg) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#WARN} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void warn(String message, Object arg1, Object arg2) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#WARN} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void warn(String message, Object... args) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#WARN} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void warn(String message, Throwable thrown) {
    if (isWarnEnabled()) {
      dispatch(LogLevel.WARN, message, thrown);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#ERROR} level.
   *
   * @param message The message to log.
   */
  public void error(String message) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#ERROR} level.
   *
   * @param message The message to log.
   */
  public void error(CharSequence message) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#ERROR} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void error(String message, Object arg) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#ERROR} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void error(String message, Object arg1, Object arg2) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#ERROR} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void error(String message, Object... args) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#ERROR} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void error(String message, Throwable thrown) {
    if (isErrorEnabled()) {
      dispatch(LogLevel.ERROR, message, thrown);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#FATAL} level.
   *
   * @param message The message to log.
   */
  public void fatal(String message) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, null);
    }
  }

  /**
   * Logs the specified message to {@link LogLevel#FATAL} level.
   *
   * @param message The message to log.
   */
  public void fatal(CharSequence message) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, null);
    }
  }

  /**
   * Logs the message to {@link LogLevel#FATAL} level in the specified format and argument.
   *
   * @param message The formatted string to log.
   * @param arg The argument to log.
   */
  public void fatal(String message, Object arg) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, null, arg);
    }
  }

  /**
   * Logs the message to {@link LogLevel#FATAL} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param arg1 The 1st argument to log.
   * @param arg2 The 2nd argument to log.
   */
  public void fatal(String message, Object arg1, Object arg2) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, null, arg1, arg2);
    }
  }

  /**
   * Logs the message to {@link LogLevel#FATAL} level in the specified format and arguments.
   *
   * @param message The formatted string to log.
   * @param args A collection of 3 or more arguments.
   */
  public void fatal(String message, Object... args) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, null, args);
    }
  }

  /**
   * Logs the specified {@link Throwable} to {@link LogLevel#FATAL} level with an accompanying
   * message.
   *
   * @param message The accompanying message.
   * @param thrown The throwable to log.
   */
  public void fatal(String message, Throwable thrown) {
    if (isFatalEnabled()) {
      dispatch(LogLevel.FATAL, message, thrown);
    }
  }

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at the
   * desired {@link LogLevel} specified. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @param logLevel The level to log at.
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atLevel(LogLevel logLevel);

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at logging
   * level {@link LogLevel#TRACE}. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atTrace();

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at logging
   * level {@link LogLevel#DEBUG}. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atDebug();

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at logging
   * level {@link LogLevel#INFO}. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atInfo();

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at logging
   * level {@link LogLevel#WARN}. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atWarn();

  /**
   * Starts a log event with the fluent API with an instance of {@link LogEventBuilder} at logging
   * level {@link LogLevel#ERROR}. If logging is disabled, then an instance of {@link
   * dev.cv.bracelog.core.NoopLogEventBuilder} is returned instead.
   *
   * @return Instance of a log builder for chaining commands.
   */
  public abstract LogEventBuilder atError();

  /**
   * The main entry point for the log event to be processed. Left abstract for subclasses to
   * implement.
   *
   * @param logLevel The desired log level.
   * @param message The formatted message to log.
   * @param thrown The cause (nullable).
   * @param params
   */
  public abstract void dispatch(
      LogLevel logLevel, CharSequence message, Throwable thrown, Object... params);
}
