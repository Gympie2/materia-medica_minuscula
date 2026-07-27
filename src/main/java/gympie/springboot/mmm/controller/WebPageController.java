package gympie.springboot.mmm.controller;

import gympie.springboot.mmm.dto.HerbForm;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.service.HerbService;
import gympie.springboot.mmm.service.RecipeService;
import gympie.springboot.mmm.service.UseCaseService;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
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

    public WebPageController(HerbService herbService, UseCaseService useCaseService, RecipeService recipeService) {
        this.herbService = herbService;
        this.useCaseService = useCaseService;
        this.recipeService = recipeService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("herbCount", herbService.findAll(null, null).size());
        model.addAttribute("recipeCount", recipeService.findAll().size());
        return "home";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/access-denied")
    public String accessDenied() { return "error/access-denied"; }

    @GetMapping("/herbs")
    public String herbs(@RequestParam(required = false) String search,
                        @RequestParam(required = false) PlantType plantType, Model model) {
        model.addAttribute("herbs", herbService.findAll(search, plantType));
        model.addAttribute("plantTypes", Arrays.asList(PlantType.values()));
        model.addAttribute("search", search);
        model.addAttribute("selectedPlantType", plantType);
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
        model.addAttribute("formTitle", title);
        model.addAttribute("formAction", action);
    }
}
