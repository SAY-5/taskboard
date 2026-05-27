package io.taskboard.web;

import io.taskboard.domain.Board;
import io.taskboard.domain.BoardService;
import io.taskboard.domain.Card;
import io.taskboard.domain.Column;
import io.taskboard.web.BoardRequests.CreateBoard;
import io.taskboard.web.BoardRequests.CreateCard;
import io.taskboard.web.BoardRequests.CreateColumn;
import io.taskboard.web.BoardRequests.MoveCard;
import io.taskboard.web.BoardRequests.UpdateCard;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boards")
class BoardController {

  private final BoardService service;

  BoardController(BoardService service) {
    this.service = service;
  }

  @PostMapping
  ResponseEntity<Board> create(@Valid @RequestBody CreateBoard request) {
    Board board = service.createBoard(request.name());
    return ResponseEntity.status(HttpStatus.CREATED).body(board);
  }

  @GetMapping("/{boardId}")
  Board get(@PathVariable String boardId) {
    return service.getBoard(boardId);
  }

  @GetMapping("/{boardId}/cards")
  List<Card> cards(@PathVariable String boardId) {
    return service.cardsForBoard(boardId);
  }

  @PostMapping("/{boardId}/columns")
  ResponseEntity<Column> addColumn(
      @PathVariable String boardId, @Valid @RequestBody CreateColumn request) {
    Column column = service.addColumn(boardId, request.name());
    return ResponseEntity.status(HttpStatus.CREATED).body(column);
  }

  @PostMapping("/{boardId}/cards")
  ResponseEntity<Card> addCard(
      @PathVariable String boardId, @Valid @RequestBody CreateCard request) {
    Card card =
        service.createCard(boardId, request.columnId(), request.title(), request.description());
    return ResponseEntity.status(HttpStatus.CREATED).body(card);
  }

  @PutMapping("/cards/{cardId}")
  Card updateCard(@PathVariable String cardId, @Valid @RequestBody UpdateCard request) {
    return service.updateCard(cardId, request.title(), request.description(), request.version());
  }

  @PostMapping("/{boardId}/cards/{cardId}/move")
  Board moveCard(
      @PathVariable String boardId,
      @PathVariable String cardId,
      @Valid @RequestBody MoveCard request) {
    return service.moveCard(boardId, cardId, request.targetColumnId(), request.targetIndex());
  }
}
