package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record HerbRequest(
        @NotBlank @Size(max = 120) String commonName,
        @NotBlank @Size(max = 180) String scientificName,
        @NotNull PlantType plantType,
        @NotBlank @Size(max = 3000) String description,
        @Size(max = 3000) String safetySummary,
        @Size(max = 2048) String imageUrl,
        @Size(max = 2048) String primarySourceUrl,
        Set<@Positive Long> useCaseIds) {
}
