package gympie.springboot.mmm.dto;

import java.time.Instant;

public record NoteResponse(Long id, Long herbId, String herbName, String content, Instant createdAt) {
}
