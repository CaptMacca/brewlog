package brews.app.presentation.rest.controllers;

import brews.app.presentation.rest.exceptionhandler.BrewsControllerExceptionHandler;
import brews.domain.Recipe;
import brews.domain.beerxml.BeerXMLTransformer;
import brews.domain.mapper.RecipeMapper;
import brews.services.ImportRecipeService;
import brews.services.exceptions.BeerXMLParserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


public class UploadRecipeControllerTest {

    @Mock
    ImportRecipeService importRecipeService;
    @Mock
    BeerXMLTransformer beerXMLTransformer;
    @Mock
    RecipeMapper recipeMapper;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);

        UploadRecipeController uploadRecipeController = new UploadRecipeController(importRecipeService, recipeMapper, beerXMLTransformer);
        mockMvc = MockMvcBuilders.standaloneSetup(uploadRecipeController)
                .setControllerAdvice(new BrewsControllerExceptionHandler())
                .build();
    }

    @Test
    public void canUploadRecipe() throws Exception {

        // Given
        String user = "joe";
        MockMultipartFile mockMultipartFile = new MockMultipartFile("files", "domain.xml",
                "text/plain", "domain data".getBytes());

        List<Recipe> recipes = new ArrayList<>();
        Recipe recipe = new Recipe();
        recipe.setId(1L);
        recipe.setName("Recipe");
        recipes.add(recipe);

        when(importRecipeService.importRecipes(anyList(), anyString())).thenReturn(recipes);
        when(beerXMLTransformer.convertBeerXmlRecipes(any())).thenReturn(recipes);

        MockMultipartHttpServletRequestBuilder builder =
          MockMvcRequestBuilders.multipart("/api/recipes/upload")
            .file(mockMultipartFile)
            .param("user",user);

        // When
        mockMvc.perform(builder)
               .andExpect(status().isCreated());

        // Then
        verify(importRecipeService, times(1)).importRecipes(anyList(), anyString());
        verify(beerXMLTransformer, times(1)).convertBeerXmlRecipes(any(InputStream.class));
    }


    @Test
    public void expectBadRequestWhenNotBeerXML() throws Exception {

        // Given
        String user = "joe";
        MockMultipartFile mockMultipartFile = new MockMultipartFile("files", "domain.txt",
                "text/plain", "domain data".getBytes());

        MockMultipartHttpServletRequestBuilder builder =
          MockMvcRequestBuilders.multipart("/api/recipes/upload?user=joe")
            .file(mockMultipartFile)
            .param("user",user);

        // When
        mockMvc.perform(builder)
                .andExpect(status().isBadRequest());

        // Then
        verify(importRecipeService, times(0)).importRecipes(anyList(), anyString());
    }


    @Test
    public void expectBadRequestWhenUploadingEmptyRecipe() throws Exception {

        // Given
        String user = "joe";
        MockMultipartFile mockMultipartFile = new MockMultipartFile("files", "",
                "text/plain", "".getBytes());

        List<Recipe> recipes = new ArrayList<>();
        Recipe recipe = new Recipe();
        recipe.setId(1L);
        recipe.setName("Recipe");
        recipes.add(recipe);


        when(importRecipeService.importRecipes((anyList()), anyString())).thenReturn(recipes);
        when(beerXMLTransformer.convertBeerXmlRecipes(any())).thenReturn(recipes);

        MockMultipartHttpServletRequestBuilder builder =
          MockMvcRequestBuilders.multipart("/api/recipes/upload")
            .file(mockMultipartFile)
            .param("user",user);;

        // When
        mockMvc.perform(builder)
                .andExpect(status().isBadRequest());

        // Then
        verify(importRecipeService, times(0)).importRecipes(anyList(), anyString());
        verify(beerXMLTransformer, times(0)).convertBeerXmlRecipes(any(InputStream.class));

    }

    @Test
    public void expectBadRequestWhenRecipeCannotBeParsed() throws Exception {

        // Given
        String user = "joe";
        MockMultipartFile mockMultipartFile = new MockMultipartFile("files", "myrecipe.xml",
                "text/plain", "domain data".getBytes());

        List<Recipe> recipes = new ArrayList<>();
        Recipe recipe = new Recipe();
        recipe.setId(1L);
        recipe.setName("Recipe");
        recipes.add(recipe);


        when(importRecipeService.importRecipes((anyList()), anyString())).thenReturn(recipes);
        when(beerXMLTransformer.convertBeerXmlRecipes(any())).thenThrow(new BeerXMLParserException());

        MockMultipartHttpServletRequestBuilder builder = MockMvcRequestBuilders.multipart("/api/recipes/upload")
          .file(mockMultipartFile)
          .param("user",user);

        // When
        mockMvc.perform(builder)
                .andExpect(status().isBadRequest());

        // Then
        verify(importRecipeService, times(0)).importRecipes(anyList(), anyString());
        verify(beerXMLTransformer, times(1)).convertBeerXmlRecipes(any(InputStream.class));
    }

}
