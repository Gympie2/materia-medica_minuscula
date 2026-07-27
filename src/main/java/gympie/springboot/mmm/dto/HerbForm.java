package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

public class HerbForm {
    @NotBlank @Size(max = 120)
    private String commonName;
    @NotBlank @Size(max = 180)
    private String scientificName;
    @NotNull
    private PlantType plantType;
    @NotBlank @Size(max = 3000)
    private String description;
    @Size(max = 3000)
    private String safetySummary;
    @Size(max = 2048)
    private String imageUrl;
    @Size(max = 2048)
    private String primarySourceUrl;
    private Set<Long> useCaseIds = new LinkedHashSet<>();

    public static HerbForm from(HerbResponse herb) {
        HerbForm form = new HerbForm();
        form.commonName = herb.commonName();
        form.scientificName = herb.scientificName();
        form.plantType = herb.plantType();
        form.description = herb.description();
        form.safetySummary = herb.safetySummary();
        form.imageUrl = herb.imageUrl();
        form.primarySourceUrl = herb.primarySourceUrl();
        herb.useCases().forEach(useCase -> form.useCaseIds.add(useCase.id()));
        return form;
    }

    public HerbRequest toRequest() {
        return new HerbRequest(commonName, scientificName, plantType, description, safetySummary, imageUrl,
                primarySourceUrl, useCaseIds);
    }

    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }
    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }
    public PlantType getPlantType() { return plantType; }
    public void setPlantType(PlantType plantType) { this.plantType = plantType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSafetySummary() { return safetySummary; }
    public void setSafetySummary(String safetySummary) { this.safetySummary = safetySummary; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getPrimarySourceUrl() { return primarySourceUrl; }
    public void setPrimarySourceUrl(String primarySourceUrl) { this.primarySourceUrl = primarySourceUrl; }
    public Set<Long> getUseCaseIds() { return useCaseIds; }
    public void setUseCaseIds(Set<Long> useCaseIds) { this.useCaseIds = useCaseIds == null ? new LinkedHashSet<>() : useCaseIds; }
}
