package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardOps;
import io.taskboard.domain.Column;
import java.util.ArrayList;
import java.util.List;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.constraints.IntRange;

/**
 * Property checks for the board move logic. These assert the structural invariants hold for any
 * card count and any sequence of moves, not just the hand-picked cases in the unit tests.
 */
class BoardOpsPropertyTest {

  private static final List<String> COLUMN_IDS = List.of("a", "b", "c");

  private Board boardWithCards(int cardCount) {
    Board board = new Board("p");
    List<Column> columns = new ArrayList<>();
    for (String id : COLUMN_IDS) {
      columns.add(new Column(id, id.toUpperCase()));
    }
    List<String> firstColumnOrder = columns.get(0).getCardOrder();
    for (int i = 0; i < cardCount; i++) {
      firstColumnOrder.add("card-" + i);
    }
    board.setColumns(columns);
    return board;
  }

  @Property
  void moveKeepsEveryCardInExactlyOneColumn(
      @ForAll @IntRange(min = 1, max = 8) int cardCount,
      @ForAll("columns") String target,
      @ForAll @IntRange(min = 0, max = 20) int index) {
    Board board = boardWithCards(cardCount);

    BoardOps.moveCard(board, "card-0", target, index);

    assertThat(BoardOps.noDuplicatePlacements(board)).isTrue();
    assertThat(BoardOps.totalPlacements(board)).isEqualTo(cardCount);
    assertThat(board.columnContaining("card-0").getId()).isEqualTo(target);
  }

  @Property
  void repeatedMovesNeverLoseACard(
      @ForAll @IntRange(min = 1, max = 6) int cardCount,
      @ForAll("moveSequence") List<String> targets) {
    Board board = boardWithCards(cardCount);

    for (String target : targets) {
      BoardOps.moveCard(board, "card-0", target, 0);
      assertThat(BoardOps.totalPlacements(board)).isEqualTo(cardCount);
      assertThat(BoardOps.noDuplicatePlacements(board)).isTrue();
    }
  }

  @Provide
  Arbitrary<String> columns() {
    return Arbitraries.of(COLUMN_IDS);
  }

  @Provide
  Arbitrary<List<String>> moveSequence() {
    return Arbitraries.of(COLUMN_IDS).list().ofMinSize(1).ofMaxSize(10);
  }
}
