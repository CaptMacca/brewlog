package brews.services;

import brews.domain.Brew;
import brews.domain.Recipe;
import brews.domain.User;

import java.util.List;

/**
 * Service interface for managing Brew entities.
 */
public interface BrewService {

    /**
     * Retrieves all brews from the repository.
     *
     * @return A list of all Brew entities
     */
    List<Brew> getAllBrews();

    /**
     * Retrieves all brews associated with a specific user.
     *
     * @param username The username of the user
     * @return A list of Brew entities associated with the user
     */
    List<Brew> getAllBrewsForUser(String username);

    /**
     * Retrieves a brew by its ID.
     *
     * @param id The ID of the brew
     * @return The Brew entity with the specified ID
     */
    Brew getBrew(Long id);

    /**
     * Retrieves the notes for a specific brew.
     *
     * @param id The ID of the brew
     * @return The notes for the brew
     */
    String getNotesForBrew(Long id);

    /**
     * Retrieves the tasting notes for a specific brew.
     *
     * @param id The ID of the brew
     * @return The tasting notes for the brew
     */
    String getTastingNotesForBrew(Long id);

    /**
     * Retrieves all brews associated with a specific recipe.
     *
     * @param recipe The Recipe entity
     * @return A list of Brew entities associated with the recipe
     */
    List<Brew> getBrewsForRecipe(Recipe recipe);

    /**
     * Retrieves the top 5 rated brews associated with a specific user.
     *
     * @param username The username of the user
     * @return A list of the top 5 rated Brew entities associated with the user
     */
    List<Brew> getTop5BrewsForUser(String username);

    /**
     * Saves a new brew associated with a specific user.
     *
     * @param brew The Brew entity to save
     * @param user The User entity associated with the brew
     * @return The saved Brew entity
     */
    Brew saveBrew(Brew brew, User User);

    /**
     * Updates an existing brew identified by its ID.
     *
     * @param id The ID of the brew to update
     * @param updateBrew The Brew entity containing updated information
     * @param user The User entity associated with the brew
     * @return The updated Brew entity
     */
    Brew updateBrew(Long id, Brew updateBrew, User user);

    /**
     * Deletes a brew identified by its ID.
     *
     * @param id The ID of the brew to delete
     */
    void deleteBrew(Long id);
}
