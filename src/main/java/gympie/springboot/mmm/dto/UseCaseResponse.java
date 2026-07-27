package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.EvidenceLevel;
import java.util.Set;

public record UseCaseResponse(Long id, String name, String effect, String description,
                              Set<String> organs, EvidenceLevel evidenceLevel, String sourceUrl) {
}
