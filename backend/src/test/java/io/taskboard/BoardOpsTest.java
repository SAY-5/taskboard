package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardOps;
import io.taskboard.domain.Column;
import java.util.List;
import org.junit.jupiter.api.Test;

class BoardOpsTest {

  private Board boardWith(String cardId) {
    Board board = new Board("demo");
    Column todo = new Column("todo", "To Do");
    Column done = new Column("done", "Done");
    todo.getCardOrder().add(cardId);
    board.setColumns(List.of(todo, done));
    return board;
  }

  @Test
  void moveRemovesCardFromSourceColumn() {
    Board board = boardWith("c1");

    String source = BoardOps.moveCard(board, "c1", "done", 0);

    assertThat(source).isEqualTo("todo");
    assertThat(board.column("todo").getCardOrder()).isEmpty();
    assertThat(board.column("done").getCardOrder()).containsExactly("c1");
  }

  @Test
  void cardBelongsToExactlyOneColumnAfterMove() {
    Board board = boardWith("c1");

    BoardOps.moveCard(board, "c1", "done", 0);

    assertThat(BoardOps.noDuplicatePlacements(board)).isTrue();
    assertThat(BoardOps.totalPlacements(board)).isEqualTo(1);
  }

  @Test
  void outOfRangeIndexAppends() {
    Board board = boardWith("c1");
    board.column("done").getCardOrder().add("c2");

    BoardOps.moveCard(board, "c1", "done", 99);

    assertThat(board.column("done").getCardOrder()).containsExactly("c2", "c1");
  }
}
