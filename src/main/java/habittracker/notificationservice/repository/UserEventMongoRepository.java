package habittracker.notificationservice.repository;

import habittracker.notificationservice.model.UserEventEntity;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserEventMongoRepository extends MongoRepository<UserEventEntity, ObjectId> {
}
