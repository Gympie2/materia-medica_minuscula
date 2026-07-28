package gympie.springboot.mmm;

import static org.assertj.core.api.Assertions.assertThat;

import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.repository.HerbRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class MmmApplicationTests {

    @Autowired
    private HerbRepository herbRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void expandsTheCatalogueAndRepairsKeyImageAttribution() {
        assertThat(herbRepository.count()).isGreaterThanOrEqualTo(55);
        assertThat(herbRepository.findByCommonNameIgnoreCase("Aloe vera"))
                .get()
                .satisfies(herb -> {
                    assertThat(herb.getImageUrl()).contains("Aloe_vera_Plant.jpg");
                    assertThat(herb.getCategory()).isEqualTo(HerbCategory.REMEDIAL);
                });
        assertThat(herbRepository.findByCommonNameIgnoreCase("Foxglove"))
                .get()
                .extracting(herb -> herb.getCategory())
                .isEqualTo(HerbCategory.POISONOUS);
        assertThat(herbRepository.findByCommonNameIgnoreCase("Calendula"))
                .get()
                .satisfies(herb -> {
                    assertThat(herb.getImageUrl()).contains("Calendula");
                    assertThat(herb.getImageCreditUrl()).contains("commons.wikimedia.org");
                });
        assertThat(herbRepository.findAll())
                .allSatisfy(herb -> assertThat(herb.getImageUrl())
                        .as("seed image for %s", herb.getCommonName())
                        .isNotBlank());
    }

}
