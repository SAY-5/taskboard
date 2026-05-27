package io.taskboard;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.taskboard.domain.BoardService;
import io.taskboard.ws.BoardEvent;
import org.junit.jupiter.api.Test;

/**
 * Contract checks for the event payloads clients receive over the WebSocket. The frontend depends
 * on these field names and the move payload shape, so they are pinned here.
 */
class BoardEventContractTest {

  private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

  @Test
  void boardEventSerializesWithExpectedFields() throws Exception {
    BoardEvent event = BoardEvent.of("card.created", "b1", "payload");

    JsonNode node = mapper.readTree(mapper.writeValueAsString(event));

    assertThat(node.has("type")).isTrue();
    assertThat(node.has("boardId")).isTrue();
    assertThat(node.has("payload")).isTrue();
    assertThat(node.has("at")).isTrue();
    assertThat(node.get("type").asText()).isEqualTo("card.created");
    assertThat(node.get("boardId").asText()).isEqualTo("b1");
  }

  @Test
  void cardMovePayloadCarriesCardAndTarget() throws Exception {
    BoardService.CardMove move = new BoardService.CardMove("c1", "done", 2);

    JsonNode node = mapper.readTree(mapper.writeValueAsString(move));

    assertThat(node.get("cardId").asText()).isEqualTo("c1");
    assertThat(node.get("targetColumnId").asText()).isEqualTo("done");
    assertThat(node.get("targetIndex").asInt()).isEqualTo(2);
  }
}
