package io.taskboard.domain;

import java.util.NoSuchElementException;

/**
 * Pure operations over the board structure. Keeping these free of persistence makes the column
 * ordering invariants directly testable: a move never leaves a card in two columns and never loses
 * it.
 */
public final class BoardOps {

  private BoardOps() {}

  /**
   * Moves a card to {@code targetColumnId} at {@code targetIndex}, removing it from whatever column
   * currently holds it. The card ends up in exactly one column. The index is clamped to the target
   * column size, so an out-of-range index appends rather than throwing.
   *
   * @return the id of the column the card was in before the move, or null if it was unplaced
   */
  public static String moveCard(
      Board board, String cardId, String targetColumnId, int targetIndex) {
    Column target = board.column(targetColumnId);
    if (target == null) {
      throw new NoSuchElementException("unknown column " + targetColumnId);
    }

    String sourceColumnId = null;
    for (Column c : board.getColumns()) {
      if (c.getCardOrder().remove(cardId)) {
        sourceColumnId = c.getId();
      }
    }

    int index = Math.max(0, Math.min(targetIndex, target.getCardOrder().size()));
    target.getCardOrder().add(index, cardId);
    return sourceColumnId;
  }

  /** Total number of card placements across every column. */
  public static int totalPlacements(Board board) {
    return board.getColumns().stream().mapToInt(c -> c.getCardOrder().size()).sum();
  }

  /** True when every card id appears in at most one column. */
  public static boolean noDuplicatePlacements(Board board) {
    long distinct =
        board.getColumns().stream().flatMap(c -> c.getCardOrder().stream()).distinct().count();
    return distinct == totalPlacements(board);
  }
}
