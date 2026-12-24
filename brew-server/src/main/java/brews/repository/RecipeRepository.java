package brews.repository;

import brews.domain.Recipe;
import brews.domain.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Recipe entities.
 */
@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    /**
     * Finds a recipe by its name and associated user.
     *
     * @param name The name of the recipe
     * @param user The user associated with the recipe
     * @return An Optional containing the found Recipe, or empty if not found
     */
    Optional<Recipe> findRecipeByNameAndUser(@NotNull String name, User user);

    /**
     * Finds all recipes associated with a specific user by username.
     *
     * @param username The username of the user
     * @return A list of recipes associated with the user
     */
    List<Recipe> findRecipesByUserUsername(@NotNull String username);

    /**
     * Finds the top 5 rated recipes associated with a specific user by username, ordered by name in descending order.
     *
     * @param username The username of the user
     * @return A list of the top 5 rated recipes associated with the user
     */
    List<Recipe> findTop5RatedByUserUsernameOrderByNameDesc(@NotNull String username);
}
