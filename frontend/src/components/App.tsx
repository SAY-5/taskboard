import {
  DndContext,
  PointerSensor,
  useSensor,
  useSensors,
  type DragEndEvent,
} from '@dnd-kit/core';
import { useCallback, useEffect, useMemo, useState } from 'react';
import * as api from '../lib/api';
import { applyMove, columnOf } from '../lib/boardState';
import { reduceFeed, describe, type ActivityEntry } from '../lib/activity';
import { connectBoard } from '../lib/ws';
import type { Board, Card, CardMovePayload } from '../lib/types';
import { ColumnView } from './ColumnView';

export function App() {
  const [board, setBoard] = useState<Board | null>(null);
  const [cards, setCards] = useState<Map<string, Card>>(new Map());
  const [feed, setFeed] = useState<{ viewers: string[]; activity: ActivityEntry[] }>({
    viewers: [],
    activity: [],
  });
  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 4 } }));

  const loadBoard = useCallback(async (b: Board) => {
    setBoard(b);
    const list = await api.listCards(b.id);
    setCards(new Map(list.map((c) => [c.id, c])));
  }, []);

  useEffect(() => {
    void api.createBoard('My Board').then(loadBoard);
  }, [loadBoard]);

  const actor = useMemo(() => `user-${Math.random().toString(36).slice(2, 6)}`, []);
  const boardId = board?.id;
  useEffect(() => {
    if (!boardId) return;
    return connectBoard(boardId, actor, (event) => {
      if (event.type === 'card.moved') {
        const move = event.payload as CardMovePayload;
        setBoard((prev) =>
          prev ? applyMove(prev, move.cardId, move.targetColumnId, move.targetIndex) : prev,
        );
      } else if (event.type === 'card.created') {
        const card = event.payload as Card;
        setCards((prev) => new Map(prev).set(card.id, card));
        setBoard((prev) => (prev ? { ...prev } : prev));
      } else if (event.type === 'presence.updated' || event.type === 'activity.logged') {
        setFeed((prev) => reduceFeed(prev, event));
      }
    });
  }, [boardId, actor]);

  const onAddCard = useCallback(
    async (columnId: string, title: string) => {
      if (!board) return;
      const card = await api.addCard(board.id, columnId, title, actor);
      setCards((prev) => new Map(prev).set(card.id, card));
      const refreshed = await api.getBoard(board.id);
      setBoard(refreshed);
    },
    [board, actor],
  );

  const onDragEnd = useCallback(
    async (event: DragEndEvent) => {
      if (!board) return;
      const cardId = String(event.active.id);
      const over = event.over;
      if (!over) return;

      const targetColumn = columnOf(board, String(over.id)) ?? String(over.id);
      const column = board.columns.find((c) => c.id === targetColumn);
      if (!column) return;
      const overIndex = column.cardOrder.indexOf(String(over.id));
      const targetIndex = overIndex >= 0 ? overIndex : column.cardOrder.length;

      setBoard((prev) => (prev ? applyMove(prev, cardId, targetColumn, targetIndex) : prev));
      const saved = await api.moveCard(board.id, cardId, targetColumn, targetIndex, actor);
      setBoard(saved);
    },
    [board, actor],
  );

  const cardsView = useMemo(() => cards, [cards]);

  if (!board) {
    return <main className="loading">Loading board...</main>;
  }

  return (
    <main className="app">
      <header className="app-header">
        <h1>{board.name}</h1>
        <div className="presence" data-testid="presence">
          {feed.viewers.length > 0 ? `Viewing: ${feed.viewers.join(', ')}` : 'No other viewers'}
        </div>
      </header>
      <div className="layout">
        <DndContext sensors={sensors} onDragEnd={onDragEnd}>
          <div className="board">
            {board.columns.map((column) => (
              <ColumnView
                key={column.id}
                column={column}
                cards={cardsView}
                onAddCard={onAddCard}
              />
            ))}
          </div>
        </DndContext>
        <aside className="activity" data-testid="activity">
          <h2>Activity</h2>
          <ul>
            {feed.activity
              .slice()
              .reverse()
              .map((entry) => (
                <li key={entry.id}>{describe(entry)}</li>
              ))}
          </ul>
        </aside>
      </div>
    </main>
  );
}
