package edu.your.repository;

import edu.your.model.Message;
import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message create(Message message) throws Exception;
    Optional<Message> findById(String id) throws Exception;
    List<Message> findAll() throws Exception;
    Message update(Message message) throws Exception;
    boolean delete(String id) throws Exception;
}
