package brews.repository;

import brews.domain.Role;
import brews.domain.RoleName;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing Role entities.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Finds a role by its name.
     *
     * @param roleName The name of the role to find
     * @return An Optional containing the found Role, or empty if not found
     */
    Optional<Role> findByRoleName(@NotNull RoleName roleName);
}