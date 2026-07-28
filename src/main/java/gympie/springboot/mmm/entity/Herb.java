package gympie.springboot.mmm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "herbs")
public class Herb {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String commonName;

    @Column(nullable = false, unique = true, length = 180)
    private String scientificName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PlantType plantType;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private HerbCategory category = HerbCategory.REMEDIAL;

    @Column(nullable = false, length = 3000)
    private String description;

    @Column(length = 3000)
    private String safetySummary;

    @Column(length = 2048)
    private String imageUrl;

    @Column(length = 500)
    private String imageCredit;

    @Column(length = 2048)
    private String imageCreditUrl;

    @Column(length = 2048)
    private String primarySourceUrl;

    @ManyToMany
    @JoinTable(name = "herb_use_cases",
            joinColumns = @JoinColumn(name = "herb_id"),
            inverseJoinColumns = @JoinColumn(name = "use_case_id"))
    private Set<UseCase> useCases = new LinkedHashSet<>();

    @ManyToMany(mappedBy = "herbs")
    private Set<RemedyRecipe> recipes = new LinkedHashSet<>();

    @OneToMany(mappedBy = "herb")
    private Set<PersonalNote> notes = new LinkedHashSet<>();

    protected Herb() {
    }

    public Herb(String commonName, String scientificName, PlantType plantType, String description,
                String safetySummary, String imageUrl, String imageCredit, String imageCreditUrl,
                String primarySourceUrl) {
        this(commonName, scientificName, plantType, HerbCategory.REMEDIAL, description, safetySummary, imageUrl,
                imageCredit, imageCreditUrl, primarySourceUrl);
    }

    public Herb(String commonName, String scientificName, PlantType plantType, HerbCategory category,
                String description, String safetySummary, String imageUrl, String imageCredit, String imageCreditUrl,
                String primarySourceUrl) {
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.plantType = plantType;
        this.category = category == null ? HerbCategory.REMEDIAL : category;
        this.description = description;
        this.safetySummary = safetySummary;
        this.imageUrl = imageUrl;
        this.imageCredit = imageCredit;
        this.imageCreditUrl = imageCreditUrl;
        this.primarySourceUrl = primarySourceUrl;
    }

    public Long getId() { return id; }
    public String getCommonName() { return commonName; }
    public String getScientificName() { return scientificName; }
    public PlantType getPlantType() { return plantType; }
    public HerbCategory getCategory() { return category == null ? HerbCategory.REMEDIAL : category; }
    public boolean hasCategory() { return category != null; }
    public String getDescription() { return description; }
    public String getSafetySummary() { return safetySummary; }
    public String getImageUrl() { return imageUrl; }
    public String getImageCredit() { return imageCredit; }
    public String getImageCreditUrl() { return imageCreditUrl; }
    public String getPrimarySourceUrl() { return primarySourceUrl; }
    public Set<UseCase> getUseCases() { return useCases; }
    public Set<RemedyRecipe> getRecipes() { return recipes; }

    public void update(String commonName, String scientificName, PlantType plantType, String description,
                       String safetySummary, String imageUrl, String imageCredit, String imageCreditUrl,
                       String primarySourceUrl) {
        update(commonName, scientificName, plantType, HerbCategory.REMEDIAL, description, safetySummary, imageUrl,
                imageCredit, imageCreditUrl, primarySourceUrl);
    }

    public void update(String commonName, String scientificName, PlantType plantType, HerbCategory category,
                       String description, String safetySummary, String imageUrl, String imageCredit,
                       String imageCreditUrl, String primarySourceUrl) {
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.plantType = plantType;
        this.category = category == null ? HerbCategory.REMEDIAL : category;
        this.description = description;
        this.safetySummary = safetySummary;
        this.imageUrl = imageUrl;
        this.imageCredit = imageCredit;
        this.imageCreditUrl = imageCreditUrl;
        this.primarySourceUrl = primarySourceUrl;
    }

    public void setCategory(HerbCategory category) {
        this.category = category == null ? HerbCategory.REMEDIAL : category;
    }

    public void updateImageAttribution(String imageUrl, String imageCredit, String imageCreditUrl) {
        this.imageUrl = imageUrl;
        this.imageCredit = imageCredit;
        this.imageCreditUrl = imageCreditUrl;
    }

    public void replaceUseCases(Set<UseCase> newUseCases) {
        this.useCases.clear();
        this.useCases.addAll(newUseCases);
    }

    public void removeUseCase(UseCase useCase) {
        this.useCases.remove(useCase);
    }
}
