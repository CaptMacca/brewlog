package brews.services;

import brews.domain.Recipe;
import brews.domain.User;

import java.util.List;

public interface RecipeService {

    List<Recipe> getAllRecipes();

    List<Recipe> getAllRecipesForUser(String username);

    List<Recipe> getTop5RatedRecipesForUser(String username);

    String getNotesForRecipe(Long id);

    Recipe getRecipeById(Long id);

    Recipe updateRecipe(Long id, Recipe recipe, User user);

    Recipe updateRating(Long id, Short rating);

    void deleteRecipe(Long id);

}
