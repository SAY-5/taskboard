import { useSortable } from '@dnd-kit/sortable';
import { CSS } from '@dnd-kit/utilities';
import type { Card } from '../lib/types';

export function CardItem({ card }: { card: Card }) {
  const { attributes, listeners, setNodeRef, transform, transition, isDragging } = useSortable({
    id: card.id,
  });

  const style = {
    transform: CSS.Transform.toString(transform),
    transition,
    opacity: isDragging ? 0.4 : 1,
  };

  return (
    <article
      ref={setNodeRef}
      style={style}
      className="card"
      {...attributes}
      {...listeners}
      data-testid={`card-${card.id}`}
    >
      <h4>{card.title}</h4>
      {card.description ? <p>{card.description}</p> : null}
    </article>
  );
}
