package io.taskboard.domain;

/** Thrown when an edit is submitted against an out-of-date card version. */
public class StaleEditException extends RuntimeException {

  public StaleEditException(String cardId, Long expected, Long actual) {
    super(
        "stale edit for card " + cardId + ": expected version " + expected + " but was " + actual);
  }
}
