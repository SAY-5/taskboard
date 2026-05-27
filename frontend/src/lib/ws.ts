import { Client, type IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { BoardEvent } from './types';

/** Opens a STOMP-over-SockJS connection and forwards board events to the handler. */
export function connectBoard(
  boardId: string,
  actor: string,
  onEvent: (event: BoardEvent) => void,
): () => void {
  const client = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    reconnectDelay: 2000,
    onConnect: () => {
      client.subscribe(`/topic/boards/${boardId}`, (message: IMessage) => {
        onEvent(JSON.parse(message.body) as BoardEvent);
      }, { actor });
    },
  });
  client.activate();
  return () => {
    void client.deactivate();
  };
}
