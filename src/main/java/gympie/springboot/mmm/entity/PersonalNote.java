package gympie.springboot.mmm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "personal_notes")
public class PersonalNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private AppUser author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "herb_id", nullable = false)
    private Herb herb;

    @Column(nullable = false, length = 3000)
    private String content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected PersonalNote() {
    }

    public PersonalNote(AppUser author, Herb herb, String content) {
        this.author = author;
        this.herb = herb;
        this.content = content;
    }

    @PrePersist
    void setCreatedAt() {
        createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public AppUser getAuthor() { return author; }
    public Herb getHerb() { return herb; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }

    public void updateContent(String content) { this.content = content; }
    public void changeHerb(Herb herb) { this.herb = herb; }
}
