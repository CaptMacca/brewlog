package brews.app.presentation.rest.controllers;

import brews.app.presentation.dto.brew.BrewDto;
import brews.app.presentation.dto.brew.CreateBrewDto;
import brews.app.presentation.dto.brew.UpdateBrewDto;
import brews.app.presentation.dto.recipe.RecipeDto;
import brews.domain.Brew;
import brews.domain.Recipe;
import brews.domain.User;
import brews.domain.mapper.BrewMapper;
import brews.domain.mapper.RecipeMapper;
import brews.services.BrewService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * The Brew API rest controller.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("api/brews")
@CrossOrigin(origins = "*")
@Tag(name="Brew", description="API for creating, retrieving, deleting and updating a brew")
public final class BrewController {

    private final BrewService brewService;
    private final RecipeService recipeService;
    private final UserService userService;
    private final BrewMapper brewMapper;
    private final RecipeMapper recipeMapper;

    /**
     * Returns all brews stored in the repository.
     *
     * @return A list of BrewDto objects representing the brews
     */
    @GetMapping("/all")
    @ResponseBody
    @Operation(description="Returns all brews in the repository", security = @SecurityRequirement(name="bearerAuth"))
    @RolesAllowed("ROLE_ADMIN")
    public List<BrewDto> getAllBrews() {
        return brewMapper.toBrewDtos(brewService.getAllBrews());
    }

    /**
     * Returns all brews stored in the repository for a user.
     *
     * @return A list of BrewDto objects representing the brews
     */
    @GetMapping()
    @ResponseBody
    @Operation(description="Returns all brews in the repository for a given username", security = @SecurityRequirement(name="bearerAuth"))
    public List<BrewDto> getBrews() {
        User user = userService.getCurrentUserDetails();
        return brewMapper.toBrewDtos(brewService.getAllBrewsForUser(user.getUsername()));
    }

    /**
     * Returns the notes for a brew identified by the id.
     *
     * @param id The id of the brew
     * @return The notes for the brew
     */
    @GetMapping(value = "{id}/notes", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    @Operation(description="Returns brew notes identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public String getNotes(@PathVariable @NotNull Long id) {
        return brewService.getNotesForBrew(id);
    }

    /**
     * Returns the tasting notes for a brew identified by the id.
     *
     * @param id The id of the brew
     * @return The tasting notes for the brew
     */
    @GetMapping(value = "{id}/tastingnotes", produces = MediaType.TEXT_PLAIN_VALUE)
    @ResponseBody
    @Operation(description="Returns brew notes identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public String getTastingNotes(@PathVariable @NotNull Long id) {
        return brewService.getTastingNotesForBrew(id);
    }

    /**
     * Returns all brews for a recipe identified by the id.
     *
     * @param id The id of the recipe
     * @return A list of BrewDto objects representing the brews for the recipe
     */
    @GetMapping("{id}")
    @ResponseBody
    @Operation(description="Returns an individual brew identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public BrewDto get(@PathVariable @NotNull Long id) {
        return brewMapper.toBrewDto(brewService.getBrew(id));
    }

    /**
     * Returns the top 5 recent brews stored in the repository for a user.
     *
     * @param username The username of the user
     * @return A list of BrewDto objects representing the top 5 recent brews
     */
    @GetMapping("/top5")
    @ResponseBody
    @Operation(description="Returns top 5 recent brews stored in the repository for a user", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<List<BrewDto>> getTop5RatedBrewsForUser(@RequestParam @NotNull String username) {
        return ResponseEntity.ok(brewMapper.toBrewDtos(brewService.getTop5BrewsForUser(username)));
    }

    /**
     * Returns all brews for a recipe identified by the id.
     *
     * @param id The id of the recipe
     * @return A list of BrewDto objects representing the brews for the recipe
     */
    @PostMapping()
    @ResponseBody
    @Operation(description="Creates a new brew", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<BrewDto> create(@RequestBody @Valid CreateBrewDto createBrewRequest) {
        log.debug("Processing new brew request");
        BrewDto brewDto = createBrewRequest.getBrew();
        RecipeDto recipeDto = createBrewRequest.getRecipe();
        if (brewDto == null || recipeDto == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Brew brew = brewMapper.toBrew(brewDto);
        Recipe selectedRecipe = recipeMapper.toRecipe(recipeDto);

        User user = userService.getCurrentUserDetails();
        Recipe recipe = recipeService.getRecipeById(selectedRecipe.getId());
        brew.setRecipe(recipe);
        Brew newBrew = brewService.saveBrew(brew, user);

        return new ResponseEntity<>(brewMapper.toBrewDto(newBrew), HttpStatus.ACCEPTED);
    }

    /**
     * Updates a brew identified by the id.
     *
     * @param id The id of the brew
     * @param updateBrewDto The UpdateBrewDto object representing the updated brew
     * @return The updated BrewDto object
     */
    @PutMapping("{id}")
    @ResponseBody
    @Operation(description="Updates a brew identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<UpdateBrewDto> update(@PathVariable @NotNull Long id, @RequestBody @Valid UpdateBrewDto updateBrewDto) {
        Brew brew = brewMapper.updateBrewDtotoBrew(updateBrewDto);
        log.debug("Updating brew with details {} ", brew);
        if (brew == null) {
            return ResponseEntity.badRequest().body(null);
        }
        User user = userService.getCurrentUserDetails();
        Brew updatedBrew = brewService.updateBrew(id, brew, user);
        return ResponseEntity.ok(brewMapper.toUpdateBrewDto(updatedBrew));
    }

    /**
     * Deletes a brew identified by the id.
     *
     * @param id The id of the brew
     * @return A ResponseEntity with no content
     */
    @DeleteMapping("{id}")
    @Operation(description="Deletes a brew identified by the id", security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<Void> delete(@PathVariable @NotNull Long id) {
        brewService.deleteBrew(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
