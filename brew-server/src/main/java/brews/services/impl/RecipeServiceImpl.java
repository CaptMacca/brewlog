package brews.services.impl;

import brews.domain.Brew;
import brews.domain.Ingredient;
import brews.domain.Mash;
import brews.domain.Recipe;
import brews.domain.User;
import brews.repository.BrewsRepository;
import brews.repository.RecipeRepository;
import brews.services.RecipeService;
import brews.services.exceptions.RecipeOwnershipException;
import brews.services.exceptions.RecipeEntityNotFoundException;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Implementation of the RecipeService interface.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final BrewsRepository brewsRepository;

    /**
     * Retrieves all recipes from the repository.
     *
     * @return A list of Recipe entities
     */
    @Override
    @Transactional
    public List<Recipe> getAllRecipes() {
        log.debug("Retrieving all recipes from the database");
        return recipeRepository.findAll();
    }

    /**
     * Retrieves all recipes for a specific user.
     *
     * @param username The username of the user for whom to retrieve recipes
     * @return A list of Recipe entities associated with the user
     */
    @Override
    @Transactional
    public List<Recipe> getAllRecipesForUser(@NotNull String username) {
        log.debug("Retrieve recipes for user: {}", username);
        return recipeRepository.findRecipesByUserUsername(username);
    }

    /**
     * Retrieves the top 5 rated recipes for a specific user.
     *
     * @param username The username of the user for whom to retrieve recipes
     * @return A list of the top 5 rated Recipe entities associated with the user
     */
    @Override
    @Transactional
    public List<Recipe> getTop5RatedRecipesForUser(@NotNull String username) {
        log.debug("Retrieve top 5 rated recipes for user: {}", username);
        return recipeRepository.findTop5RatedByUserUsernameOrderByNameDesc(username);
    }

    /**
     * Retrieves a recipe by its ID.
     *
     * @param id The ID of the recipe to retrieve
     * @return The Recipe entity
     */
    @Override
    @Transactional
    public Recipe getRecipeById(@NotNull Long id) {
        log.debug("Retrieve recipe with id: {}", id);
        return
          recipeRepository.findById(id).orElseThrow(
            RecipeEntityNotFoundException::new
          );
    }

    /**
     * Retrieves the notes for a specific recipe.
     *
     * @param id The ID of the recipe for which to retrieve notes
     * @return The notes for the recipe
     */
    @Override
    @Transactional
    public String getNotesForRecipe(@NotNull Long id) {
        return getRecipeById(id).getNotes();
    }

    /**
     * Creates a new recipe.
     *
     * @param recipe The Recipe entity to create
     * @return The created Recipe entity
     */
    @Override
    @Transactional
    public Recipe updateRecipe(@NotNull Long id, @NotNull Recipe recipe, @NotNull User user) {
        log.debug("Saving recipe: {}", recipe.toString());

        Recipe existingRecipe = getRecipeById(id);
        String username = user == null ? null : user.getUsername();

        if (username == null || existingRecipe.getUser() == null
          || !Objects.equals(existingRecipe.getUser().getUsername(), username)) {
            throw new RecipeOwnershipException("You are not allowed to update this recipe.");
        }

        replaceIngredients(existingRecipe, recipe.getIngredients());
        replaceMashes(existingRecipe, recipe.getMashes());

        BeanUtils.copyProperties(
          recipe, existingRecipe, "id", "user", "versionId", "ingredients", "mashes", "brews");
        return recipeRepository.saveAndFlush(existingRecipe);
    }

    /**
     * Replaces the ingredients of a recipe with a new set of ingredients.
     *
     * @param recipe The Recipe entity whose ingredients are to be replaced
     * @param requestedIngredients The new set of Ingredient entities to associate with the recipe
     */
    private void replaceIngredients(@NotNull Recipe recipe, @NotEmpty Set<Ingredient> requestedIngredients) {
        Set<Ingredient> existingIngredients = recipe.getIngredients();
        Map<Long, Ingredient> existingById = new HashMap<>();

        if (existingIngredients != null) {
            existingIngredients.forEach(ingredient -> {
                if (ingredient.getId() != null) {
                    existingById.put(ingredient.getId(), ingredient);
                }
            });
        }

        List<Ingredient> requestedSnapshot = requestedIngredients == null
          ? List.of()
          : new ArrayList<>(requestedIngredients);

        if (requestedSnapshot.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Recipe ingredients cannot contain null entries.");
        }
        validateChildIds(requestedSnapshot.stream().map(Ingredient::getId).toList(), existingById, "ingredient", recipe.getId());
        requestedSnapshot.stream()
          .filter(ingredient -> ingredient.getId() != null && ingredient.getId() > 0)
          .forEach(ingredient -> {
              Ingredient existing = existingById.get(ingredient.getId());
              if (!ingredient.getClass().isInstance(existing)) {
                  throw new IllegalArgumentException(
                    String.format("Ingredient %d has a different type than the stored ingredient.", ingredient.getId()));
              }
          });

        Set<Ingredient> managedIngredients = existingIngredients;
        if (managedIngredients == null) {
            managedIngredients = new HashSet<>();
            recipe.setIngredients(managedIngredients);
        }
        managedIngredients.clear();
        for (Ingredient requested : requestedSnapshot) {
            Ingredient ingredient;
            if (requested.getId() == null || requested.getId() <= 0) {
                requested.setId(null);
                requested.setVersionId(null);
                ingredient = requested;
            } else {
                ingredient = existingById.get(requested.getId());
                BeanUtils.copyProperties(requested, ingredient, "id", "recipe", "versionId");
            }
            ingredient.setRecipe(recipe);
            managedIngredients.add(ingredient);
        }
    }

    /**
     * Replaces the mashes of a recipe with a new set of mashes.
     *
     * @param recipe The Recipe entity whose mashes are to be replaced
     * @param requestedMashes The new set of Mash entities to associate with the recipe
     */
    private void replaceMashes(@NotNull Recipe recipe, @NotEmpty Set<Mash> requestedMashes) {
        Set<Mash> existingMashes = recipe.getMashes();
        Map<Long, Mash> existingById = new HashMap<>();
        if (existingMashes != null) {
            existingMashes.forEach(mash -> {
                if (mash.getId() != null) {
                    existingById.put(mash.getId(), mash);
                }
            });
        }

        List<Mash> requestedSnapshot = requestedMashes == null
          ? List.of()
          : new ArrayList<>(requestedMashes);
        if (requestedSnapshot.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Recipe mashes cannot contain null entries.");
        }
        validateChildIds(requestedSnapshot.stream().map(Mash::getId).toList(), existingById, "mash", recipe.getId());

        Set<Mash> managedMashes = existingMashes;
        if (managedMashes == null) {
            managedMashes = new HashSet<>();
            recipe.setMashes(managedMashes);
        }
        managedMashes.clear();
        for (Mash requested : requestedSnapshot) {
            Mash mash;
            if (requested.getId() == null || requested.getId() <= 0) {
                requested.setId(null);
                requested.setVersionId(null);
                mash = requested;
            } else {
                mash = existingById.get(requested.getId());
                BeanUtils.copyProperties(requested, mash, "id", "recipe", "versionId");
            }
            mash.setRecipe(recipe);
            managedMashes.add(mash);
        }
    }

    /**
     * Validates that the provided child IDs are unique and belong to the specified recipe.
     *
     * @param childIds The list of child IDs to validate
     * @param existingById A map of existing child entities by their IDs
     * @param childName The name of the child entity type (for error messages)
     * @param recipeId The ID of the recipe to which the children should belong
     */
    private <T> void validateChildIds(
      List<Long> childIds, Map<Long, T> existingById, String childName, Long recipeId) {
        Set<Long> requestedIds = new HashSet<>();
        for (Long childId : childIds) {
            if (childId == null || childId <= 0) {
                continue;
            }
            if (!requestedIds.add(childId)) {
                throw new IllegalArgumentException(
                  String.format("%s %d appears more than once.", childName, childId));
            }
            if (!existingById.containsKey(childId)) {
                throw new IllegalArgumentException(
                  String.format("%s %d does not belong to recipe %d.", childName, childId, recipeId));
            }
        }
    }

    /**
     * Deletes a recipe identified by its ID.
     *
     * @param id The ID of the recipe to delete
     */
    @Override
    @Transactional
    public void deleteRecipe(@NotNull Long id) {
        log.debug(String.format("Deleting recipe with id: %d",id));
        Recipe recipe = getRecipeById(id);

        // Find any associated brews and delete them
        List<Brew> brews = brewsRepository.findBrewsByRecipe(recipe);
        if (!brews.isEmpty()) {
            brewsRepository.deleteAll(brews);
        }
        recipeRepository.delete(recipe);
    }

    /**
     * Updates the rating for a recipe identified by its ID.
     *
     * @param id The ID of the recipe to update
     * @param rating The new rating value
     * @return The updated Recipe entity
     */
    @Override
    @Transactional
    public Recipe updateRating(@NotNull Long id, @NotNull Short rating) {
        log.debug(String.format("Updating recipe id: %d with rating: %d", id, rating));
        Recipe recipe = getRecipeById(id);
        recipe.setRating(rating);
        return recipeRepository.saveAndFlush(recipe);
    }
}
