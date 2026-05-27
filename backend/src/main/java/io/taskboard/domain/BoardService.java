package io.taskboard.domain;

import io.taskboard.repo.BoardRepository;
import io.taskboard.repo.CardRepository;
import io.taskboard.ws.BoardBroadcaster;
import io.taskboard.ws.BoardEvent;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

/** Board and card operations, persisting to MongoDB and broadcasting changes to clients. */
@Service
public class BoardService {

  private static final int MAX_MOVE_ATTEMPTS = 8;

  private final BoardRepository boards;
  private final CardRepository cards;
  private final BoardBroadcaster broadcaster;
  private final ActivityService activity;

  public BoardService(
      BoardRepository boards,
      CardRepository cards,
      BoardBroadcaster broadcaster,
      ActivityService activity) {
    this.boards = boards;
    this.cards = cards;
    this.broadcaster = broadcaster;
    this.activity = activity;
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

  public Card createCard(
      String boardId, String columnId, String title, String description, String actor) {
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
    activity.record(boardId, actor, "card.created", saved.getId(), title);
    return saved;
  }

  public Card updateCard(
      String cardId, String title, String description, Long expectedVersion, String actor) {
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
    activity.record(card.getBoardId(), actor, "card.updated", cardId, saved.getTitle());
    return saved;
  }

  /**
   * Moves a card within a board. Updates both the board's column ordering and the card's own
   * columnId so the two never disagree, then broadcasts the move.
   *
   * <p>Two clients can move the same card at the same time. Each attempt reads the board, applies
   * the move in memory, and saves under the board's optimistic {@code @Version}. Only one save can
   * win for a given version; the other gets an {@link OptimisticLockingFailureException}, re-reads
   * the now-updated board, and rebases its move on top. The card's monotonic {@code seq} is the
   * tie-break: the accepted move with the higher seq decides the final column. Because every
   * attempt goes through {@link BoardOps#moveCard}, the card is never left in two columns and is
   * never lost, so the final state is a single consistent placement.
   */
  public Board moveCard(
      String boardId, String cardId, String targetColumnId, int targetIndex, String actor) {
    OptimisticLockingFailureException last = null;
    for (int attempt = 0; attempt < MAX_MOVE_ATTEMPTS; attempt++) {
      Board board = getBoard(boardId);
      Card card = cards.findById(cardId).orElseThrow(() -> notFound("card", cardId));

      BoardOps.moveCard(board, cardId, targetColumnId, targetIndex);
      card.setColumnId(targetColumnId);
      card.setSeq(card.getSeq() + 1);
      try {
        Board saved = boards.save(board);
        cards.save(card);
        broadcaster.broadcast(
            BoardEvent.of(
                "card.moved", boardId, new CardMove(cardId, targetColumnId, targetIndex)));
        activity.record(boardId, actor, "card.moved", cardId, targetColumnId);
        return saved;
      } catch (OptimisticLockingFailureException ex) {
        last = ex;
      }
    }
    throw new ConcurrentMoveException(cardId, last);
  }

  private static NoSuchElementException notFound(String kind, String id) {
    return new NoSuchElementException(kind + " not found: " + id);
  }

  /** Broadcast payload for a card move. */
  public record CardMove(String cardId, String targetColumnId, int targetIndex) {}
}
