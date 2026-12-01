package ma.dentinos.repository.api;

import ma.dentinos.domain.entities.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByLogin(String login);
    List<User> findAll();
    User save(User user);
    boolean deleteById(long id);
}
