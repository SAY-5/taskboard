package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.ws.BoardEvent;
import io.taskboard.ws.PresenceListener;
import io.taskboard.ws.PresenceTracker;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

/** Presence join and leave over the STOMP session lifecycle. */
class PresenceTest {

  @Test
  void trackerAddsAndRemovesViewers() {
    PresenceTracker tracker = new PresenceTracker();

    tracker.join("s1", "b1", "alice");
    tracker.join("s2", "b1", "bob");
    assertThat(tracker.viewers("b1")).containsExactlyInAnyOrder("alice", "bob");

    PresenceTracker.Departure departure = tracker.leave("s1");
    assertThat(departure.boardId()).isEqualTo("b1");
    assertThat(tracker.viewers("b1")).containsExactly("bob");
  }

  @Test
  void subscribeAndDisconnectBroadcastPresence() {
    List<BoardEvent> events = new ArrayList<>();
    PresenceListener listener = new PresenceListener(events::add);

    listener.onSubscribe(subscribe("s1", "/topic/boards/b1", "alice"));
    listener.onDisconnect(new SessionDisconnectEvent(this, disconnectMessage("s1"), "s1", null));

    assertThat(events)
        .extracting(BoardEvent::type)
        .containsExactly("presence.updated", "presence.updated");
    assertThat(events.get(0).payload()).isEqualTo(java.util.Set.of("alice"));
    assertThat(events.get(1).payload()).isEqualTo(java.util.Set.of());
  }

  private SessionSubscribeEvent subscribe(String sessionId, String destination, String actor) {
    StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SUBSCRIBE);
    accessor.setSessionId(sessionId);
    accessor.setDestination(destination);
    accessor.setNativeHeader("actor", actor);
    Message<byte[]> message =
        MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    return new SessionSubscribeEvent(this, message);
  }

  private Message<byte[]> disconnectMessage(String sessionId) {
    StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.DISCONNECT);
    accessor.setSessionId(sessionId);
    return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
  }
}
