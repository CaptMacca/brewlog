package brews.services;

import brews.domain.Recipe;

import java.util.List;

/**
 * Service interface for importing recipes.
 */
public interface ImportRecipeService {

    /**
     * Imports a list of recipes for a specific user.
     *
     * @param recipes  The list of Recipe entities to import
     * @param username The username of the user for whom the recipes are being imported
     * @return A list of imported Recipe entities
     */
    List<Recipe> importRecipes(List<Recipe> recipes, String username);
}

