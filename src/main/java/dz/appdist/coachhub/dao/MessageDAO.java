package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.Message;

/**
 * Interface for Message DAO operations.
 */
public interface MessageDAO {
    Message findById(int id);
    List<Message> findByLinkId(int linkId);
    List<Message> findByLinkIdAfter(int linkId, int afterId);
    Message findUnreadByLinkId(int linkId);
    List<Message> findAll();
    void save(Message message);
    void update(Message message);
    void delete(int id);
}