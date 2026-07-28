package gympie.springboot.mmm.repository;

import static org.assertj.core.api.Assertions.assertThat;

import gympie.springboot.mmm.entity.EvidenceLevel;
import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.UseCase;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class HerbRepositoryTests {

    @Autowired
    private HerbRepository herbRepository;
    @Autowired
    private UseCaseRepository useCaseRepository;

    @Test
    void searchCatalogFindsAnHerbByAffectedOrgan() {
        UseCase skinCare = useCaseRepository.save(new UseCase("Skin care", "soothing", "Reported topical use.",
                Set.of("Skin"), EvidenceLevel.TRADITIONAL_USE, "https://example.test/source"));
        Herb calendula = new Herb("Calendula", "Calendula officinalis", PlantType.HERB, "A flowering plant.",
                "Check safety.", null, null, null, "https://example.test/source");
        calendula.replaceUseCases(Set.of(skinCare));
        herbRepository.saveAndFlush(calendula);

        assertThat(herbRepository.searchCatalog("skin"))
                .extracting(Herb::getCommonName)
                .contains("Calendula");
    }
}
