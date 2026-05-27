package io.taskboard.repo;

import io.taskboard.domain.Activity;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ActivityRepository extends MongoRepository<Activity, String> {

  List<Activity> findByBoardIdOrderByAtAsc(String boardId);
}
