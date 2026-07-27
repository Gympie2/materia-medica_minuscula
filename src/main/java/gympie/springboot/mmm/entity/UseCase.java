package gympie.springboot.mmm.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "use_cases")
public class UseCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String effect;

    @Column(nullable = false, length = 1500)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "use_case_organs", joinColumns = @JoinColumn(name = "use_case_id"))
    @Column(name = "organ", nullable = false, length = 80)
    private Set<String> organs = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private EvidenceLevel evidenceLevel;

    @Column(length = 2048)
    private String sourceUrl;

    @ManyToMany(mappedBy = "useCases")
    private Set<Herb> herbs = new LinkedHashSet<>();

    protected UseCase() {
    }

    public UseCase(String name, String effect, String description, Set<String> organs,
                   EvidenceLevel evidenceLevel, String sourceUrl) {
        this.name = name;
        this.effect = effect;
        this.description = description;
        this.organs = new LinkedHashSet<>(organs);
        this.evidenceLevel = evidenceLevel;
        this.sourceUrl = sourceUrl;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEffect() { return effect; }
    public String getDescription() { return description; }
    public Set<String> getOrgans() { return organs; }
    public EvidenceLevel getEvidenceLevel() { return evidenceLevel; }
    public String getSourceUrl() { return sourceUrl; }
    public Set<Herb> getHerbs() { return herbs; }

    public void update(String name, String effect, String description, Set<String> organs,
                       EvidenceLevel evidenceLevel, String sourceUrl) {
        this.name = name;
        this.effect = effect;
        this.description = description;
        this.organs = new LinkedHashSet<>(organs);
        this.evidenceLevel = evidenceLevel;
        this.sourceUrl = sourceUrl;
    }
}
