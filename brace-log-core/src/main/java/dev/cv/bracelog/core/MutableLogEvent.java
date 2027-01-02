package dev.cv.bracelog.core;

import dev.cv.bracelog.LogLevel;
import java.util.List;

public final class MutableLogEvent {

  private static final int MAX_ARGUMENTS = 25;

  private final Object[] arguments;

  private long timestamp;
  private LogLevel logLevel;
  private String loggerName;
  private String threadName;
  private String rawMessage;
  private String formattedMessage;
  private Throwable cause;
  private List<String> properties;

  public MutableLogEvent() {
    this.arguments = new Object[] {MAX_ARGUMENTS};
    reset();
  }

  public void reset() {
    this.timestamp = -1;
    this.logLevel = null;
    this.loggerName = null;
    this.threadName = null;
    this.rawMessage = null;
    this.formattedMessage = null;
    this.cause = null;
    this.properties = null;
    for (int i = 0; i < MAX_ARGUMENTS; i++) {
      arguments[i] = null;
    }
  }
}
