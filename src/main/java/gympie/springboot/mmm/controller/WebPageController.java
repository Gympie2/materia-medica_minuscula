package gympie.springboot.mmm.controller;

import gympie.springboot.mmm.dto.AdminUserCreateForm;
import gympie.springboot.mmm.dto.AdminUserUpdateForm;
import gympie.springboot.mmm.dto.HerbForm;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.dto.NoteForm;
import gympie.springboot.mmm.dto.NoteResponse;
import gympie.springboot.mmm.dto.RegistrationForm;
import gympie.springboot.mmm.dto.RecipeForm;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.entity.Role;
import gympie.springboot.mmm.exception.ForbiddenOperationException;
import gympie.springboot.mmm.exception.ImageUploadException;
import gympie.springboot.mmm.exception.RegistrationException;
import gympie.springboot.mmm.exception.ResourceConflictException;
import gympie.springboot.mmm.service.HerbService;
import gympie.springboot.mmm.service.ImageUploadService;
import gympie.springboot.mmm.service.NoteService;
import gympie.springboot.mmm.service.RegistrationService;
import gympie.springboot.mmm.service.RecipeService;
import gympie.springboot.mmm.service.UseCaseService;
import gympie.springboot.mmm.service.UserManagementService;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebPageController {
    private final HerbService herbService;
    private final ImageUploadService imageUploadService;
    private final UseCaseService useCaseService;
    private final RecipeService recipeService;
    private final RegistrationService registrationService;
    private final UserManagementService userManagementService;
    private final NoteService noteService;

    public WebPageController(HerbService herbService, ImageUploadService imageUploadService, UseCaseService useCaseService, RecipeService recipeService,
                             RegistrationService registrationService, UserManagementService userManagementService,
                             NoteService noteService) {
        this.herbService = herbService;
        this.imageUploadService = imageUploadService;
        this.useCaseService = useCaseService;
        this.recipeService = recipeService;
        this.registrationService = registrationService;
        this.userManagementService = userManagementService;
        this.noteService = noteService;
    }

    @ModelAttribute
    public void addCurrentUser(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        model.addAttribute("currentUsername", signedIn ? authentication.getName() : null);
        model.addAttribute("isAdmin", signedIn && isAdmin(authentication));
    }

    @GetMapping("/")
    public String home(Model model) {
        List<HerbResponse> herbs = herbService.findAll(null, null, null);
        model.addAttribute("herbCount", herbs.size());
        model.addAttribute("recipeCount", recipeService.findAll().size());
        model.addAttribute("featuredHerbs", herbs.stream().limit(3).toList());
        return "home";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error, Model model) {
        String message = switch (error == null ? "" : error) {
            case "email" -> "The email is incorrect";
            case "username" -> "The username is incorrect";
            case "password" -> "The password is incorrect";
            default -> null;
        };
        model.addAttribute("loginError", message);
        return "login";
    }

    @GetMapping("/signup")
    public String signup(Model model) {
        if (!model.containsAttribute("registration")) {
            model.addAttribute("registration", new RegistrationForm());
        }
        return "signup";
    }

    @PostMapping("/signup")
    public String register(@Valid @ModelAttribute("registration") RegistrationForm registration,
                           BindingResult bindingResult) {
        if (!Objects.equals(registration.getPassword(), registration.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match.");
        }
        if (bindingResult.hasErrors()) {
            return "signup";
        }
        try {
            registrationService.register(registration);
        } catch (RegistrationException exception) {
            bindingResult.reject("registration", exception.getMessage());
            return "signup";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/access-denied")
    public String accessDenied() { return "error/access-denied"; }

    @GetMapping("/sources")
    public String sources() { return "sources"; }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/profile")
    public String profile() { return "profile"; }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/my-records")
    public String myRecords(Authentication authentication, Model model) {
        String username = usernameOf(authentication);
        model.addAttribute("recipes", recipeService.findMine(username));
        model.addAttribute("notes", noteService.findMine(username));
        return "records/list";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/my-recipes/new")
    public String newRecipe(Model model) {
        populateRecipeForm(model, new RecipeForm(), "Create remedy record", "/my-recipes");
        return "records/recipe-form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-recipes")
    public String createRecipe(@Valid @ModelAttribute("recipe") RecipeForm recipe, BindingResult bindingResult,
                               Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            populateRecipeForm(model, recipe, "Create remedy record", "/my-recipes");
            return "records/recipe-form";
        }
        recipeService.create(recipe.toRequest(), authentication.getName());
        return "redirect:/my-records?recipeCreated";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/my-recipes/{id}/edit")
    public String editRecipe(@PathVariable Long id, Authentication authentication, Model model) {
        RecipeResponse recipe = recipeService.findForEditor(id, authentication.getName(), isAdmin(authentication));
        populateRecipeForm(model, RecipeForm.from(recipe), "Edit remedy record", "/my-recipes/" + id);
        return "records/recipe-form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-recipes/{id}")
    public String updateRecipe(@PathVariable Long id, @Valid @ModelAttribute("recipe") RecipeForm recipe,
                               BindingResult bindingResult, Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            populateRecipeForm(model, recipe, "Edit remedy record", "/my-recipes/" + id);
            return "records/recipe-form";
        }
        recipeService.update(id, recipe.toRequest(), authentication.getName(), isAdmin(authentication));
        return "redirect:/my-records?recipeUpdated";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-recipes/{id}/delete")
    public String deleteRecipe(@PathVariable Long id, Authentication authentication) {
        recipeService.delete(id, authentication.getName(), isAdmin(authentication));
        return "redirect:/my-records?recipeDeleted";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/my-notes/new")
    public String newNote(Model model) {
        populateNoteForm(model, new NoteForm(), "Create personal note", "/my-notes");
        return "records/note-form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-notes")
    public String createNote(@Valid @ModelAttribute("note") NoteForm note, BindingResult bindingResult,
                             Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            populateNoteForm(model, note, "Create personal note", "/my-notes");
            return "records/note-form";
        }
        noteService.create(note.toRequest(), authentication.getName());
        return "redirect:/my-records?noteCreated";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/my-notes/{id}/edit")
    public String editNote(@PathVariable Long id, Authentication authentication, Model model) {
        NoteResponse note = noteService.findForEditor(id, authentication.getName(), isAdmin(authentication));
        populateNoteForm(model, NoteForm.from(note), "Edit personal note", "/my-notes/" + id);
        return "records/note-form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-notes/{id}")
    public String updateNote(@PathVariable Long id, @Valid @ModelAttribute("note") NoteForm note,
                             BindingResult bindingResult, Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            populateNoteForm(model, note, "Edit personal note", "/my-notes/" + id);
            return "records/note-form";
        }
        noteService.update(id, note.toRequest(), authentication.getName(), isAdmin(authentication));
        return "redirect:/my-records?noteUpdated";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/my-notes/{id}/delete")
    public String deleteNote(@PathVariable Long id, Authentication authentication) {
        noteService.delete(id, authentication.getName(), isAdmin(authentication));
        return "redirect:/my-records?noteDeleted";
    }

    @GetMapping("/herbs")
    public String herbs(@RequestParam(required = false) String search,
                        @RequestParam(required = false) PlantType plantType,
                        @RequestParam(required = false) HerbCategory category, Model model) {
        model.addAttribute("herbs", herbService.findAll(search, plantType, category));
        model.addAttribute("plantTypes", Arrays.asList(PlantType.values()));
        model.addAttribute("herbCategories", Arrays.asList(HerbCategory.values()));
        model.addAttribute("search", search);
        model.addAttribute("selectedPlantType", plantType);
        model.addAttribute("selectedCategory", category);
        return "herbs/list";
    }

    @GetMapping("/herbs/{id}")
    public String herbDetail(@PathVariable Long id, Model model) {
        model.addAttribute("herb", herbService.findById(id));
        return "herbs/detail";
    }

    @GetMapping("/remedies")
    public String remedies(Model model) {
        List<RecipeResponse> recipes = recipeService.findAll();
        model.addAttribute("recipes", recipes);
        return "remedies/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/herbs/new")
    public String newHerb(Model model) {
        populateHerbForm(model, new HerbForm(), "Create herb", "/admin/herbs");
        return "herbs/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/herbs")
    public String createHerb(@Valid @ModelAttribute("herb") HerbForm herb, BindingResult bindingResult, Model model) {
        validateImageSource(herb, bindingResult);
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Create herb", "/admin/herbs");
            return "herbs/form";
        }
        String uploadedImageUrl = storeSelectedImage(herb, bindingResult);
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Create herb", "/admin/herbs");
            return "herbs/form";
        }
        try {
            HerbResponse created = herbService.create(herb.toRequest());
            return "redirect:/herbs/" + created.id();
        } catch (RuntimeException exception) {
            if (uploadedImageUrl != null) {
                imageUploadService.deleteManagedImage(uploadedImageUrl);
            }
            throw exception;
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/herbs/{id}/edit")
    public String editHerb(@PathVariable Long id, Model model) {
        populateHerbForm(model, HerbForm.from(herbService.findById(id)), "Edit herb", "/admin/herbs/" + id);
        return "herbs/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/herbs/{id}")
    public String updateHerb(@PathVariable Long id, @Valid @ModelAttribute("herb") HerbForm herb,
                             BindingResult bindingResult, Model model) {
        validateImageSource(herb, bindingResult);
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Edit herb", "/admin/herbs/" + id);
            return "herbs/form";
        }
        HerbResponse existing = herbService.findById(id);
        String uploadedImageUrl = storeSelectedImage(herb, bindingResult);
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Edit herb", "/admin/herbs/" + id);
            return "herbs/form";
        }
        try {
            HerbResponse updated = herbService.update(id, herb.toRequest());
            if (uploadedImageUrl != null || !Objects.equals(existing.imageUrl(), updated.imageUrl())) {
                imageUploadService.deleteManagedImage(existing.imageUrl());
            }
            return "redirect:/herbs/" + id;
        } catch (RuntimeException exception) {
            if (uploadedImageUrl != null) {
                imageUploadService.deleteManagedImage(uploadedImageUrl);
            }
            throw exception;
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userManagementService.findAll());
        return "admin/users/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users/new")
    public String newUser(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new AdminUserCreateForm());
        }
        model.addAttribute("roles", Arrays.asList(Role.values()));
        return "admin/users/create";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/users")
    public String createUser(@Valid @ModelAttribute("user") AdminUserCreateForm user, BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", Arrays.asList(Role.values()));
            return "admin/users/create";
        }
        try {
            userManagementService.create(user.toRequest());
        } catch (ResourceConflictException exception) {
            bindingResult.reject("user", exception.getMessage());
            model.addAttribute("roles", Arrays.asList(Role.values()));
            return "admin/users/create";
        }
        return "redirect:/admin/users?created";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("managedUser", userManagementService.findById(id));
        model.addAttribute("user", AdminUserUpdateForm.from(userManagementService.findById(id)));
        model.addAttribute("roles", Arrays.asList(Role.values()));
        return "admin/users/edit";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/users/{id}")
    public String updateUser(@PathVariable Long id, @Valid @ModelAttribute("user") AdminUserUpdateForm user,
                             BindingResult bindingResult, Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("managedUser", userManagementService.findById(id));
            model.addAttribute("roles", Arrays.asList(Role.values()));
            return "admin/users/edit";
        }
        try {
            userManagementService.update(id, user.toRequest(), authentication.getName());
        } catch (ResourceConflictException | ForbiddenOperationException exception) {
            bindingResult.reject("user", exception.getMessage());
            model.addAttribute("managedUser", userManagementService.findById(id));
            model.addAttribute("roles", Arrays.asList(Role.values()));
            return "admin/users/edit";
        }
        return "redirect:/admin/users?updated";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Authentication authentication,
                             org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            userManagementService.delete(id, authentication.getName());
            redirectAttributes.addAttribute("deleted", "");
        } catch (ForbiddenOperationException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    private void populateHerbForm(Model model, HerbForm herb, String title, String action) {
        model.addAttribute("herb", herb);
        model.addAttribute("useCases", useCaseService.findAll());
        model.addAttribute("plantTypes", Arrays.asList(PlantType.values()));
        model.addAttribute("herbCategories", Arrays.asList(HerbCategory.values()));
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }

    private void validateImageSource(HerbForm herb, BindingResult bindingResult) {
        boolean hasImageUrl = herb.getImageUrl() != null && !herb.getImageUrl().isBlank();
        boolean hasUploadedImage = herb.getImageFile() != null && !herb.getImageFile().isEmpty();
        if (!hasImageUrl && !hasUploadedImage) {
            bindingResult.rejectValue("imageUrl", "image.required", "Enter an image URL or choose an image file.");
        }
    }

    private String storeSelectedImage(HerbForm herb, BindingResult bindingResult) {
        if (herb.getImageFile() == null || herb.getImageFile().isEmpty()) {
            return null;
        }
        try {
            String imageUrl = imageUploadService.store(herb.getImageFile());
            herb.setImageUrl(imageUrl);
            return imageUrl;
        } catch (ImageUploadException exception) {
            bindingResult.rejectValue("imageFile", "image.upload", exception.getMessage());
            return null;
        }
    }

    private void populateRecipeForm(Model model, RecipeForm recipe, String title, String action) {
        model.addAttribute("recipe", recipe);
        model.addAttribute("herbs", herbService.findAll(null, null, null));
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }

    private void populateNoteForm(Model model, NoteForm note, String title, String action) {
        model.addAttribute("note", note);
        model.addAttribute("herbs", herbService.findAll(null, null, null));
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private String usernameOf(Authentication authentication) {
        if (authentication != null) {
            return authentication.getName();
        }
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
