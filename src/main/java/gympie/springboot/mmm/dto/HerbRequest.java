package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.hibernate.validator.constraints.URL;

public record HerbRequest(
        @NotBlank @Size(max = 120) String commonName,
        @NotBlank @Size(max = 180) String scientificName,
        @NotNull PlantType plantType,
        @NotNull HerbCategory category,
        @NotBlank @Size(max = 3000) String description,
        @NotBlank @Size(max = 3000) String safetySummary,
        @NotBlank @Size(max = 2048) @ImageLocation String imageUrl,
        @NotBlank @Size(max = 500) String imageCredit,
        @NotBlank @Size(max = 2048) @URL String imageCreditUrl,
        @NotBlank @Size(max = 2048) @URL String primarySourceUrl,
        @NotEmpty Set<@Positive Long> useCaseIds) {
}
