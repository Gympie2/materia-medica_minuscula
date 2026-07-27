package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.EvidenceLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UseCaseRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 120) String effect,
        @NotBlank @Size(max = 1500) String description,
        @NotEmpty Set<@NotBlank @Size(max = 80) String> organs,
        @NotNull EvidenceLevel evidenceLevel,
        @Size(max = 2048) String sourceUrl) {
}
