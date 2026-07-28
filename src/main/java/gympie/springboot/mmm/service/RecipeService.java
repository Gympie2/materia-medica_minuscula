package gympie.springboot.mmm.service;

import gympie.springboot.mmm.dto.RecipeRequest;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.entity.AppUser;
import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.RemedyRecipe;
import gympie.springboot.mmm.exception.ForbiddenOperationException;
import gympie.springboot.mmm.exception.ResourceNotFoundException;
import gympie.springboot.mmm.mapper.CatalogMapper;
import gympie.springboot.mmm.repository.AppUserRepository;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.RemedyRecipeRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RecipeService {

    private final RemedyRecipeRepository recipeRepository;
    private final HerbRepository herbRepository;
    private final AppUserRepository userRepository;

    public RecipeService(RemedyRecipeRepository recipeRepository, HerbRepository herbRepository,
                         AppUserRepository userRepository) {
        this.recipeRepository = recipeRepository;
        this.herbRepository = herbRepository;
        this.userRepository = userRepository;
    }

    public List<RecipeResponse> findAll() {
        return recipeRepository.findAllByOrderByTitleAsc().stream().map(CatalogMapper::toResponse).toList();
    }

    public RecipeResponse findById(Long id) {
        return CatalogMapper.toResponse(getRecipe(id));
    }

    public List<RecipeResponse> findMine(String username) {
        return recipeRepository.findByAuthorUsernameOrderByTitleAsc(username).stream().map(CatalogMapper::toResponse).toList();
    }

    public RecipeResponse findForEditor(Long id, String username, boolean admin) {
        RemedyRecipe recipe = getRecipe(id);
        assertOwnerOrAdmin(recipe, username, admin);
        return CatalogMapper.toResponse(recipe);
    }

    @Transactional
    public RecipeResponse create(RecipeRequest request, String username) {
        RemedyRecipe recipe = new RemedyRecipe(request.title().trim(), request.summary().trim(),
                request.preparation().trim(), request.servingGuidance(), request.safetyNotes().trim(), request.sourceUrl(),
                getUser(username), resolveHerbs(request.herbIds()));
        return CatalogMapper.toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public RecipeResponse update(Long id, RecipeRequest request, String username, boolean admin) {
        RemedyRecipe recipe = getRecipe(id);
        assertOwnerOrAdmin(recipe, username, admin);
        recipe.update(request.title().trim(), request.summary().trim(), request.preparation().trim(),
                request.servingGuidance(), request.safetyNotes().trim(), request.sourceUrl(), resolveHerbs(request.herbIds()));
        return CatalogMapper.toResponse(recipeRepository.save(recipe));
    }

    @Transactional
    public void delete(Long id, String username, boolean admin) {
        RemedyRecipe recipe = getRecipe(id);
        assertOwnerOrAdmin(recipe, username, admin);
        recipeRepository.delete(recipe);
    }

    private RemedyRecipe getRecipe(Long id) {
        return recipeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recipe", id));
    }

    private AppUser getUser(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User", username));
    }

    private Set<Herb> resolveHerbs(Set<Long> ids) {
        Set<Herb> herbs = new LinkedHashSet<>();
        for (Long id : ids) {
            herbs.add(herbRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Herb", id)));
        }
        return herbs;
    }

    private void assertOwnerOrAdmin(RemedyRecipe recipe, String username, boolean admin) {
        if (!admin && !recipe.getAuthor().getUsername().equals(username)) {
            throw new ForbiddenOperationException("You may only change recipes you created.");
        }
    }
}
