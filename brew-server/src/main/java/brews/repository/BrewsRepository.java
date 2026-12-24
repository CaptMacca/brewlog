package brews.repository;

import brews.domain.Brew;
import brews.domain.Recipe;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Brew entities.
 */
@Repository
public interface BrewsRepository extends JpaRepository<Brew, Long> {

    /**
     * Finds all brews associated with a specific recipe.
     *
     * @param recipe the recipe to search by
     * @return a list of brews associated with the recipe
     */
    List<Brew> findBrewsByRecipe(@NotNull Recipe recipe);

    /**
     * Finds all brews associated with a specific user by username.
     *
     * @param username the username of the user
     * @return a list of brews associated with the user
     */
    List<Brew> findBrewsByUserUsername(@NotNull String username);

    /**
     * Finds the top 5 brews associated with a specific user by username, ordered by brew date in descending order.
     *
     * @param username the username of the user
     * @return a list of the top 5 brews associated with the user
     */
    List<Brew> findTop5BrewsByUserUsernameOrderByBrewDateDesc(@NotNull String username);
}
