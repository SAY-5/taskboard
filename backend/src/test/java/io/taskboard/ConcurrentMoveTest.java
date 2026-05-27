package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardOps;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.repo.BoardRepository;
import io.taskboard.repo.CardRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Proves the concurrent-move conflict resolution. Two threads move the same card to different
 * columns at the same time. After both settle, the card must be in exactly one column, the winner's
 * column, with its own columnId matching, and no column may list it twice.
 */
@SpringBootTest
class ConcurrentMoveTest extends MongoTestSupport {

  @Autowired private BoardService service;
  @Autowired private BoardRepository boards;
  @Autowired private CardRepository cards;

  @BeforeEach
  void clean() {
    boards.deleteAll();
    cards.deleteAll();
  }

  @Test
  void twoConcurrentMovesLeaveOneConsistentState() throws Exception {
    Board board = service.createBoard("Sprint 1");
    String todo = board.getColumns().get(0).getId();
    String doing = board.getColumns().get(1).getId();
    String done = board.getColumns().get(2).getId();
    Card card = service.createCard(board.getId(), todo, "Contended", null, "alice");

    CountDownLatch start = new CountDownLatch(1);
    AtomicInteger succeeded = new AtomicInteger();
    ExecutorService pool = Executors.newFixedThreadPool(2);

    Runnable moveToDoing =
        () -> {
          await(start);
          service.moveCard(board.getId(), card.getId(), doing, 0, "alice");
          succeeded.incrementAndGet();
        };
    Runnable moveToDone =
        () -> {
          await(start);
          service.moveCard(board.getId(), card.getId(), done, 0, "bob");
          succeeded.incrementAndGet();
        };

    pool.submit(moveToDoing);
    pool.submit(moveToDone);
    start.countDown();
    pool.shutdown();
    assertThat(pool.awaitTermination(20, TimeUnit.SECONDS)).isTrue();

    assertThat(succeeded.get()).isEqualTo(2);

    Board finalBoard = service.getBoard(board.getId());
    assertThat(BoardOps.noDuplicatePlacements(finalBoard)).isTrue();
    assertThat(BoardOps.totalPlacements(finalBoard)).isEqualTo(1);

    String winningColumn = finalBoard.columnContaining(card.getId()).getId();
    assertThat(winningColumn).isIn(doing, done);
    assertThat(finalBoard.column(todo).getCardOrder()).isEmpty();

    Card reloaded = cards.findById(card.getId()).orElseThrow();
    assertThat(reloaded.getColumnId()).isEqualTo(winningColumn);
    assertThat(reloaded.getSeq()).isGreaterThanOrEqualTo(2);
  }

  @Test
  void manyConcurrentMovesConvergeToSingleColumn() throws Exception {
    Board board = service.createBoard("Sprint 1");
    List<String> columnIds =
        board.getColumns().stream().map(io.taskboard.domain.Column::getId).toList();
    Card card = service.createCard(board.getId(), columnIds.get(0), "Hot", null, "alice");

    int movers = 6;
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService pool = Executors.newFixedThreadPool(movers);
    for (int i = 0; i < movers; i++) {
      String target = columnIds.get(i % columnIds.size());
      pool.submit(
          () -> {
            await(start);
            service.moveCard(board.getId(), card.getId(), target, 0, "mover");
          });
    }
    start.countDown();
    pool.shutdown();
    assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

    Board finalBoard = service.getBoard(board.getId());
    assertThat(BoardOps.totalPlacements(finalBoard)).isEqualTo(1);
    assertThat(BoardOps.noDuplicatePlacements(finalBoard)).isTrue();
    Card reloaded = cards.findById(card.getId()).orElseThrow();
    assertThat(finalBoard.columnContaining(card.getId()).getId()).isEqualTo(reloaded.getColumnId());
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(e);
    }
  }
}
