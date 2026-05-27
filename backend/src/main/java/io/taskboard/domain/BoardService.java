package io.taskboard.domain;

import io.taskboard.repo.BoardRepository;
import io.taskboard.repo.CardRepository;
import io.taskboard.ws.BoardBroadcaster;
import io.taskboard.ws.BoardEvent;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Board and card operations, persisting to MongoDB and broadcasting changes to clients. */
@Service
public class BoardService {

  private final BoardRepository boards;
  private final CardRepository cards;
  private final BoardBroadcaster broadcaster;

  public BoardService(BoardRepository boards, CardRepository cards, BoardBroadcaster broadcaster) {
    this.boards = boards;
    this.cards = cards;
    this.broadcaster = broadcaster;
  }

  public Board createBoard(String name) {
    Board board = new Board(name);
    Column todo = new Column(UUID.randomUUID().toString(), "To Do");
    Column doing = new Column(UUID.randomUUID().toString(), "In Progress");
    Column done = new Column(UUID.randomUUID().toString(), "Done");
    board.setColumns(List.of(todo, doing, done));
    Board saved = boards.save(board);
    broadcaster.broadcast(BoardEvent.of("board.created", saved.getId(), saved));
    return saved;
  }

  public Board getBoard(String boardId) {
    return boards.findById(boardId).orElseThrow(() -> notFound("board", boardId));
  }

  public List<Card> cardsForBoard(String boardId) {
    return cards.findByBoardId(boardId);
  }

  public Column addColumn(String boardId, String name) {
    Board board = getBoard(boardId);
    Column column = new Column(UUID.randomUUID().toString(), name);
    board.getColumns().add(column);
    boards.save(board);
    broadcaster.broadcast(BoardEvent.of("column.created", boardId, column));
    return column;
  }

  public Card createCard(String boardId, String columnId, String title, String description) {
    Board board = getBoard(boardId);
    Column column = board.column(columnId);
    if (column == null) {
      throw notFound("column", columnId);
    }
    Card card = new Card(boardId, columnId, title);
    card.setDescription(description);
    Card saved = cards.save(card);
    column.getCardOrder().add(saved.getId());
    boards.save(board);
    broadcaster.broadcast(BoardEvent.of("card.created", boardId, saved));
    return saved;
  }

  public Card updateCard(String cardId, String title, String description, Long expectedVersion) {
    Card card = cards.findById(cardId).orElseThrow(() -> notFound("card", cardId));
    if (expectedVersion != null && !expectedVersion.equals(card.getVersion())) {
      throw new StaleEditException(cardId, expectedVersion, card.getVersion());
    }
    if (title != null) {
      card.setTitle(title);
    }
    if (description != null) {
      card.setDescription(description);
    }
    card.setSeq(card.getSeq() + 1);
    Card saved = cards.save(card);
    broadcaster.broadcast(BoardEvent.of("card.updated", card.getBoardId(), saved));
    return saved;
  }

  /**
   * Moves a card within a board. Updates both the board's column ordering and the card's own
   * columnId so the two never disagree, then broadcasts the move.
   */
  public Board moveCard(String boardId, String cardId, String targetColumnId, int targetIndex) {
    Board board = getBoard(boardId);
    Card card = cards.findById(cardId).orElseThrow(() -> notFound("card", cardId));

    BoardOps.moveCard(board, cardId, targetColumnId, targetIndex);
    card.setColumnId(targetColumnId);
    card.setSeq(card.getSeq() + 1);
    cards.save(card);
    Board saved = boards.save(board);
    broadcaster.broadcast(
        BoardEvent.of("card.moved", boardId, new CardMove(cardId, targetColumnId, targetIndex)));
    return saved;
  }

  private static NoSuchElementException notFound(String kind, String id) {
    return new NoSuchElementException(kind + " not found: " + id);
  }

  /** Broadcast payload for a card move. */
  public record CardMove(String cardId, String targetColumnId, int targetIndex) {}
}
