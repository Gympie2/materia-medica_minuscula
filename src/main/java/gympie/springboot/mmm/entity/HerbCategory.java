package gympie.springboot.mmm.entity;

/**
 * A browsing label for the catalogue. It is deliberately not a conservation
 * assessment or a statement that a plant is safe to ingest.
 */
public enum HerbCategory {
    COMMON("Common plants"),
    RARE("Rare & uncommon"),
    REMEDIAL("Remedial context"),
    POISONOUS("Poisonous / high caution");

    private final String label;

    HerbCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
