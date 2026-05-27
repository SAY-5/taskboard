package io.taskboard.domain;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * One entry in a board's activity feed: who did what and when. Stored as its own document so the
 * feed can grow without bounding the board document, and read back in chronological order.
 */
@Document(collection = "activities")
public class Activity {

  @Id private String id;

  private String boardId;
  private String actor;
  private String action;
  private String cardId;
  private String detail;
  private Instant at = Instant.now();

  public Activity() {}

  public Activity(String boardId, String actor, String action, String cardId, String detail) {
    this.boardId = boardId;
    this.actor = actor;
    this.action = action;
    this.cardId = cardId;
    this.detail = detail;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getBoardId() {
    return boardId;
  }

  public void setBoardId(String boardId) {
    this.boardId = boardId;
  }

  public String getActor() {
    return actor;
  }

  public void setActor(String actor) {
    this.actor = actor;
  }

  public String getAction() {
    return action;
  }

  public void setAction(String action) {
    this.action = action;
  }

  public String getCardId() {
    return cardId;
  }

  public void setCardId(String cardId) {
    this.cardId = cardId;
  }

  public String getDetail() {
    return detail;
  }

  public void setDetail(String detail) {
    this.detail = detail;
  }

  public Instant getAt() {
    return at;
  }

  public void setAt(Instant at) {
    this.at = at;
  }
}
