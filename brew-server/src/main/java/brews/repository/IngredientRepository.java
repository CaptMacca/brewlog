package brews.repository;

import brews.domain.Ingredient;
import brews.domain.Recipe;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Ingredient entities.
 */
@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    /**
     * Finds a list of ingredients associated with a specific recipe.
     *
     * @param recipe The recipe for which to find ingredients
     * @return A list of ingredients associated with the given recipe
     */
    List<Ingredient> findIngredientsByRecipe(@NotNull Recipe recipe);
}
