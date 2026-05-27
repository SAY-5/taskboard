package io.taskboard.ws;

import java.time.Instant;

/**
 * A change broadcast to every client subscribed to a board. The {@code type} names the change and
 * {@code payload} carries the affected entity. Clients apply these to keep their view in sync.
 */
public record BoardEvent(String type, String boardId, Object payload, Instant at) {

  public static BoardEvent of(String type, String boardId, Object payload) {
    return new BoardEvent(type, boardId, payload, Instant.now());
  }
}
