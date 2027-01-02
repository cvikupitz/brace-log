package dev.cv.bracelog.core.loggers;

import dev.cv.bracelog.LogEventBuilder;
import dev.cv.bracelog.LogLevel;
import dev.cv.bracelog.Logger;
import dev.cv.bracelog.core.NoopLogEventBuilder;

public final class NoopLogger extends Logger {

  private static final NoopLogEventBuilder NOOP_LOG_BUILDER = NoopLogEventBuilder.getInstance();

  @Override
  public LogEventBuilder atLevel(LogLevel logLevel) {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public LogEventBuilder atTrace() {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public LogEventBuilder atDebug() {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public LogEventBuilder atInfo() {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public LogEventBuilder atWarn() {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public LogEventBuilder atError() {
    return NOOP_LOG_BUILDER;
  }

  @Override
  public void dispatch(
      LogLevel logLevel, CharSequence message, Throwable thrown, Object... params) {
    // NOOP - do nothing
  }
}
