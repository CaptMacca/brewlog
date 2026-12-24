package brews.repository;

import brews.domain.User;
import brews.services.impl.BrewServiceImpl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);

    default User getUserByUsername(String username) {
        return
          findByUsername(username)
            .orElseThrow(
              () -> new UsernameNotFoundException("User Not Found with -> username or email : " + username)
            );
    }
}