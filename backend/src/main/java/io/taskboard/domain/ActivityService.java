package io.taskboard.domain;

import io.taskboard.repo.ActivityRepository;
import io.taskboard.ws.BoardBroadcaster;
import io.taskboard.ws.BoardEvent;
import java.util.List;
import org.springframework.stereotype.Service;

/** Records board activity entries and broadcasts them so connected clients update their feed. */
@Service
public class ActivityService {

  private final ActivityRepository activities;
  private final BoardBroadcaster broadcaster;

  public ActivityService(ActivityRepository activities, BoardBroadcaster broadcaster) {
    this.activities = activities;
    this.broadcaster = broadcaster;
  }

  public Activity record(
      String boardId, String actor, String action, String cardId, String detail) {
    Activity saved = activities.save(new Activity(boardId, actor, action, cardId, detail));
    broadcaster.broadcast(BoardEvent.of("activity.logged", boardId, saved));
    return saved;
  }

  public List<Activity> feed(String boardId) {
    return activities.findByBoardIdOrderByAtAsc(boardId);
  }
}
