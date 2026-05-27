package io.taskboard.repo;

import io.taskboard.domain.Card;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CardRepository extends MongoRepository<Card, String> {

  List<Card> findByBoardId(String boardId);
}
