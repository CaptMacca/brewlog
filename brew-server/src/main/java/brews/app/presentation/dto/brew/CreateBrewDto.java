package brews.app.presentation.dto.brew;

import brews.app.presentation.dto.recipe.RecipeDto;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class CreateBrewDto {

    @NotNull
    BrewDto brew;

    @NotNull
    RecipeDto recipe;
}
