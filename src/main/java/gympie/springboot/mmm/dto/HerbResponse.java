package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import java.util.List;

public record HerbResponse(Long id, String commonName, String scientificName, PlantType plantType, HerbCategory category,
                           String description, String safetySummary, String imageUrl,
                           String imageCredit, String imageCreditUrl, String primarySourceUrl,
                           List<UseCaseResponse> useCases) {
}
