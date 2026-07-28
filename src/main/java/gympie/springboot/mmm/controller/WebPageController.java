package gympie.springboot.mmm.controller;

import gympie.springboot.mmm.dto.HerbForm;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.dto.RegistrationForm;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.exception.RegistrationException;
import gympie.springboot.mmm.service.HerbService;
import gympie.springboot.mmm.service.RegistrationService;
import gympie.springboot.mmm.service.RecipeService;
import gympie.springboot.mmm.service.UseCaseService;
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
    private final UseCaseService useCaseService;
    private final RecipeService recipeService;
    private final RegistrationService registrationService;

    public WebPageController(HerbService herbService, UseCaseService useCaseService, RecipeService recipeService,
                             RegistrationService registrationService) {
        this.herbService = herbService;
        this.useCaseService = useCaseService;
        this.recipeService = recipeService;
        this.registrationService = registrationService;
    }

    @ModelAttribute
    public void addCurrentUser(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean signedIn = authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        model.addAttribute("currentUsername", signedIn ? authentication.getName() : null);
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
    public String login() { return "login"; }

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

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/admin/herbs/new")
    public String newHerb(Model model) {
        populateHerbForm(model, new HerbForm(), "Create herb", "/admin/herbs");
        return "herbs/form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/admin/herbs")
    public String createHerb(@Valid @ModelAttribute("herb") HerbForm herb, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Create herb", "/admin/herbs");
            return "herbs/form";
        }
        HerbResponse created = herbService.create(herb.toRequest());
        return "redirect:/herbs/" + created.id();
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
        if (bindingResult.hasErrors()) {
            populateHerbForm(model, herb, "Edit herb", "/admin/herbs/" + id);
            return "herbs/form";
        }
        herbService.update(id, herb.toRequest());
        return "redirect:/herbs/" + id;
    }

    private void populateHerbForm(Model model, HerbForm herb, String title, String action) {
        model.addAttribute("herb", herb);
        model.addAttribute("useCases", useCaseService.findAll());
        model.addAttribute("plantTypes", Arrays.asList(PlantType.values()));
        model.addAttribute("herbCategories", Arrays.asList(HerbCategory.values()));
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }
}
