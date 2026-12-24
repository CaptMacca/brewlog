package brews.app.presentation.rest.controllers;

import brews.app.presentation.dto.recipe.RecipeDto;
import brews.domain.Recipe;
import brews.domain.beerxml.BeerXMLTransformer;
import brews.domain.mapper.RecipeMapper;
import brews.services.ImportRecipeService;
import brews.services.exceptions.ImportedRecipeUploadException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;

/**
 * Upload Recipe Api controller.
 */
@Slf4j
@RestController
@RequestMapping("api/recipes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name="Recipes", description = "API for uploading a recipe in beer xml format, note this only supports beer.xml v1 files")
public final class UploadRecipeController {

    private final ImportRecipeService importRecipeService;
    private final RecipeMapper recipeMapper;
    private final BeerXMLTransformer beerXMLTransformer;

    /**
     * Uploads a beer.xml file, this can contain multiple recipes, each recipe will be imported into the repository if it does not already exist.
     *
     * @param uploadfiles The files to be uploaded
     * @param user The user uploading the files
     * @return A list of RecipeDto objects representing the uploaded recipes
     */
    @PostMapping("upload")
    @ResponseBody
    @Operation(
      description="Handles the upload of a beer.xml files, will fail if a recipe with the same name already exists in the repository",
      security = @SecurityRequirement(name="bearerAuth"))
    public ResponseEntity<List<RecipeDto>> uploadRecipe(@RequestParam("files") @NotEmpty MultipartFile[] uploadfiles, @RequestParam("user") @NotNull String user) {
        List<RecipeDto> recipes = new ArrayList<>();

        for (MultipartFile file : uploadfiles) {
           // Each xml file can contain multiple recipes
           recipes.addAll(uploadRecipe(file, user));
        }

        return new ResponseEntity<>(recipes, HttpStatus.CREATED);
    }

    /**
     * Uploads a beer.xml file, this can contain multiple recipes, each recipe will be imported into the repository if it does not already exist.
     *
     * @param uploadfile The file to be uploaded
     * @param user The user uploading the file
     * @return A list of RecipeDto objects representing the uploaded recipes
     */
    private List<RecipeDto> uploadRecipe(MultipartFile uploadfile, String user) {
        log.debug("File upload requested.");

        assertNotNull(user, "User to be associated with the uploaded recipe is null ?");
        assertNotNull(uploadfile, "File to be uploaded is null ?");

        String originalFilename = uploadfile.getOriginalFilename();
        assert originalFilename != null;
        assertNotNull(originalFilename, "Original filename is null ?");

        if (uploadfile.isEmpty()) {
            throw new IllegalArgumentException("File to be uploaded is empty ?");
        }

        if (!originalFilename.endsWith(".xml")) {
            throw new IllegalArgumentException("File is not a beer xml file.");
        }

        if (user.isEmpty()) {
            throw new IllegalArgumentException("User has not been supplied.");
        }

        try {
            InputStream fileContents = uploadfile.getInputStream();

            List<Recipe> recipes = beerXMLTransformer.convertBeerXmlRecipes(fileContents);
            importRecipeService.importRecipes(recipes, user);

            return this.recipeMapper.toRecipeDtos(recipes);
        } catch (IOException e) {
            throw new ImportedRecipeUploadException("Exception encountered importing the uploaded",e);
        }
    }

}
