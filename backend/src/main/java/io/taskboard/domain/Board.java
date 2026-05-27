package io.taskboard.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * A Kanban board stored as a single MongoDB document. The column layout and per-column card
 * ordering are nested inside the document so that the visual structure of the board can be read
 * with one query. Card content itself lives in a separate {@code cards} collection.
 */
@Document(collection = "boards")
public class Board {

  @Id private String id;

  private String name;

  private List<Column> columns = new ArrayList<>();

  @Version private Long version;

  private Instant createdAt = Instant.now();

  public Board() {}

  public Board(String name) {
    this.name = name;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<Column> getColumns() {
    return columns;
  }

  public void setColumns(List<Column> columns) {
    this.columns = columns;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  /** Returns the column with the given id, or null when absent. */
  public Column column(String columnId) {
    return columns.stream().filter(c -> c.getId().equals(columnId)).findFirst().orElse(null);
  }

  /** Returns the column that currently lists the given card, or null when the card is unplaced. */
  public Column columnContaining(String cardId) {
    return columns.stream().filter(c -> c.getCardOrder().contains(cardId)).findFirst().orElse(null);
  }
}
