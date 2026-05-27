package io.taskboard.ws;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/** Publishes board events over STOMP to the per-board topic {@code /topic/boards/{id}}. */
@Component
public class StompBroadcaster implements BoardBroadcaster {

  private final SimpMessagingTemplate messaging;

  public StompBroadcaster(SimpMessagingTemplate messaging) {
    this.messaging = messaging;
  }

  @Override
  public void broadcast(BoardEvent event) {
    messaging.convertAndSend("/topic/boards/" + event.boardId(), event);
  }
}
