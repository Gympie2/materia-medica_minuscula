package gympie.springboot.mmm.repository;

import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HerbRepository extends JpaRepository<Herb, Long> {

    Optional<Herb> findByCommonNameIgnoreCase(String commonName);

    @Query("""
            select distinct h from Herb h
            left join h.useCases uc
            left join uc.organs organ
            where lower(h.commonName) like lower(concat('%', :query, '%'))
               or lower(h.scientificName) like lower(concat('%', :query, '%'))
               or lower(uc.name) like lower(concat('%', :query, '%'))
               or lower(uc.effect) like lower(concat('%', :query, '%'))
               or lower(organ) like lower(concat('%', :query, '%'))
            order by h.commonName
            """)
    List<Herb> searchCatalog(@Param("query") String query);

    List<Herb> findByPlantTypeOrderByCommonNameAsc(PlantType plantType);

    List<Herb> findByCategoryOrderByCommonNameAsc(HerbCategory category);

    List<Herb> findByPlantTypeAndCategoryOrderByCommonNameAsc(PlantType plantType, HerbCategory category);
}
