package io.taskboard.bench;

import io.taskboard.domain.BoardService;
import io.taskboard.ws.BoardEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Measures the broadcast fan-out path: delivering one card-move event to N subscriber queues, the
 * work the server does each time a client moves a card. Tagged {@code bench} so it only runs when
 * explicitly selected. Writes the measured throughput to {@code bench/fanout-result.txt} for the
 * regression gate to read.
 */
@Tag("bench")
class FanoutBenchmark {

  private static final int SUBSCRIBERS = 500;
  private static final int MOVES = 20_000;
  private static final int WARMUP = 5_000;

  @Test
  void measureFanout() throws IOException {
    List<ConcurrentLinkedQueue<BoardEvent>> subscribers = new ArrayList<>();
    for (int i = 0; i < SUBSCRIBERS; i++) {
      subscribers.add(new ConcurrentLinkedQueue<>());
    }

    for (int i = 0; i < WARMUP; i++) {
      fanout(subscribers, move(i));
    }
    for (ConcurrentLinkedQueue<BoardEvent> q : subscribers) {
      q.clear();
    }

    long start = System.nanoTime();
    for (int i = 0; i < MOVES; i++) {
      fanout(subscribers, move(i));
    }
    long elapsedNanos = System.nanoTime() - start;

    double seconds = elapsedNanos / 1_000_000_000.0;
    double movesPerSec = MOVES / seconds;
    double deliveriesPerSec = (double) MOVES * SUBSCRIBERS / seconds;

    String report =
        String.format(
            Locale.ROOT,
            "subscribers=%d moves=%d moves_per_sec=%.0f deliveries_per_sec=%.0f%n",
            SUBSCRIBERS,
            MOVES,
            movesPerSec,
            deliveriesPerSec);
    System.out.print(report);

    Path out = Path.of("..", "bench", "fanout-result.txt");
    Files.createDirectories(out.getParent());
    Files.writeString(out, report);
  }

  private static void fanout(
      List<ConcurrentLinkedQueue<BoardEvent>> subscribers, BoardEvent event) {
    for (ConcurrentLinkedQueue<BoardEvent> queue : subscribers) {
      queue.add(event);
    }
  }

  private static BoardEvent move(int i) {
    return BoardEvent.of("card.moved", "b1", new BoardService.CardMove("c" + i, "done", i % 5));
  }
}
