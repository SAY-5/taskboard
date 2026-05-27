package io.taskboard.ws;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

/**
 * Bridges STOMP session lifecycle to the presence tracker. A subscription to a board topic counts
 * as a viewer joining; a disconnect removes them. Each change is broadcast so other clients update
 * their viewer list live.
 */
@Component
public class PresenceListener {

  private static final String TOPIC_PREFIX = "/topic/boards/";

  private final PresenceTracker tracker = new PresenceTracker();
  private final BoardBroadcaster broadcaster;

  public PresenceListener(BoardBroadcaster broadcaster) {
    this.broadcaster = broadcaster;
  }

  @EventListener
  public void onSubscribe(SessionSubscribeEvent event) {
    StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
    String destination = accessor.getDestination();
    if (destination == null || !destination.startsWith(TOPIC_PREFIX)) {
      return;
    }
    String boardId = destination.substring(TOPIC_PREFIX.length());
    String actor = actorOf(accessor);
    tracker.join(accessor.getSessionId(), boardId, actor);
    broadcaster.broadcast(BoardEvent.of("presence.updated", boardId, tracker.viewers(boardId)));
  }

  @EventListener
  public void onDisconnect(SessionDisconnectEvent event) {
    PresenceTracker.Departure departure = tracker.leave(event.getSessionId());
    if (departure != null) {
      broadcaster.broadcast(
          BoardEvent.of("presence.updated", departure.boardId(), departure.viewers()));
    }
  }

  public PresenceTracker tracker() {
    return tracker;
  }

  private static String actorOf(StompHeaderAccessor accessor) {
    String actor = accessor.getFirstNativeHeader("actor");
    return actor != null && !actor.isBlank() ? actor : "anonymous";
  }
}
