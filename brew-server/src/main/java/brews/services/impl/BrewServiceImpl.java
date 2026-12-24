package brews.services.impl;

import brews.domain.Brew;
import brews.domain.Measurement;
import brews.domain.Recipe;
import brews.domain.User;
import brews.repository.BrewsRepository;
import brews.repository.RecipeRepository;
import brews.repository.UserRepository;
import brews.services.BrewService;
import brews.services.exceptions.BrewEntityNotFoundException;
import brews.services.exceptions.BrewOwnershipException;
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
 * Implementation of the BrewService interface for managing brews.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class BrewServiceImpl implements BrewService {

    private final RecipeRepository recipeRepository;
    private final BrewsRepository brewsRepository;
    private final UserRepository userRepository;

    /**
     * Retrieves all brews from the repository.
     *
     * @return A list of all Brew entities
     */
    @Override
    @Transactional
    public List<Brew> getAllBrews() {
        return brewsRepository.findAll();
    }

    /**
     * Retrieves all brews associated with a specific user by username.
     *
     * @param username The username of the user
     * @return A list of Brew entities associated with the user
     */
    @Override
    @Transactional
    public List<Brew> getAllBrewsForUser(@NotNull String username) {
        return brewsRepository.findBrewsByUserUsername(username);
    }

    /**
     * Retrieves the top 5 brews associated with a specific user by username.
     *
     * @param username The username of the user
     * @return A list of the top 5 Brew entities associated with the user
     */
    @Override
    @Transactional
    public List<Brew> getTop5BrewsForUser(@NotNull String username) {
        return brewsRepository.findTop5BrewsByUserUsernameOrderByBrewDateDesc(username);
    }

    /**
     * Retrieves a brew by its ID.
     *
     * @param id The ID of the brew
     * @return The Brew entity with the specified ID
     * @throws BrewEntityNotFoundException if the brew with the specified ID does not exist
     */
    @Override
    @Transactional
    public Brew getBrew(@NotNull Long id) {
        return
          brewsRepository.findById(id)
                         .orElseThrow(() ->
                            new BrewEntityNotFoundException(
                              String.format("Brew with id %d could not be found.", id)));
    }

    /**
     * Retrieves the notes for a specific brew by its ID.
     *
     * @param id The ID of the brew
     * @return The notes for the brew
     */
    @Override
    @Transactional
    public String getNotesForBrew(@NotNull Long id) {
        return getBrew(id).getNotes();
    }

    /**
     * Retrieves the tasting notes for a specific brew by its ID.
     *
     * @param id The ID of the brew
     * @return The tasting notes for the brew
     */
    @Override
    @Transactional
    public String getTastingNotesForBrew(@NotNull Long id) {
        return getBrew(id).getTastingNotes();
    }

    /**
     * Retrieves all brews associated with a specific recipe.
     *
     * @param recipe The recipe for which to find brews
     * @return A list of Brew entities associated with the given recipe
     */
    @Override
    @Transactional
    public List<Brew> getBrewsForRecipe(@NotNull Recipe recipe) {
        return brewsRepository.findBrewsByRecipe(recipe);
    }

    /**
     * Saves a new brew.
     *
     * @param brew The Brew entity to save
     * @param user The user who is saving the brew
     * @return The saved Brew entity
     */
    @Override
    @Transactional
    public Brew saveBrew(@NotNull Brew brew, @NotNull User user) {
        String username = user.getUsername();
        log.debug("Saving brew {} for user {}", brew.getId(), username);
        User actualUser = userRepository.getUserByUsername(username);

        Recipe recipe = recipeRepository.getReferenceById(brew.getRecipe().getId());
        brew.setRecipe(recipe);
        brew.setUser(actualUser);
        brew.setMeasurements(null);
        brew.setVersionId(1L);

        return brewsRepository.saveAndFlush(brew);
    }

    /**
     * Updates an existing brew.
     *
     * @param id The ID of the brew to update
     * @param updateBrew The updated Brew entity
     * @param user The user who is updating the brew
     * @return The updated Brew entity
     */
    @Override
    @Transactional
    public Brew updateBrew(@NotNull Long id, @NotNull Brew updateBrew, @NotNull User user) {
        String username = user == null ? null : user.getUsername();
        log.debug("Updating brew {} for user {}", updateBrew.getId(), username);

        Brew brew = getBrew(id);
        if (username == null || brew.getUser() == null
          || !Objects.equals(brew.getUser().getUsername(), username)) {
            throw new BrewOwnershipException("You are not allowed to update this brew.");
        }

        replaceMeasurements(brew, updateBrew.getMeasurements());

        BeanUtils.copyProperties(
          updateBrew, brew, "id", "user", "recipe", "measurements", "versionId");

        return brewsRepository.saveAndFlush(brew);
    }

    /**
     * Replaces the measurements of a brew with the requested measurements.
     *
     * @param brew The Brew entity whose measurements are to be replaced
     * @param requestedMeasurements The new set of measurements to associate with the brew
     */
    private void replaceMeasurements(@NotNull Brew brew, @NotEmpty Set<Measurement> requestedMeasurements) {
        Set<Measurement> existingMeasurements = brew.getMeasurements();
        Map<Long, Measurement> existingById = new HashMap<>();
        if (existingMeasurements != null) {
            existingMeasurements.forEach(measurement -> {
                if (measurement.getId() != null) {
                    existingById.put(measurement.getId(), measurement);
                }
            });
        }

        Set<Measurement> managedMeasurements = existingMeasurements;
        if (managedMeasurements == null) {
            managedMeasurements = new HashSet<>();
            brew.setMeasurements(managedMeasurements);
        }

        List<Measurement> requestedSnapshot = requestedMeasurements == null
          ? List.of()
          : new ArrayList<>(requestedMeasurements);
        Set<Long> requestedIds = new HashSet<>();
        for (Measurement requested : requestedSnapshot) {
            Long measurementId = requested.getId();
            if (measurementId != null && measurementId > 0) {
                if (!requestedIds.add(measurementId)) {
                    throw new IllegalArgumentException(
                      String.format("Measurement %d appears more than once.", measurementId));
                }
                if (!existingById.containsKey(measurementId)) {
                    throw new IllegalArgumentException(
                      String.format("Measurement %d does not belong to brew %d.",
                        measurementId, brew.getId()));
                }
            }
        }

        managedMeasurements.clear();
        for (Measurement requested : requestedSnapshot) {
            Long measurementId = requested.getId();
            Measurement measurement;
            if (measurementId == null || measurementId <= 0) {
                requested.setId(null);
                measurement = requested;
            } else {
                measurement = existingById.get(measurementId);
                measurement.setMeasurementDate(requested.getMeasurementDate());
                measurement.setValue(requested.getValue());
            }
            measurement.setBrew(brew);
            managedMeasurements.add(measurement);
        }
    }

    /**
     * Deletes a brew identified by its ID.
     *
     * @param id The ID of the brew to delete
     */
    @Override
    @Transactional
    public void deleteBrew(@NotNull Long id) {
        log.debug("Deleting brew with id {}", id);
        Brew existingBrew = getBrew(id);
        brewsRepository.delete(existingBrew);
    }
}
