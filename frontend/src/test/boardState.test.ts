import { describe, expect, it } from 'vitest';
import { applyMove, columnOf } from '../lib/boardState';
import type { Board } from '../lib/types';

function board(): Board {
  return {
    id: 'b1',
    name: 'demo',
    version: 0,
    columns: [
      { id: 'todo', name: 'To Do', cardOrder: ['c1', 'c2'] },
      { id: 'done', name: 'Done', cardOrder: [] },
    ],
  };
}

describe('applyMove', () => {
  it('moves a card to another column', () => {
    const next = applyMove(board(), 'c1', 'done', 0);
    expect(next.columns[0].cardOrder).toEqual(['c2']);
    expect(next.columns[1].cardOrder).toEqual(['c1']);
  });

  it('keeps a card in exactly one column', () => {
    const next = applyMove(board(), 'c1', 'done', 0);
    const placements = next.columns.flatMap((c) => c.cardOrder);
    expect(placements.filter((id) => id === 'c1')).toHaveLength(1);
  });

  it('reorders within the same column', () => {
    const next = applyMove(board(), 'c2', 'todo', 0);
    expect(next.columns[0].cardOrder).toEqual(['c2', 'c1']);
  });

  it('does not mutate the input board', () => {
    const original = board();
    applyMove(original, 'c1', 'done', 0);
    expect(original.columns[0].cardOrder).toEqual(['c1', 'c2']);
  });
});

describe('columnOf', () => {
  it('finds the column holding a card', () => {
    expect(columnOf(board(), 'c2')).toBe('todo');
  });

  it('returns undefined for an unknown card', () => {
    expect(columnOf(board(), 'nope')).toBeUndefined();
  });
});
