package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Activity;
import io.taskboard.domain.ActivityService;
import io.taskboard.domain.Board;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.repo.ActivityRepository;
import io.taskboard.repo.BoardRepository;
import io.taskboard.repo.CardRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Proves moves and edits land in the chronological activity feed with the right actor and action.
 */
@SpringBootTest
class ActivityFeedTest extends MongoTestSupport {

  @Autowired private BoardService boardService;
  @Autowired private ActivityService activityService;
  @Autowired private BoardRepository boards;
  @Autowired private CardRepository cards;
  @Autowired private ActivityRepository activities;

  @BeforeEach
  void clean() {
    boards.deleteAll();
    cards.deleteAll();
    activities.deleteAll();
  }

  @Test
  void moveEmitsActivityEntry() {
    Board board = boardService.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    String done = board.getColumns().get(2).getId();
    Card card = boardService.createCard(board.getId(), todo, "Task", null, "alice");

    boardService.moveCard(board.getId(), card.getId(), done, 0, "bob");

    List<Activity> feed = activityService.feed(board.getId());
    Activity move =
        feed.stream().filter(a -> a.getAction().equals("card.moved")).findFirst().orElseThrow();
    assertThat(move.getActor()).isEqualTo("bob");
    assertThat(move.getCardId()).isEqualTo(card.getId());
    assertThat(move.getDetail()).isEqualTo(done);
  }

  @Test
  void feedIsChronological() {
    Board board = boardService.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    String done = board.getColumns().get(2).getId();
    Card card = boardService.createCard(board.getId(), todo, "Task", null, "alice");
    boardService.updateCard(card.getId(), "Task v2", null, card.getVersion(), "alice");
    boardService.moveCard(board.getId(), card.getId(), done, 0, "bob");

    List<Activity> feed = activityService.feed(board.getId());

    assertThat(feed)
        .extracting(Activity::getAction)
        .containsExactly("card.created", "card.updated", "card.moved");
  }
}
