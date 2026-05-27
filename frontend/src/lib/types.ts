export interface Column {
  id: string;
  name: string;
  cardOrder: string[];
}

export interface Board {
  id: string;
  name: string;
  columns: Column[];
  version: number;
}

export interface Card {
  id: string;
  boardId: string;
  columnId: string;
  title: string;
  description: string | null;
  fields: Record<string, unknown>;
  seq: number;
  version: number;
}

export interface BoardEvent {
  type: string;
  boardId: string;
  payload: unknown;
  at: string;
}

export interface CardMovePayload {
  cardId: string;
  targetColumnId: string;
  targetIndex: number;
}
