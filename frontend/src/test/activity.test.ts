import { describe as group, expect, it } from 'vitest';
import { describe, reduceFeed, type ActivityEntry } from '../lib/activity';
import type { BoardEvent } from '../lib/types';

function entry(over: Partial<ActivityEntry>): ActivityEntry {
  return {
    id: 'a1',
    actor: 'alice',
    action: 'card.moved',
    cardId: 'c1',
    detail: 'done',
    at: '2026-01-01T00:00:00Z',
    ...over,
  };
}

group('describe', () => {
  it('renders a created line', () => {
    expect(describe(entry({ action: 'card.created', detail: 'Spec' }))).toBe('alice added "Spec"');
  });

  it('renders a moved line', () => {
    expect(describe(entry({ action: 'card.moved' }))).toBe('alice moved a card');
  });
});

group('reduceFeed', () => {
  const start = { viewers: [] as string[], activity: [] as ActivityEntry[] };

  it('updates viewers on presence', () => {
    const event: BoardEvent = {
      type: 'presence.updated',
      boardId: 'b1',
      payload: ['bob', 'alice'],
      at: '',
    };
    expect(reduceFeed(start, event).viewers).toEqual(['alice', 'bob']);
  });

  it('appends an activity entry', () => {
    const event: BoardEvent = {
      type: 'activity.logged',
      boardId: 'b1',
      payload: entry({}),
      at: '',
    };
    expect(reduceFeed(start, event).activity).toHaveLength(1);
  });

  it('ignores unrelated events', () => {
    const event: BoardEvent = { type: 'card.moved', boardId: 'b1', payload: {}, at: '' };
    expect(reduceFeed(start, event)).toBe(start);
  });
});
