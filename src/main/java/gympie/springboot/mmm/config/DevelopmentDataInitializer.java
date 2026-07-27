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
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DevelopmentDataInitializer {

    @Bean
    CommandLineRunner seedDevelopmentData(AppUserRepository users, UseCaseRepository useCases,
                                          HerbRepository herbs, RemedyRecipeRepository recipes,
                                          PasswordEncoder passwordEncoder) {
        return arguments -> {
            if (users.count() > 0) {
                return;
            }

            AppUser admin = users.save(new AppUser("admin", "admin@example.test", passwordEncoder.encode("change-me"),
                    "Catalogue administrator", Set.of(Role.ADMIN, Role.USER)));
            users.save(new AppUser("explorer", "explorer@example.test", passwordEncoder.encode("change-me"),
                    "Herb explorer", Set.of(Role.USER)));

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

            Herb chamomile = new Herb("Chamomile", "Matricaria chamomilla", PlantType.HERB,
                    "An aromatic flowering herb commonly documented in herbal preparations.",
                    "Review interactions, allergy risk, and preparation-specific cautions before use.", null,
                    "https://www.nccih.nih.gov/health/herbsataglance");
            chamomile.replaceUseCases(Set.of(calming, digestive, skin));
            herbs.save(chamomile);

            Herb ginger = new Herb("Ginger", "Zingiber officinale", PlantType.HERB,
                    "A rhizomatous flowering plant used as a culinary ingredient and in traditional preparations.",
                    "Check medication interactions and individual suitability with a qualified clinician.", null,
                    "https://www.nccih.nih.gov/health/herbsataglance");
            ginger.replaceUseCases(Set.of(digestive));
            herbs.save(ginger);

            Herb lavender = new Herb("Lavender", "Lavandula angustifolia", PlantType.SHRUB,
                    "A fragrant flowering plant often used in aromatic and topical preparations.",
                    "Essential oils are concentrated; route, dilution, and individual sensitivity matter.", null,
                    "https://www.nccih.nih.gov/health/herbsataglance");
            lavender.replaceUseCases(Set.of(calming, skin));
            herbs.save(lavender);

            recipes.save(new RemedyRecipe("Chamomile preparation record", 
                    "A sample record that demonstrates safe source attribution rather than a personalised remedy.",
                    "Record the ingredient source, preparation method, and any relevant product instructions.",
                    "No dosage recommendation is provided. Follow qualified professional guidance when needed.",
                    "Do not use this sample as medical advice. Check contraindications and source-specific cautions.",
                    "https://www.nccih.nih.gov/health/herbsataglance", admin, Set.of(chamomile)));
        };
    }
}
