package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import java.util.List;

public record HerbResponse(Long id, String commonName, String scientificName, PlantType plantType,
                           String description, String safetySummary, String imageUrl,
                           String primarySourceUrl, List<UseCaseResponse> useCases) {
}
