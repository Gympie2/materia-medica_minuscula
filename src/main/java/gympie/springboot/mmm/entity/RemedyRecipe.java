package gympie.springboot.mmm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "remedy_recipes")
public class RemedyRecipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1500)
    private String summary;

    @Column(nullable = false, length = 5000)
    private String preparation;

    @Column(length = 1000)
    private String servingGuidance;

    @Column(nullable = false, length = 2000)
    private String safetyNotes;

    @Column(length = 2048)
    private String sourceUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AppUser author;

    @ManyToMany
    @JoinTable(name = "recipe_herbs",
            joinColumns = @JoinColumn(name = "recipe_id"),
            inverseJoinColumns = @JoinColumn(name = "herb_id"))
    private Set<Herb> herbs = new LinkedHashSet<>();

    protected RemedyRecipe() {
    }

    public RemedyRecipe(String title, String summary, String preparation, String servingGuidance,
                        String safetyNotes, String sourceUrl, AppUser author, Set<Herb> herbs) {
        this.title = title;
        this.summary = summary;
        this.preparation = preparation;
        this.servingGuidance = servingGuidance;
        this.safetyNotes = safetyNotes;
        this.sourceUrl = sourceUrl;
        this.author = author;
        this.herbs = new LinkedHashSet<>(herbs);
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public String getPreparation() { return preparation; }
    public String getServingGuidance() { return servingGuidance; }
    public String getSafetyNotes() { return safetyNotes; }
    public String getSourceUrl() { return sourceUrl; }
    public AppUser getAuthor() { return author; }
    public Set<Herb> getHerbs() { return herbs; }

    public void update(String title, String summary, String preparation, String servingGuidance,
                       String safetyNotes, String sourceUrl, Set<Herb> herbs) {
        this.title = title;
        this.summary = summary;
        this.preparation = preparation;
        this.servingGuidance = servingGuidance;
        this.safetyNotes = safetyNotes;
        this.sourceUrl = sourceUrl;
        this.herbs = new LinkedHashSet<>(herbs);
    }

    public void removeHerb(Herb herb) {
        herbs.remove(herb);
    }
}
