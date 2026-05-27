package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.ws.BoardBroadcaster;
import io.taskboard.ws.BoardEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Asserts the service broadcasts the event types the client protocol expects. */
@SpringBootTest
class BroadcastContractTest extends MongoTestSupport {

  static final List<BoardEvent> RECORDED = new ArrayList<>();

  @TestConfiguration
  static class RecordingConfig {
    @Bean
    @Primary
    BoardBroadcaster recordingBroadcaster() {
      return RECORDED::add;
    }
  }

  @Autowired private BoardService service;

  @BeforeEach
  void reset() {
    RECORDED.clear();
  }

  @Test
  void createAndMoveEmitExpectedEventTypes() {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    String done = board.getColumns().get(2).getId();
    Card card = service.createCard(board.getId(), todo, "Task", null, "alice");

    service.moveCard(board.getId(), card.getId(), done, 0, "alice");

    assertThat(RECORDED)
        .extracting(BoardEvent::type)
        .containsSubsequence("card.created", "card.moved");
    assertThat(RECORDED).allSatisfy(e -> assertThat(e.boardId()).isEqualTo(board.getId()));
  }
}
