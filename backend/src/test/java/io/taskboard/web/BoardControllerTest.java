package io.taskboard.web;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.domain.Column;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = BoardController.class)
class BoardControllerTest {

  @Autowired private MockMvc mvc;

  @MockBean private BoardService service;

  @MockBean private io.taskboard.domain.ActivityService activityService;

  @Test
  void createBoardReturns201() throws Exception {
    Board board = new Board("Sprint 1");
    board.setId("b1");
    when(service.createBoard("Sprint 1")).thenReturn(board);

    mvc.perform(
            post("/api/boards").contentType("application/json").content("{\"name\":\"Sprint 1\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("b1"));
  }

  @Test
  void createBoardRejectsBlankName() throws Exception {
    mvc.perform(post("/api/boards").contentType("application/json").content("{\"name\":\"\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void unknownBoardReturns404() throws Exception {
    when(service.getBoard(eq("missing")))
        .thenThrow(new NoSuchElementException("board not found: missing"));

    mvc.perform(get("/api/boards/missing")).andExpect(status().isNotFound());
  }

  @Test
  void moveCardDelegatesToService() throws Exception {
    when(service.moveCard("b1", "c1", "done", 0, "anonymous")).thenReturn(new Board("x"));

    mvc.perform(
            post("/api/boards/b1/cards/c1/move")
                .contentType("application/json")
                .content("{\"targetColumnId\":\"done\",\"targetIndex\":0}"))
        .andExpect(status().isOk());
  }

  @Test
  void addColumnReturns201() throws Exception {
    when(service.addColumn("b1", "Review")).thenReturn(new Column("col", "Review"));

    mvc.perform(
            post("/api/boards/b1/columns")
                .contentType("application/json")
                .content("{\"name\":\"Review\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Review"));
  }

  @Test
  void addCardReturns201() throws Exception {
    Card card = new Card("b1", "col", "Task");
    card.setId("c9");
    when(service.createCard("b1", "col", "Task", "desc", "anonymous")).thenReturn(card);

    mvc.perform(
            post("/api/boards/b1/cards")
                .contentType("application/json")
                .content("{\"columnId\":\"col\",\"title\":\"Task\",\"description\":\"desc\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value("c9"));
  }

  @Test
  void updateCardReturnsUpdatedCard() throws Exception {
    Card card = new Card("b1", "col", "New title");
    card.setId("c9");
    when(service.updateCard("c9", "New title", null, 0L, "anonymous")).thenReturn(card);

    mvc.perform(
            put("/api/boards/cards/c9")
                .contentType("application/json")
                .content("{\"title\":\"New title\",\"version\":0}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("New title"));
  }

  @Test
  void listCardsReturnsArray() throws Exception {
    Card card = new Card("b1", "col", "Task");
    card.setId("c9");
    when(service.cardsForBoard("b1")).thenReturn(java.util.List.of(card));

    mvc.perform(get("/api/boards/b1/cards"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("c9"));
  }
}
