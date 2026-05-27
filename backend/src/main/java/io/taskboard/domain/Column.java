package io.taskboard.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * A column embedded inside a {@link Board} document. The {@code cardOrder} list is the single
 * source of truth for which cards belong to this column and in what order.
 */
public class Column {

  private String id;
  private String name;
  private List<String> cardOrder = new ArrayList<>();

  public Column() {}

  public Column(String id, String name) {
    this.id = id;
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

  public List<String> getCardOrder() {
    return cardOrder;
  }

  public void setCardOrder(List<String> cardOrder) {
    this.cardOrder = cardOrder;
  }
}
