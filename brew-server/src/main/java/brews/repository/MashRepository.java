package brews.repository;

import brews.domain.Mash;
import brews.domain.Recipe;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Mash entities.
 */
@Repository
public interface MashRepository extends JpaRepository<Mash, Long> {

    /**
     * Finds a list of mashes associated with a specific recipe.
     *
     * @param recipe The recipe for which to find mashes
     * @return A list of mashes associated with the given recipe
     */
    List<Mash> findMashesByRecipe(@NotNull Recipe recipe);
}
