package brews.services;

import brews.domain.Measurement;

import java.util.List;

/**
 * Service interface for managing measurements related to brews.
 */
public interface MeasurementService {

    /**
     * Retrieves a measurement by its ID.
     *
     * @param id The ID of the measurement
     * @return The Measurement entity with the specified ID
     */
    Measurement getMeasurement(Long id);

    /**
     * Retrieves all measurements associated with a specific brew.
     *
     * @param id The ID of the brew
     * @return A list of Measurement entities associated with the brew
     */
    List<Measurement> getMeasurementsForBrew(Long id);

    /**
     * Saves a list of measurements.
     *
     * @param measurements The list of Measurement entities to save
     * @return A list of saved Measurement entities
     */
    List<Measurement> saveMeasurements(List<Measurement> measurements);

    /**
     * Creates a new measurement associated with a specific brew.
     *
     * @param brewId The ID of the brew
     * @param measurement The Measurement entity to create
     * @return The created Measurement entity
     */
    Measurement createMeasurement(Long brewId, Measurement measurement);

    /**
     * Updates an existing measurement.
     *
     * @param measurement The Measurement entity containing updated information
     * @return The updated Measurement entity
     */
    Measurement updateMeasurement(Measurement measurement);

    /**
     * Deletes a measurement identified by its ID.
     *
     * @param measurementId The ID of the measurement to delete
     */
    void deleteMeasurement(Long measurementId);
}
