package gympie.springboot.mmm.dto;

import java.util.List;

public record RecipeResponse(Long id, String title, String summary, String preparation,
                             String servingGuidance, String safetyNotes, String sourceUrl,
                             String authorUsername, List<HerbSummary> herbs) {
    public record HerbSummary(Long id, String commonName, String scientificName) {
    }
}
