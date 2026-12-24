package brews.services;

import brews.app.presentation.dto.brew.BrewDto;
import brews.app.presentation.dto.user.UpdateUserDto;
import brews.domain.Brew;
import brews.domain.Measurement;
import brews.domain.Recipe;
import brews.domain.User;
import brews.services.exceptions.BrewEntityNotFoundException;
import brews.services.exceptions.BrewOwnershipException;
import brews.repository.BrewsRepository;
import brews.repository.RecipeRepository;
import brews.repository.UserRepository;
import brews.services.impl.BrewServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class BrewServiceTest {

    @Mock
    RecipeRepository recipeRepository;

    @Mock
    BrewsRepository brewsRepository;

    @Mock
    UserRepository userRepository;

    private BrewService brewService;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        brewService = new BrewServiceImpl(recipeRepository, brewsRepository, userRepository);
    }

    @Test
    public void givenBrewsGetAllSucceeds() {

        // Given
        List<Brew> brews = new ArrayList<>();

        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setFirstName("joe");

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brews.add(brew);

        when(brewsRepository.findAll()).thenReturn(brews);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        List<Brew> test = brewService.getAllBrews();

        // Then
        assertThat(test).isNotEmpty();
        verify(brewsRepository, times(1)).findAll();
    }

    @Test
    public void givenKnownUserGetAllForUserSucceeds() {

        // Given
        List<Brew> brews = new ArrayList<>();

        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setFirstName("joe");

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brews.add(brew);

        when(brewsRepository.findBrewsByUserUsername(anyString())).thenReturn(brews);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        List<Brew> test = brewService.getAllBrewsForUser(anyString());

        // Then
        assertThat(test).isNotEmpty();
        verify(brewsRepository, times(1)).findBrewsByUserUsername(anyString());
    }

    @Test
    public void givenKnownBrewGetBrewSucceeds() {

        // Given
        UpdateUserDto updateUserDto = new UpdateUserDto();
        updateUserDto.setFirstName("joe");

        User user = new User();
        user.setId(1L);

        BrewDto brewDto = new BrewDto();
        brewDto.setId(1L);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);

        when(brewsRepository.findById(anyLong())).thenReturn(Optional.of(brew));
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        Brew test = brewService.getBrew(1L);

        // Then
        assertThat(test.getId()).isEqualTo(1L);
        verify(brewsRepository, times(1)).findById(anyLong());
    }

    @Test
    public void givenBrewsFindTop5BrewsForUsernameSucceeds() throws Exception {

        // Given
        List<Brew> brews = new ArrayList<>();

        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setFirstName("joe");

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);

        brews.add(brew);

        when(brewsRepository.findTop5BrewsByUserUsernameOrderByBrewDateDesc(anyString())).thenReturn(brews);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        List<Brew> test = brewService.getTop5BrewsForUser(anyString());

        // Then
        assertThat(test).isNotEmpty();
        verify(brewsRepository, times(1)).findTop5BrewsByUserUsernameOrderByBrewDateDesc(anyString());
    }

    @Test
    public void givenBrewsFindAllBrewsForRecipeSucceeds() throws Exception {

        // Given
        List<Brew> brews = new ArrayList<>();

        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setFirstName("joe");

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brews.add(brew);

        when(brewService.getBrewsForRecipe(any(Recipe.class))).thenReturn(brews);

        // When
        brewService.getBrewsForRecipe(new Recipe());

        // Then
        verify(brewsRepository,times(1)).findBrewsByRecipe(any(Recipe.class));
    }

    @Test
    public void saveBrewSucceeds() {

        // Given
        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("joe");

        Measurement measurement = new Measurement();
        measurement.setId(1L);
        measurement.setValue(12.0);

        Set<Measurement> measurements = new HashSet<>();
        measurements.add(measurement);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brew.setMeasurements(measurements);

        when(brewsRepository.save(any())).thenReturn(brew);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        Brew test = brewService.saveBrew(brew, user);

        // Then
        verify(recipeRepository, times(1)).getReferenceById(anyLong());
        verify(brewsRepository, times(1)).saveAndFlush(any(Brew.class));
    }

    @Test
    public void givenUnknownUserSaveBrewThrowsUserNameNotFoundException() throws Exception {
        Assertions.assertThrows(UsernameNotFoundException.class, () -> {
            // Given
            Recipe recipe = new Recipe();
            recipe.setId(1L);

            User user = new User();
            user.setId(1L);
            user.setUsername("joe");

            Measurement measurement = new Measurement();
            measurement.setId(1L);
            measurement.setValue(12.0);

            Set<Measurement> measurements = new HashSet<>();
            measurements.add(measurement);

            Brew brew = new Brew();
            brew.setId(1L);
            brew.setUser(user);
            brew.setRecipe(recipe);
            brew.setMeasurements(measurements);

            when(brewsRepository.save(any())).thenReturn(brew);
            when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());

            // When
            Brew test = brewService.saveBrew(brew, user);

            // Then
        });
    }

    @Test
    public void givenKnownBrewUpdateSucceeds() {
        // Given
        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("joe");

        Measurement measurement = new Measurement();
        measurement.setId(1L);
        measurement.setValue(12.0);

        Set<Measurement> measurements = new HashSet<>();
        measurements.add(measurement);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brew.setMeasurements(measurements);

        when(brewsRepository.findById(anyLong())).thenReturn(Optional.of(brew));
        when(brewsRepository.save(any(Brew.class))).thenReturn(brew);
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        Brew test = brewService.updateBrew(1L, brew, user);

        // Then
        verify(brewsRepository, times(1)).findById(anyLong());
        verify(brewsRepository, times(1)).saveAndFlush(any(Brew.class));
    }

    @Test()
    public void givenUnknownBrewUpdateThrowsBrewEntityNotFoundException() {
        Assertions.assertThrows(BrewEntityNotFoundException.class, () -> {
            // Given
            Recipe recipe = new Recipe();
            recipe.setId(1L);

            User user = new User();
            user.setId(1L);
            user.setUsername("joe");

            Brew brew = new Brew();
            brew.setId(1l);
            brew.setUser(user);
            brew.setRecipe(recipe);

            when(brewsRepository.findById(anyLong())).thenReturn(Optional.empty());

            // When
            brewService.updateBrew(1L, brew, user);

            // Then
            verify(brewsRepository, times(1)).findById(anyLong());
            verify(brewsRepository, times(0)).saveAndFlush(any(Brew.class));
        });
    }

    @Test
    public void givenUserDoesNotOwnBrewUpdateThrowsBrewOwnershipException() {
        User owner = new User();
        owner.setUsername("owner");

        User requester = new User();
        requester.setUsername("requester");

        Brew existingBrew = new Brew();
        existingBrew.setId(1L);
        existingBrew.setUser(owner);

        Brew update = new Brew();
        update.setNotes("updated");

        when(brewsRepository.findById(1L)).thenReturn(Optional.of(existingBrew));

        Assertions.assertThrows(
          BrewOwnershipException.class,
          () -> brewService.updateBrew(1L, update, requester));

        verify(brewsRepository, never()).saveAndFlush(any(Brew.class));
        verify(userRepository, never()).findByUsername(anyString());
        assertThat(existingBrew.getNotes()).isNull();
        assertThat(existingBrew.getUser()).isSameAs(owner);
    }

    @Test
    public void updateBrewChangesOnlyMutableProperties() {
        User owner = new User();
        owner.setUsername("owner");
        User forgedOwner = new User();
        forgedOwner.setUsername("someone-else");

        Recipe existingRecipe = new Recipe();
        existingRecipe.setId(1L);
        Recipe forgedRecipe = new Recipe();
        forgedRecipe.setId(2L);

        Brew existingBrew = new Brew();
        existingBrew.setId(1L);
        existingBrew.setUser(owner);
        existingBrew.setRecipe(existingRecipe);
        existingBrew.setVersionId(4L);
        Measurement existingMeasurement = new Measurement();
        existingMeasurement.setId(7L);
        existingMeasurement.setBrew(existingBrew);
        existingBrew.setMeasurements(new HashSet<>(Set.of(existingMeasurement)));

        Brew update = new Brew();
        update.setId(99L);
        update.setUser(forgedOwner);
        update.setRecipe(forgedRecipe);
        update.setVersionId(99L);
        update.setNotes("replacement");

        when(brewsRepository.findById(1L)).thenReturn(Optional.of(existingBrew));
        when(brewsRepository.saveAndFlush(any(Brew.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Brew updatedBrew = brewService.updateBrew(1L, update, owner);

        assertThat(updatedBrew.getNotes()).isEqualTo("replacement");
        assertThat(updatedBrew.getUser()).isSameAs(owner);
        assertThat(updatedBrew.getRecipe()).isSameAs(existingRecipe);
        assertThat(updatedBrew.getId()).isEqualTo(1L);
        assertThat(updatedBrew.getVersionId()).isEqualTo(4L);
        assertThat(updatedBrew.getMeasurements()).isEmpty();
    }

    @Test
    public void updateBrewRejectsMeasurementFromAnotherBrew() {
        User owner = new User();
        owner.setUsername("owner");

        Measurement existingMeasurement = new Measurement();
        existingMeasurement.setId(10L);
        existingMeasurement.setBrew(new Brew());
        Brew existingBrew = new Brew();
        existingBrew.setId(1L);
        existingBrew.setUser(owner);
        existingBrew.setMeasurements(new HashSet<>(Set.of(existingMeasurement)));

        Measurement foreignMeasurement = new Measurement();
        foreignMeasurement.setId(20L);
        Brew update = new Brew();
        update.setMeasurements(new HashSet<>(Set.of(foreignMeasurement)));

        when(brewsRepository.findById(1L)).thenReturn(Optional.of(existingBrew));

        Assertions.assertThrows(
          IllegalArgumentException.class,
          () -> brewService.updateBrew(1L, update, owner));

        verify(brewsRepository, never()).saveAndFlush(any(Brew.class));
    }

    @Test
    public void givenKnownBrewDeleteSucceeds() {

        // Given
        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setId(1L);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);

        Set<Brew> brews = new HashSet<>();
        brews.add(brew);

        recipe.setBrews(brews);

        when(brewsRepository.findById(anyLong())).thenReturn(Optional.of(brew));
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(user));

        // When
        brewService.deleteBrew(1L);

        // Then
        verify(brewsRepository, times(1)).findById(anyLong());
        verify(brewsRepository, times(1)).delete(any(Brew.class));
    }

    @Test
    public void givenDifferentUserUpdateThrowsBrewOwnershipException() {
        User owner = new User();
        owner.setUsername("owner");
        User requester = new User();
        requester.setUsername("other-user");

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(owner);

        when(brewsRepository.findById(1L)).thenReturn(Optional.of(brew));

        Assertions.assertThrows(
          BrewOwnershipException.class,
          () -> brewService.updateBrew(1L, new Brew(), requester));

        verify(brewsRepository, never()).saveAndFlush(any(Brew.class));
    }

    @Test()
    public void givenUnknownBrewUpdateThrowsBrewsEntityNotFoundException() throws Exception {

        Assertions.assertThrows(BrewEntityNotFoundException.class, () -> {
            // Given
            when(brewsRepository.findById(anyLong())).thenThrow(new BrewEntityNotFoundException());

            // When
            brewService.deleteBrew(1L);

            // Then
            verify(brewsRepository, times(1)).findById(anyLong());
            verify(brewsRepository, times(0)).delete(any(Brew.class));
        });
    }

    @Test
    public void givenBrewGetNotesSucceeds() throws Exception {
        // Given
        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setId(1L);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brew.setNotes("notes");
        brew.setTastingNotes("tasting notes");

        // When
        when(brewsRepository.findById(anyLong())).thenReturn(Optional.of(brew));

        String notes = brewService.getNotesForBrew(anyLong());

        // Then
        assertThat(notes).isEqualTo("notes");
   }

    @Test
    public void givenBrewGetTastingNotesSucceeds() throws Exception {
        // Given
        Recipe recipe = new Recipe();
        recipe.setId(1L);

        User user = new User();
        user.setId(1L);

        Brew brew = new Brew();
        brew.setId(1L);
        brew.setUser(user);
        brew.setRecipe(recipe);
        brew.setNotes("notes");
        brew.setTastingNotes("tasting notes");

        // When
        when(brewsRepository.findById(anyLong())).thenReturn(Optional.of(brew));

        String tastingNotes = brewService.getTastingNotesForBrew(anyLong());

        // Then
        assertThat(tastingNotes).isEqualTo("tasting notes");
    }
}