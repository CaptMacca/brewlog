package brews.app.presentation.dto.brew;

import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.Set;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class BrewDto {

    @NotNull
    private Long id;

    @NotNull
    private OffsetDateTime brewDate;

    private Integer score;

    private Double spargeVol;

    private Double totalWater;

    private Double fermenterVol;

    private Double estimatedOriginalGravity;

    private Double measuredOriginalGravity;

    private Double estimatedPreboilGravity;

    private Double measuredPreboilGravity;

    private Double estimatedFinalGravity;

    private Double measuredFinalGravity;

    private Double estimatedFermentVolume;

    private Double measuredFermentVolume;

    private Double estimatedBottleVolume;

    private Double measuredBottleVolume;

    @NotNull
    private Long recipeId;

    @NotNull
    private String recipeName;

    @NotNull
    private String username;

    @NotNull
    private Set<MeasurementDto> measurements;

    @NotNull
    private Long versionId;
}
