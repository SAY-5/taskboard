package io.taskboard.domain;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * A task card stored as a flexible MongoDB document. Besides the fixed title and description, an
 * open {@code fields} map lets a card carry arbitrary attributes (labels, estimates, assignees)
 * without a schema migration. The {@code version} field backs optimistic concurrency control for
 * concurrent edits, and {@code seq} provides a monotonic stamp used by move conflict resolution.
 */
@Document(collection = "cards")
public class Card {

  @Id private String id;

  private String boardId;
  private String columnId;
  private String title;
  private String description;

  private Map<String, Object> fields = new HashMap<>();

  /**
   * Monotonic per-card sequence bumped on every accepted mutation. Used to order conflicting moves.
   */
  private long seq;

  @Version private Long version;

  private Instant updatedAt = Instant.now();

  public Card() {}

  public Card(String boardId, String columnId, String title) {
    this.boardId = boardId;
    this.columnId = columnId;
    this.title = title;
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

  public String getColumnId() {
    return columnId;
  }

  public void setColumnId(String columnId) {
    this.columnId = columnId;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public Map<String, Object> getFields() {
    return fields;
  }

  public void setFields(Map<String, Object> fields) {
    this.fields = fields;
  }

  public long getSeq() {
    return seq;
  }

  public void setSeq(long seq) {
    this.seq = seq;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }
}
