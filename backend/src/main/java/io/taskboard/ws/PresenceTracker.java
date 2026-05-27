package io.taskboard.ws;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks who is currently viewing each board. A viewer joins when their client subscribes to the
 * board topic and leaves when the session ends. Kept in memory because presence is live state, not
 * history.
 */
public class PresenceTracker {

  private final Map<String, Set<String>> viewersByBoard = new ConcurrentHashMap<>();
  private final Map<String, BoardViewer> bySession = new ConcurrentHashMap<>();

  /** Records that the session is viewing the board and returns the current viewer set. */
  public Set<String> join(String sessionId, String boardId, String actor) {
    bySession.put(sessionId, new BoardViewer(boardId, actor));
    viewersByBoard.computeIfAbsent(boardId, k -> ConcurrentHashMap.newKeySet()).add(actor);
    return viewers(boardId);
  }

  /**
   * Removes the session. Returns the board it was viewing with the remaining viewers, or null when
   * the session was not tracked.
   */
  public Departure leave(String sessionId) {
    BoardViewer viewer = bySession.remove(sessionId);
    if (viewer == null) {
      return null;
    }
    boolean stillViewing = bySession.values().stream().anyMatch(v -> v.matches(viewer));
    Set<String> viewers = viewersByBoard.get(viewer.boardId());
    if (viewers != null && !stillViewing) {
      viewers.remove(viewer.actor());
    }
    return new Departure(viewer.boardId(), viewers(viewer.boardId()));
  }

  public Set<String> viewers(String boardId) {
    return Set.copyOf(viewersByBoard.getOrDefault(boardId, Set.of()));
  }

  private record BoardViewer(String boardId, String actor) {
    boolean matches(BoardViewer other) {
      return boardId.equals(other.boardId()) && actor.equals(other.actor());
    }
  }

  /** Result of a session leaving: the affected board and its remaining viewers. */
  public record Departure(String boardId, Set<String> viewers) {}
}
