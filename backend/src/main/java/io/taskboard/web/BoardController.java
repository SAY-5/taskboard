package io.taskboard.web;

import io.taskboard.domain.Activity;
import io.taskboard.domain.ActivityService;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boards")
class BoardController {

  private final BoardService service;
  private final ActivityService activityService;

  BoardController(BoardService service, ActivityService activityService) {
    this.service = service;
    this.activityService = activityService;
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
      @PathVariable String boardId,
      @Valid @RequestBody CreateCard request,
      @RequestHeader(value = "X-Actor", defaultValue = "anonymous") String actor) {
    Card card =
        service.createCard(
            boardId, request.columnId(), request.title(), request.description(), actor);
    return ResponseEntity.status(HttpStatus.CREATED).body(card);
  }

  @PutMapping("/cards/{cardId}")
  Card updateCard(
      @PathVariable String cardId,
      @Valid @RequestBody UpdateCard request,
      @RequestHeader(value = "X-Actor", defaultValue = "anonymous") String actor) {
    return service.updateCard(
        cardId, request.title(), request.description(), request.version(), actor);
  }

  @PostMapping("/{boardId}/cards/{cardId}/move")
  Board moveCard(
      @PathVariable String boardId,
      @PathVariable String cardId,
      @Valid @RequestBody MoveCard request,
      @RequestHeader(value = "X-Actor", defaultValue = "anonymous") String actor) {
    return service.moveCard(
        boardId, cardId, request.targetColumnId(), request.targetIndex(), actor);
  }

  @GetMapping("/{boardId}/activity")
  List<Activity> activity(@PathVariable String boardId) {
    return activityService.feed(boardId);
  }
}
