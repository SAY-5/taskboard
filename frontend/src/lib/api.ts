import type { Board, Card } from './types';

const base = '/api/boards';

async function json<T>(res: Response): Promise<T> {
  if (!res.ok) {
    throw new Error(`request failed: ${res.status}`);
  }
  return res.json() as Promise<T>;
}

export async function createBoard(name: string): Promise<Board> {
  return json(
    await fetch(base, {
      method: 'POST',
      headers: { 'content-type': 'application/json' },
      body: JSON.stringify({ name }),
    }),
  );
}

export async function getBoard(boardId: string): Promise<Board> {
  return json(await fetch(`${base}/${boardId}`));
}

export async function listCards(boardId: string): Promise<Card[]> {
  return json(await fetch(`${base}/${boardId}/cards`));
}

export async function addCard(
  boardId: string,
  columnId: string,
  title: string,
  actor: string,
): Promise<Card> {
  return json(
    await fetch(`${base}/${boardId}/cards`, {
      method: 'POST',
      headers: { 'content-type': 'application/json', 'X-Actor': actor },
      body: JSON.stringify({ columnId, title }),
    }),
  );
}

export async function moveCard(
  boardId: string,
  cardId: string,
  targetColumnId: string,
  targetIndex: number,
  actor: string,
): Promise<Board> {
  return json(
    await fetch(`${base}/${boardId}/cards/${cardId}/move`, {
      method: 'POST',
      headers: { 'content-type': 'application/json', 'X-Actor': actor },
      body: JSON.stringify({ targetColumnId, targetIndex }),
    }),
  );
}
