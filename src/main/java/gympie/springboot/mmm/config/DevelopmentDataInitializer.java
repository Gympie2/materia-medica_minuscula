package gympie.springboot.mmm.config;

import gympie.springboot.mmm.entity.AppUser;
import gympie.springboot.mmm.entity.EvidenceLevel;
import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.RemedyRecipe;
import gympie.springboot.mmm.entity.Role;
import gympie.springboot.mmm.entity.UseCase;
import gympie.springboot.mmm.repository.AppUserRepository;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.RemedyRecipeRepository;
import gympie.springboot.mmm.repository.UseCaseRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DevelopmentDataInitializer {

    private static final String ADMIN_USERNAME = "gympie22";
    private static final String ADMIN_EMAIL = "victorserduletz@gmail.com";
    private static final String ADMIN_PASSWORD = "gympieMMMbase0200";

    @Bean
    @Order(1)
    CommandLineRunner seedDevelopmentData(AppUserRepository users, UseCaseRepository useCases,
                                          HerbRepository herbs, RemedyRecipeRepository recipes,
                                          PasswordEncoder passwordEncoder) {
        return arguments -> {
            boolean containsExistingUsers = users.count() > 0;
            AppUser admin = ensureAdministrator(users, passwordEncoder);
            if (containsExistingUsers) {
                return;
            }

            UseCase calming = useCases.save(new UseCase("Calming routine", "calming", 
                    "A reported use category for relaxation-focused preparations; not a diagnosis or treatment claim.",
                    Set.of("Nervous system"), EvidenceLevel.INSUFFICIENT_EVIDENCE,
                    "https://www.nccih.nih.gov/health/herbsataglance"));
            UseCase digestive = useCases.save(new UseCase("Digestive comfort", "digestive", 
                    "A traditional use category for digestive comfort. Check the original source and safety notes.",
                    Set.of("Digestive system"), EvidenceLevel.TRADITIONAL_USE,
                    "https://tropical.theferns.info/"));
            UseCase skin = useCases.save(new UseCase("Skin care", "soothing", 
                    "A topical-care category. Suitability depends on the preparation and the individual.",
                    Set.of("Skin"), EvidenceLevel.TRADITIONAL_USE,
                    "https://www.elementalplanet.org/blog/category/Herbalism"));
            UseCase immune = useCases.save(new UseCase("Immune-system context", "immune",
                    "A source category for immune-related traditional uses and research context; it does not establish prevention or treatment.",
                    Set.of("Immune system"), EvidenceLevel.INSUFFICIENT_EVIDENCE,
                    "https://www.nccih.nih.gov/health/herbsataglance"));
            UseCase circulatory = useCases.save(new UseCase("Circulatory-system context", "circulatory",
                    "A source category for traditional or research context relating to circulation; consult a clinician for health decisions.",
                    Set.of("Circulatory system"), EvidenceLevel.INSUFFICIENT_EVIDENCE,
                    "https://www.nccih.nih.gov/health/herbsataglance"));
            UseCase liver = useCases.save(new UseCase("Liver context", "liver",
                    "A source category for liver-related traditional use and research context; it is not a treatment recommendation.",
                    Set.of("Liver"), EvidenceLevel.INSUFFICIENT_EVIDENCE,
                    "https://www.nccih.nih.gov/health/herbsataglance"));
            UseCase movement = useCases.save(new UseCase("Movement comfort", "comfort",
                    "A category for traditional musculoskeletal-comfort context, retained with its evidence level and source.",
                    Set.of("Musculoskeletal system"), EvidenceLevel.TRADITIONAL_USE,
                    "https://www.elementalplanet.org/herbs-a-z"));

            Herb chamomile = new Herb("Chamomile", "Matricaria chamomilla", PlantType.HERB,
                    "An aromatic flowering herb commonly documented in herbal preparations.",
                    "Review interactions, allergy risk, and preparation-specific cautions before use.",
                    "https://commons.wikimedia.org/wiki/Special:FilePath/Matricaria_chamomilla.jpg?width=960",
                    "C. A. M. Lindman · Public domain via Wikimedia Commons",
                    "https://commons.wikimedia.org/wiki/File:Matricaria_chamomilla.jpg",
                    "https://www.nccih.nih.gov/health/herbsataglance");
            chamomile.replaceUseCases(Set.of(calming, digestive, skin));
            herbs.save(chamomile);

            Herb ginger = new Herb("Ginger", "Zingiber officinale", PlantType.HERB,
                    "A rhizomatous flowering plant used as a culinary ingredient and in traditional preparations.",
                    "Check medication interactions and individual suitability with a qualified clinician.",
                    "https://commons.wikimedia.org/wiki/Special:FilePath/Ginger%20Root%20%28Zingiber%20officinale%29.jpg?width=960",
                    "Rubel Das · CC0 1.0 via Wikimedia Commons",
                    "https://commons.wikimedia.org/wiki/File:Ginger_Root_(Zingiber_officinale).jpg",
                    "https://www.nccih.nih.gov/health/herbsataglance");
            ginger.replaceUseCases(Set.of(digestive));
            herbs.save(ginger);

            Herb lavender = new Herb("Lavender", "Lavandula angustifolia", PlantType.SHRUB,
                    "A fragrant flowering plant often used in aromatic and topical preparations.",
                    "Essential oils are concentrated; route, dilution, and individual sensitivity matter.",
                    "https://commons.wikimedia.org/wiki/Special:FilePath/20150822Lavandula_angustifolia.jpg?width=960",
                    "AnRo0002 · CC0 1.0 via Wikimedia Commons",
                    "https://commons.wikimedia.org/wiki/File:20150822Lavandula_angustifolia.jpg",
                    "https://www.nccih.nih.gov/health/herbsataglance");
            lavender.replaceUseCases(Set.of(calming, skin));
            herbs.save(lavender);

            saveHerb(herbs, "Echinacea", "Echinacea purpurea", PlantType.HERB,
                    "A purple coneflower included in NCCIH's Herbs at a Glance reference collection.",
                    "Review allergy risk, immune-related conditions, and product-specific cautions with a qualified clinician.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(immune));
            saveHerb(herbs, "Garlic", "Allium sativum", PlantType.HERB,
                    "A bulb-forming plant widely used as food and represented in NCCIH's herb reference collection.",
                    "Concentrated supplements can interact with medicines; review a product's safety information before use.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(circulatory));
            saveHerb(herbs, "Peppermint", "Mentha × piperita", PlantType.HERB,
                    "A fragrant mint commonly used in foods and preparations, included in NCCIH's herb reference collection.",
                    "Essential oil is highly concentrated and not interchangeable with food or tea; check product-specific safety guidance.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(digestive));
            saveHerb(herbs, "Turmeric", "Curcuma longa", PlantType.HERB,
                    "A rhizomatous flowering plant used in cooking and included in NCCIH's herb reference collection.",
                    "Supplement suitability and interactions vary; seek professional advice when managing a health condition or medicines.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(movement));
            saveHerb(herbs, "Milk thistle", "Silybum marianum", PlantType.HERB,
                    "A thistle listed in NCCIH's herb reference collection and commonly discussed in liver-related research context.",
                    "Do not use a source category as a treatment plan. Review allergy risk, interactions, and clinical advice first.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(liver));
            saveHerb(herbs, "Valerian", "Valeriana officinalis", PlantType.HERB,
                    "A flowering herb included in NCCIH's herb reference collection and in traditional calming preparations.",
                    "May affect alertness and interact with sedating substances. Use reliable safety guidance and ask a clinician when unsure.",
                    "https://www.nccih.nih.gov/health/herbsataglance", Set.of(calming));
            saveHerb(herbs, "Comfrey", "Symphytum officinale", PlantType.HERB,
                    "A perennial herb with a dedicated record in the USDA Dr. Duke phytochemical and ethnobotanical database.",
                    "Comfrey carries important safety concerns, especially for internal use. Do not self-treat; consult qualified guidance.",
                    "https://phytochem.nal.usda.gov/plant-symphytum-officinale", Set.of(skin));
            saveHerb(herbs, "Roselle", "Hibiscus sabdariffa", PlantType.SHRUB,
                    "A multipurpose tropical plant documented by Useful Tropical Plants, where it is also known as roselle.",
                    "Food, tea, and concentrated products are not equivalent. Check allergies, interactions, and source-specific cautions.",
                    "https://tropical.theferns.info/viewtropical.php?id=Hibiscus+sabdariffa", Set.of(circulatory));
            saveHerb(herbs, "Moringa", "Moringa oleifera", PlantType.TREE,
                    "A small tropical tree documented by Useful Tropical Plants as a multipurpose edible and cultivated species.",
                    "Product quality and medicine interactions can vary. Consult reliable product and clinical guidance before use.",
                    "https://tropical.theferns.info/viewtropical.php?id=Moringa+oleifera", Set.of(immune));
            saveHerb(herbs, "Aloe vera", "Aloe barbadensis", PlantType.SUCCULENT,
                    "A succulent documented by Useful Tropical Plants under the botanical name Aloe barbadensis.",
                    "Different aloe preparations have different safety profiles. Follow product instructions and seek advice for internal use.",
                    "https://tropical.theferns.info/viewtropical.php?id=Aloe+barbadensis", Set.of(skin));
            saveHerb(herbs, "Lemon balm", "Melissa officinalis", PlantType.HERB,
                    "An aromatic herb listed in Elemental Planet's Materia Medica collection of herbal monographs.",
                    "Traditional use does not guarantee suitability. Review interactions, pregnancy considerations, and reliable safety guidance.",
                    "https://www.elementalplanet.org/herbs-a-z", Set.of(calming, digestive));
            saveHerb(herbs, "Holy basil", "Ocimum tenuiflorum", PlantType.HERB,
                    "An aromatic basil, also called tulsi, discussed by Elemental Planet in a source-attributed herbalism article.",
                    "Use reliable safety guidance before combining concentrated products with medicines or using them for a health condition.",
                    "https://www.elementalplanet.org/blog/a-scientific-approach-to-herbalism-a-modern-synthesis-of-nature-and-knowledge", Set.of(calming));

            recipes.save(new RemedyRecipe("Chamomile preparation record", 
                    "A sample record that demonstrates safe source attribution rather than a personalised remedy.",
                    "Record the ingredient source, preparation method, and any relevant product instructions.",
                    "No dosage recommendation is provided. Follow qualified professional guidance when needed.",
                    "Do not use this sample as medical advice. Check contraindications and source-specific cautions.",
                    "https://www.nccih.nih.gov/health/herbsataglance", admin, Set.of(chamomile)));
        };
    }

    private static AppUser ensureAdministrator(AppUserRepository users, PasswordEncoder passwordEncoder) {
        AppUser admin = users.findByUsernameIgnoreCase(ADMIN_USERNAME)
                .or(() -> users.findByEmailIgnoreCase(ADMIN_EMAIL))
                .orElseGet(() -> new AppUser(ADMIN_USERNAME, ADMIN_EMAIL,
                        passwordEncoder.encode(ADMIN_PASSWORD), "Victor Serduletz", Set.of(Role.ADMIN, Role.USER)));

        admin.updateAccount("Victor Serduletz", ADMIN_EMAIL, Set.of(Role.ADMIN, Role.USER));
        admin.changePassword(passwordEncoder.encode(ADMIN_PASSWORD));
        return users.save(admin);
    }

    private static void saveHerb(HerbRepository herbs, String commonName, String scientificName, PlantType plantType,
                                 String description, String safetySummary, String primarySourceUrl,
                                 Set<UseCase> useCases) {
        Herb herb = new Herb(commonName, scientificName, plantType, description, safetySummary,null, null, null, primarySourceUrl);
        herb.replaceUseCases(useCases);
        herbs.save(herb);
    }
}
