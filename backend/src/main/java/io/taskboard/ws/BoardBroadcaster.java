package io.taskboard.ws;

/** Sends board events to subscribed clients. Abstracted so services can be tested without STOMP. */
public interface BoardBroadcaster {

  void broadcast(BoardEvent event);
}
