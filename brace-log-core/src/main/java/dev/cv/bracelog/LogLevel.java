package dev.cv.bracelog;

/**
 * An enumeration representing the levels of severity for logs to be appended. Every logger (that
 * isn't disabled) will have a logging level set, and all logs with a level equal to or higher than
 * its configured logging level will be appended (except special conditions set otherwise).
 *
 * <p>Typically, the lower logging levels are, the more fine-grained and informative they become.
 * Lower level logs tend to be for debugging and extreme detailing of events. Higher level logs are
 * more severe, or represent erroneous events (typically the higher level you go, the more severe
 * the error logs are). The highest enumeration value {@link LogLevel#OFF} is not a logging level,
 * but a setting to disable the logger entirely.
 */
public enum LogLevel {

  /** {@code TRACE} logging level. */
  TRACE,

  /** {@code DEBUG} logging level. */
  DEBUG,

  /** {@code INFO} logging level. */
  INFO,

  /** {@code WARN} logging level. */
  WARN,

  /** {@code ERROR} logging level. */
  ERROR,

  /** {@code FATAL} logging level. */
  FATAL,

  /** {@code OFF} - indicates a logger is disabled and no logs are appended. */
  OFF;

  /**
   * Returns the log level enumeration value whose name is equal to {@code name}, case-insensitive.
   * Throws back a {@link IllegalArgumentException} if no value is matched.
   *
   * @param name The logging level name to match.
   * @return The logging level enumeration value.
   * @throws IllegalArgumentException If no match is found.
   */
  public static LogLevel resolve(String name) {

    for (LogLevel level : LogLevel.values()) {
      if (name.equalsIgnoreCase(level.name())) {
        return level;
      }
    }
    throw new IllegalArgumentException(
        "Failed to resolve the LogLevel enumeration from value: " + name);
  }
}
