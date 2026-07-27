package gympie.springboot.mmm.controller.api;

import gympie.springboot.mmm.dto.RecipeRequest;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.service.RecipeService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeApiController {
    private final RecipeService recipeService;

    public RecipeApiController(RecipeService recipeService) { this.recipeService = recipeService; }

    @GetMapping
    public List<RecipeResponse> findAll() { return recipeService.findAll(); }

    @GetMapping("/{id}")
    public RecipeResponse findById(@PathVariable Long id) { return recipeService.findById(id); }

    @PostMapping
    public ResponseEntity<RecipeResponse> create(@Valid @RequestBody RecipeRequest request, Authentication authentication) {
        RecipeResponse created = recipeService.create(request, authentication.getName());
        return ResponseEntity.created(URI.create("/api/recipes/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public RecipeResponse update(@PathVariable Long id, @Valid @RequestBody RecipeRequest request,
                                 Authentication authentication) {
        return recipeService.update(id, request, authentication.getName(), isAdmin(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        recipeService.delete(id, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
