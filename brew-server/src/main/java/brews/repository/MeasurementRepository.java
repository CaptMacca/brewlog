package brews.repository;

import brews.domain.Measurement;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing Measurement entities.
 */
@Repository
public interface MeasurementRepository extends JpaRepository<Measurement, Long> {

    /**
     * Finds a list of measurements associated with a specific brew ID.
     *
     * @param id The ID of the brew for which to find measurements
     * @return A list of measurements associated with the given brew ID
     */
    List<Measurement> findMeasurementsByBrewId(@NotNull Long id);
}
