import type { BoardEvent } from './types';

export interface ActivityEntry {
  id: string;
  actor: string;
  action: string;
  cardId: string;
  detail: string;
  at: string;
}

/** Human-readable line for one activity entry. */
export function describe(entry: ActivityEntry): string {
  switch (entry.action) {
    case 'card.created':
      return `${entry.actor} added "${entry.detail}"`;
    case 'card.updated':
      return `${entry.actor} edited "${entry.detail}"`;
    case 'card.moved':
      return `${entry.actor} moved a card`;
    default:
      return `${entry.actor} ${entry.action}`;
  }
}

/** Folds a board event into the running presence and activity state. */
export function reduceFeed(
  state: { viewers: string[]; activity: ActivityEntry[] },
  event: BoardEvent,
): { viewers: string[]; activity: ActivityEntry[] } {
  if (event.type === 'presence.updated') {
    return { ...state, viewers: [...(event.payload as string[])].sort() };
  }
  if (event.type === 'activity.logged') {
    return { ...state, activity: [...state.activity, event.payload as ActivityEntry] };
  }
  return state;
}
