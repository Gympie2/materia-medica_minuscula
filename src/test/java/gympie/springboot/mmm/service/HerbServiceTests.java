package gympie.springboot.mmm.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.UseCaseRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HerbServiceTests {

    @Mock
    private HerbRepository herbRepository;
    @Mock
    private UseCaseRepository useCaseRepository;
    @InjectMocks
    private HerbService herbService;

    @Test
    void searchesByAffectAndMapsResult() {
        Herb herb = new Herb("Ginger", "Zingiber officinale", PlantType.HERB, "A rhizomatous plant.",
                "Check cautions.", null, null, null, "https://example.test/source");
        when(herbRepository.searchCatalog("digestive")).thenReturn(List.of(herb));

        var results = herbService.findAll(" digestive ", null, null);

        assertThat(results).singleElement().satisfies(result -> {
            assertThat(result.commonName()).isEqualTo("Ginger");
            assertThat(result.scientificName()).isEqualTo("Zingiber officinale");
        });
        verify(herbRepository).searchCatalog("digestive");
    }
}
