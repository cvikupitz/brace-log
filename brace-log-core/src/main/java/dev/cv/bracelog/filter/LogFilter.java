package dev.cv.bracelog.filter;

public interface LogFilter {

  enum FilterResult {
    ACCEPT,
    NEUTRAL,
    DENY
  }
}
