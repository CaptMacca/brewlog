package brews.services.impl;

import brews.domain.Brew;
import brews.domain.Measurement;
import brews.repository.BrewsRepository;
import brews.repository.MeasurementRepository;
import brews.services.MeasurementService;
import brews.services.exceptions.BrewEntityNotFoundException;
import brews.services.exceptions.MeasurementEntityNotFoundException;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the MeasurementService interface.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class MeasurementServiceImpl implements MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final BrewsRepository brewsRepository;

    /**
     * Retrieves a measurement by its ID.
     *
     * @param id The ID of the measurement to retrieve
     * @return The Measurement entity
     */
    @Override
    @Transactional
    public Measurement getMeasurement(@NotNull Long id) {
        log.debug(String.format("Retrieve measurement with id: %d", id));
        return
          measurementRepository.findById(id)
                               .orElseThrow(
                                    () -> new MeasurementEntityNotFoundException(String.format("Measurement for id: %d could not be found.", id))
                               );
    }

    /**
     * Retrieves all measurements associated with a specific brew by its ID.
     *
     * @param id The ID of the brew for which to find measurements
     * @return A list of Measurement entities associated with the given brew
     */
    @Override
    @Transactional
    public List<Measurement> getMeasurementsForBrew(@NotNull Long id) {
        log.debug(String.format("Retrieving measurements for brew id : %d", id));
        return measurementRepository.findMeasurementsByBrewId(id);
    }

    /**
     * Saves a list of measurements. If a measurement has an ID, it will be updated; otherwise, it will be created.
     *
     * @param measurements The list of Measurement entities to save
     * @return A list of saved Measurement entities
     */
    @Override
    @Transactional
    public List<Measurement> saveMeasurements(@NotEmpty List<Measurement> measurements) {
        List<Measurement> savedMeasurements = new ArrayList<>();
        for (Measurement measurement: measurements) {
            Long measurementId = measurement.getId();
            Measurement savedMeasurement = null;
            if (measurementId == null || measurementId <= 0) {
                savedMeasurement = createMeasurement(measurement.getBrew().getId(), measurement);
            } else {
                savedMeasurement = updateMeasurement(measurement);
            }
            savedMeasurements.add(savedMeasurement);
        }
        return savedMeasurements;
    }

    /**
     * Creates a new measurement associated with a specific brew.
     *
     * @param brewId The ID of the brew to which the measurement belongs
     * @param measurement The Measurement entity to create
     * @return The created Measurement entity
     */
    @Override
    @Transactional
    public Measurement createMeasurement(@NotNull Long brewId, @NotNull Measurement measurement) {
        log.info("Saving measurement: " + measurement.toString());
        Brew brew =
           brewsRepository.findById(brewId).orElseThrow(
                () -> new BrewEntityNotFoundException(String.format("Brew could not be found for brew id: %d", brewId)));
        return measurementRepository.saveAndFlush(measurement);
    }

    /**
     * Updates an existing measurement.
     *
     * @param measurement The Measurement entity to update
     * @return The updated Measurement entity
     */
    @Override
    @Transactional
    public Measurement updateMeasurement(@NotNull Measurement measurement) {
        log.info("Saving measurement: " + measurement.toString());
        Measurement attachedMeasurement = measurementRepository.findById(measurement.getId()).get();
        BeanUtils.copyProperties(measurement, attachedMeasurement);
        return measurementRepository.save(attachedMeasurement);
    }


    /**
     * Deletes a measurement identified by its ID.
     *
     * @param id The ID of the measurement to delete
     */
    @Override
    @Transactional
    public void deleteMeasurement(@NotNull Long id) {
        Measurement existingMeasurement = getMeasurement(id);
        measurementRepository.delete(existingMeasurement);
    }

}
