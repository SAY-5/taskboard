package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.domain.Column;
import io.taskboard.repo.BoardRepository;
import io.taskboard.repo.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BoardServiceIntegrationTest extends MongoTestSupport {

  @Autowired private BoardService service;
  @Autowired private BoardRepository boards;
  @Autowired private CardRepository cards;

  @BeforeEach
  void clean() {
    boards.deleteAll();
    cards.deleteAll();
  }

  @Test
  void createBoardSeedsThreeColumns() {
    Board board = service.createBoard("Sprint 1");

    assertThat(board.getId()).isNotBlank();
    assertThat(board.getColumns())
        .extracting(Column::getName)
        .containsExactly("To Do", "In Progress", "Done");
  }

  @Test
  void createCardPlacesItInColumnOrder() {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();

    Card card = service.createCard(board.getId(), todo, "Write spec", "details", "alice");

    Board reloaded = service.getBoard(board.getId());
    assertThat(reloaded.column(todo).getCardOrder()).containsExactly(card.getId());
    assertThat(card.getColumnId()).isEqualTo(todo);
  }

  @Test
  void addColumnAppendsToBoard() {
    Board board = service.createBoard("Sprint 1");

    Column added = service.addColumn(board.getId(), "Review");

    Board reloaded = service.getBoard(board.getId());
    assertThat(reloaded.getColumns()).extracting(Column::getName).contains("Review");
    assertThat(reloaded.column(added.getId())).isNotNull();
  }

  @Test
  void updateCardBumpsVersionAndSeq() {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    Card card = service.createCard(board.getId(), todo, "Draft", null, "alice");

    Card updated =
        service.updateCard(card.getId(), "Draft v2", "now with detail", card.getVersion(), "alice");

    assertThat(updated.getTitle()).isEqualTo("Draft v2");
    assertThat(updated.getDescription()).isEqualTo("now with detail");
    assertThat(updated.getSeq()).isEqualTo(card.getSeq() + 1);
    assertThat(updated.getVersion()).isGreaterThan(card.getVersion());
  }

  @Test
  void updateCardRejectsStaleVersion() {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    Card card = service.createCard(board.getId(), todo, "Draft", null, "alice");

    org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> service.updateCard(card.getId(), "stale", null, card.getVersion() + 5, "alice"))
        .isInstanceOf(io.taskboard.domain.StaleEditException.class);
  }

  @Test
  void moveCardUpdatesColumnAndCard() {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    String done = board.getColumns().get(2).getId();
    Card card = service.createCard(board.getId(), todo, "Ship it", null, "alice");

    service.moveCard(board.getId(), card.getId(), done, 0, "alice");

    Board reloaded = service.getBoard(board.getId());
    assertThat(reloaded.column(todo).getCardOrder()).isEmpty();
    assertThat(reloaded.column(done).getCardOrder()).containsExactly(card.getId());
    Card movedCard = cards.findById(card.getId()).orElseThrow();
    assertThat(movedCard.getColumnId()).isEqualTo(done);
  }
}
