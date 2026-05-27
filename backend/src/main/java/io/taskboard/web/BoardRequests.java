package io.taskboard.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;

/** Request payloads for the board and card REST API. */
public final class BoardRequests {

  private BoardRequests() {}

  public record CreateBoard(@NotBlank @Size(max = 200) String name) {}

  public record CreateColumn(@NotBlank @Size(max = 120) String name) {}

  public record CreateCard(
      @NotBlank String columnId, @NotBlank @Size(max = 300) String title, String description) {}

  public record UpdateCard(
      @Size(max = 300) String title,
      String description,
      Map<String, Object> fields,
      Long version) {}

  public record MoveCard(@NotBlank String targetColumnId, int targetIndex, Long seq) {}
}
