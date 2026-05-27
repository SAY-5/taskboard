package io.taskboard.domain;

/**
 * Thrown when a card move cannot settle after retrying against concurrent moves of the same card.
 */
public class ConcurrentMoveException extends RuntimeException {

  public ConcurrentMoveException(String cardId, Throwable cause) {
    super("could not resolve concurrent moves for card " + cardId, cause);
  }
}
