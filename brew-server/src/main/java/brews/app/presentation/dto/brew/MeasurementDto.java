package brews.app.presentation.dto.brew;

import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class MeasurementDto {

    @NotNull
    private Long id;

    @NotNull
    private OffsetDateTime measurementDate;

    @NotNull
    private Double value;

    @NotNull
    private Long versionId;
}
