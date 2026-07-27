package gympie.springboot.mmm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NoteRequest(
        @NotNull @Positive Long herbId,
        @NotBlank @Size(max = 3000) String content) {
}
