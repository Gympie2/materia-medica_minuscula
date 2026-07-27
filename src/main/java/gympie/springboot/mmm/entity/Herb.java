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

    @Column(nullable = false, length = 3000)
    private String description;

    @Column(length = 3000)
    private String safetySummary;

    @Column(length = 2048)
    private String imageUrl;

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
                String safetySummary, String imageUrl, String primarySourceUrl) {
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.plantType = plantType;
        this.description = description;
        this.safetySummary = safetySummary;
        this.imageUrl = imageUrl;
        this.primarySourceUrl = primarySourceUrl;
    }

    public Long getId() { return id; }
    public String getCommonName() { return commonName; }
    public String getScientificName() { return scientificName; }
    public PlantType getPlantType() { return plantType; }
    public String getDescription() { return description; }
    public String getSafetySummary() { return safetySummary; }
    public String getImageUrl() { return imageUrl; }
    public String getPrimarySourceUrl() { return primarySourceUrl; }
    public Set<UseCase> getUseCases() { return useCases; }
    public Set<RemedyRecipe> getRecipes() { return recipes; }

    public void update(String commonName, String scientificName, PlantType plantType, String description,
                       String safetySummary, String imageUrl, String primarySourceUrl) {
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.plantType = plantType;
        this.description = description;
        this.safetySummary = safetySummary;
        this.imageUrl = imageUrl;
        this.primarySourceUrl = primarySourceUrl;
    }

    public void replaceUseCases(Set<UseCase> newUseCases) {
        this.useCases.clear();
        this.useCases.addAll(newUseCases);
    }

    public void removeUseCase(UseCase useCase) {
        this.useCases.remove(useCase);
    }
}
