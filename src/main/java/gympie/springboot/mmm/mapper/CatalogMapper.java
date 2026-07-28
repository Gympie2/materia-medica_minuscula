package gympie.springboot.mmm.mapper;

import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.dto.NoteResponse;
import gympie.springboot.mmm.dto.RecipeResponse;
import gympie.springboot.mmm.dto.UseCaseResponse;
import gympie.springboot.mmm.dto.UserAccountResponse;
import gympie.springboot.mmm.entity.AppUser;
import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.PersonalNote;
import gympie.springboot.mmm.entity.RemedyRecipe;
import gympie.springboot.mmm.entity.UseCase;
import java.util.Comparator;
import java.util.List;

public final class CatalogMapper {

    private CatalogMapper() {
    }

    public static UseCaseResponse toResponse(UseCase useCase) {
        return new UseCaseResponse(useCase.getId(), useCase.getName(), useCase.getEffect(),
                useCase.getDescription(), useCase.getOrgans(), useCase.getEvidenceLevel(), useCase.getSourceUrl());
    }

    public static HerbResponse toResponse(Herb herb) {
        List<UseCaseResponse> useCases = herb.getUseCases().stream()
                .sorted(Comparator.comparing(UseCase::getName))
                .map(CatalogMapper::toResponse)
                .toList();
        return new HerbResponse(herb.getId(), herb.getCommonName(), herb.getScientificName(), herb.getPlantType(), herb.getCategory(),
                herb.getDescription(), herb.getSafetySummary(), herb.getImageUrl(), herb.getImageCredit(),
                herb.getImageCreditUrl(), herb.getPrimarySourceUrl(), useCases);
    }

    public static RecipeResponse toResponse(RemedyRecipe recipe) {
        List<RecipeResponse.HerbSummary> herbs = recipe.getHerbs().stream()
                .sorted(Comparator.comparing(Herb::getCommonName))
                .map(herb -> new RecipeResponse.HerbSummary(herb.getId(), herb.getCommonName(), herb.getScientificName()))
                .toList();
        return new RecipeResponse(recipe.getId(), recipe.getTitle(), recipe.getSummary(), recipe.getPreparation(),
                recipe.getServingGuidance(), recipe.getSafetyNotes(), recipe.getSourceUrl(),
                recipe.getAuthor().getUsername(), herbs);
    }

    public static NoteResponse toResponse(PersonalNote note) {
        return new NoteResponse(note.getId(), note.getHerb().getId(), note.getHerb().getCommonName(),
                note.getContent(), note.getCreatedAt());
    }

    public static UserAccountResponse toResponse(AppUser user) {
        return new UserAccountResponse(user.getId(), user.getUsername(), user.getDisplayName(), user.getEmail(),
                java.util.Set.copyOf(user.getRoles()));
    }
}
