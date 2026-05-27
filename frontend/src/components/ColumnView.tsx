import { SortableContext, verticalListSortingStrategy } from '@dnd-kit/sortable';
import { useDroppable } from '@dnd-kit/core';
import { useState } from 'react';
import type { Card, Column } from '../lib/types';
import { CardItem } from './CardItem';

interface Props {
  column: Column;
  cards: Map<string, Card>;
  onAddCard: (columnId: string, title: string) => void;
}

export function ColumnView({ column, cards, onAddCard }: Props) {
  const { setNodeRef } = useDroppable({ id: column.id });
  const [draft, setDraft] = useState('');

  const submit = () => {
    const title = draft.trim();
    if (title) {
      onAddCard(column.id, title);
      setDraft('');
    }
  };

  return (
    <section className="column" data-testid={`column-${column.id}`}>
      <header className="column-header">
        <h3>{column.name}</h3>
        <span className="count">{column.cardOrder.length}</span>
      </header>
      <div ref={setNodeRef} className="card-list">
        <SortableContext items={column.cardOrder} strategy={verticalListSortingStrategy}>
          {column.cardOrder
            .map((id) => cards.get(id))
            .filter((c): c is Card => Boolean(c))
            .map((card) => (
              <CardItem key={card.id} card={card} />
            ))}
        </SortableContext>
      </div>
      <div className="add-card">
        <input
          value={draft}
          placeholder="Add a card"
          onChange={(e) => setDraft(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter') submit();
          }}
        />
        <button onClick={submit}>Add</button>
      </div>
    </section>
  );
}
