package brews.app.presentation.rest.controllers;

import brews.app.presentation.dto.recipe.RecipeDto;
import brews.app.presentation.dto.user.UpdateRatingRequest;
import brews.domain.Recipe;
import brews.domain.User;
import brews.domain.mapper.RecipeMapper;
import brews.services.RecipeService;
import brews.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * The recipe API controller.
 */
@Slf4j
@RestController
@RequestMapping("api/recipes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Recipes", description = "API for updating, retrieving and deleting recipes. Recipes cannot be created," +
              " see the upload endpoint for importing a beer.xml file to create a recipe")
public final class RecipeController {

    private final RecipeService recipeService;
    private final UserService userService;
    private final RecipeMapper recipeMapper;

    /**
     * Returns all recipes stored in the repository.
     *
     * @return A list of RecipeDto objects representing the recipes
     */
    @GetMapping("/all")
    @ResponseBody
    @Operation(description = "Returns all recipes stored in the repository", security = @SecurityRequirement(name="bearerAuth"))
    @RolesAllowed("ROLE_ADMIN")
    public ResponseEntity<List<RecipeDto>> getAll() {
        List<RecipeDto> recipesResponse = recipeMapper.toRecipeDtos(recipeService.getAllRecipes());
        return ResponseEntity.ok(recipesResponse);
    }

    /**
     * Returns all recipes stored in the repository for a user.
     *
     * @param username The username of the user
     * @return A list of RecipeDto objects representing the recipes
     */
    @GetMapping()
    @ResponseBody
    @Operation(description = "Returns all recipes stored in the repository for a user", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<List<RecipeDto>> getAllRecipesForUser(@RequestParam @NotNull String username) {
        List<RecipeDto> recipesResponse = recipeMapper.toRecipeDtos(recipeService.getAllRecipesForUser(username));
        return ResponseEntity.ok(recipesResponse);
    }

    /**
     * Returns the notes for a recipe identified by the id.
     *
     * @param id The id of the recipe
     * @return The notes for the recipe
     */
    @GetMapping(value = "{id}/notes")
    @ResponseBody
    @Operation(description = "Returns the recipe notes for a recipe", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<String> getRecipeNotes(@PathVariable @NotNull Long id) {
        return ResponseEntity.ok(recipeService.getNotesForRecipe(id));
    }

    /**
     * Returns the top 5 rated recipes stored in the repository for a user.
     *
     * @param username The username of the user
     * @return A list of RecipeDto objects representing the top 5 rated recipes
     */
    @GetMapping("/top5")
    @ResponseBody
    @Operation(description = "Returns top 5 rate recipes stored in the repository for a user", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<List<RecipeDto>> getTop5RatedRecipesForUser(@RequestParam @NotNull String username) {
        List<RecipeDto> recipesResponse = recipeMapper.toRecipeDtos(recipeService.getTop5RatedRecipesForUser(username));
        return ResponseEntity.ok(recipesResponse);
    }

    /**
     * Returns the top 5 rated recipes stored in the repository for a user.
     *
     * @param username The username of the user
     * @return A list of RecipeDto objects representing the top 5 rated recipes
     */
    @GetMapping("{id}")
    @ResponseBody
    @Operation(description = "Returns a recipe identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<RecipeDto> getRecipe(@PathVariable @NotNull Long id) {
        RecipeDto recipeResponse = recipeMapper.toRecipeDto(recipeService.getRecipeById(id));
        return ResponseEntity.ok(recipeResponse);
    }

    /**
     * Updates a recipe identified by the id.
     *
     * @param id The id of the recipe
     * @param recipeDto The RecipeDto object representing the updated recipe
     * @return The updated RecipeDto object
     */
    @PutMapping("{id}")
    @ResponseBody
    @Operation(description = "Updates a recipe identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<RecipeDto> updateRecipe(@PathVariable @NotNull Long id, @RequestBody @Valid RecipeDto recipeDto) {
        Recipe recipe = recipeMapper.toRecipe(recipeDto);
        User user = userService.getCurrentUserDetails();
        RecipeDto updatedRecipeResponse = recipeMapper.toRecipeDto(recipeService.updateRecipe(id, recipe, user));
        return ResponseEntity.ok(updatedRecipeResponse);
    }

    /**
     * Updates the rating for a recipe identified by the id.
     *
     * @param updateRatingRequest The request containing the recipe id and new rating
     * @return The updated RecipeDto object
     */
    @PutMapping("{id}/rating")
    @ResponseBody
    @Operation(description = "Update the recipe rating", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<RecipeDto> updateRating(@RequestBody @Valid UpdateRatingRequest updateRatingRequest) {
        RecipeDto updatedRecipeResponse = recipeMapper.toRecipeDto(
          recipeService.updateRating(updateRatingRequest.getId(), updateRatingRequest.getRating())
        );
        return ResponseEntity.ok(updatedRecipeResponse);
    }

    /**
     * Deletes a recipe identified by the id.
     *
     * @param id The id of the recipe
     * @return A ResponseEntity with no content
     */
    @DeleteMapping("{id}")
    @Operation(description = "Deletes a recipe identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<Void> deleteRecipe(@PathVariable @NotNull Long id) {
        recipeService.deleteRecipe(id);
        return ResponseEntity.noContent().build();
    }
}
