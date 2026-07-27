package gympie.springboot.mmm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record RecipeRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 1500) String summary,
        @NotBlank @Size(max = 5000) String preparation,
        @Size(max = 1000) String servingGuidance,
        @NotBlank @Size(max = 2000) String safetyNotes,
        @Size(max = 2048) String sourceUrl,
        @NotEmpty Set<@Positive Long> herbIds) {
}
