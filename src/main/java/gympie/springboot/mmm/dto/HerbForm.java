package gympie.springboot.mmm.dto;

import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;
import org.hibernate.validator.constraints.URL;
import org.springframework.web.multipart.MultipartFile;

public class HerbForm {
    @NotBlank @Size(max = 120)
    private String commonName;
    @NotBlank @Size(max = 180)
    private String scientificName;
    @NotNull
    private PlantType plantType;
    @NotNull
    private HerbCategory category;
    @NotBlank @Size(max = 3000)
    private String description;
    @NotBlank @Size(max = 3000)
    private String safetySummary;
    @Size(max = 2048) @ImageLocation
    private String imageUrl;
    private MultipartFile imageFile;
    @NotBlank @Size(max = 500)
    private String imageCredit;
    @NotBlank @Size(max = 2048) @URL
    private String imageCreditUrl;
    @NotBlank @Size(max = 2048) @URL
    private String primarySourceUrl;
    @NotEmpty(message = "Choose at least one related use.")
    private Set<Long> useCaseIds = new LinkedHashSet<>();

    public static HerbForm from(HerbResponse herb) {
        HerbForm form = new HerbForm();
        form.commonName = herb.commonName();
        form.scientificName = herb.scientificName();
        form.plantType = herb.plantType();
        form.category = herb.category();
        form.description = herb.description();
        form.safetySummary = herb.safetySummary();
        form.imageUrl = herb.imageUrl();
        form.imageCredit = herb.imageCredit();
        form.imageCreditUrl = herb.imageCreditUrl();
        form.primarySourceUrl = herb.primarySourceUrl();
        herb.useCases().forEach(useCase -> form.useCaseIds.add(useCase.id()));
        return form;
    }

    public HerbRequest toRequest() {
        return new HerbRequest(commonName, scientificName, plantType, category, description, safetySummary, imageUrl,
                imageCredit, imageCreditUrl, primarySourceUrl, useCaseIds);
    }

    public String getCommonName() { return commonName; }
    public void setCommonName(String commonName) { this.commonName = commonName; }
    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }
    public PlantType getPlantType() { return plantType; }
    public void setPlantType(PlantType plantType) { this.plantType = plantType; }
    public HerbCategory getCategory() { return category; }
    public void setCategory(HerbCategory category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSafetySummary() { return safetySummary; }
    public void setSafetySummary(String safetySummary) { this.safetySummary = safetySummary; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public MultipartFile getImageFile() { return imageFile; }
    public void setImageFile(MultipartFile imageFile) { this.imageFile = imageFile; }
    public String getImageCredit() { return imageCredit; }
    public void setImageCredit(String imageCredit) { this.imageCredit = imageCredit; }
    public String getImageCreditUrl() { return imageCreditUrl; }
    public void setImageCreditUrl(String imageCreditUrl) { this.imageCreditUrl = imageCreditUrl; }
    public String getPrimarySourceUrl() { return primarySourceUrl; }
    public void setPrimarySourceUrl(String primarySourceUrl) { this.primarySourceUrl = primarySourceUrl; }
    public Set<Long> getUseCaseIds() { return useCaseIds; }
    public void setUseCaseIds(Set<Long> useCaseIds) { this.useCaseIds = useCaseIds == null ? new LinkedHashSet<>() : useCaseIds; }

}
