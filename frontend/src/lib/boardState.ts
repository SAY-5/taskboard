import type { Board } from './types';

/**
 * Applies a card move to a board in place of the source/target column ordering, mirroring the
 * backend invariant that a card appears in exactly one column. Returns a new board object so React
 * state updates stay immutable.
 */
export function applyMove(
  board: Board,
  cardId: string,
  targetColumnId: string,
  targetIndex: number,
): Board {
  const columns = board.columns.map((col) => ({
    ...col,
    cardOrder: col.cardOrder.filter((id) => id !== cardId),
  }));
  const target = columns.find((col) => col.id === targetColumnId);
  if (!target) {
    return board;
  }
  const index = Math.max(0, Math.min(targetIndex, target.cardOrder.length));
  target.cardOrder.splice(index, 0, cardId);
  return { ...board, columns };
}

/** Column id that currently lists the given card, or undefined when unplaced. */
export function columnOf(board: Board, cardId: string): string | undefined {
  return board.columns.find((col) => col.cardOrder.includes(cardId))?.id;
}
