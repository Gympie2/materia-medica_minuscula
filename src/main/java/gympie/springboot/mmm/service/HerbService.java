package gympie.springboot.mmm.service;

import gympie.springboot.mmm.dto.HerbRequest;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.entity.Herb;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.UseCase;
import gympie.springboot.mmm.exception.ResourceNotFoundException;
import gympie.springboot.mmm.mapper.CatalogMapper;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.PersonalNoteRepository;
import gympie.springboot.mmm.repository.UseCaseRepository;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class HerbService {

    private final HerbRepository herbRepository;
    private final UseCaseRepository useCaseRepository;
    private final PersonalNoteRepository personalNoteRepository;

    public HerbService(HerbRepository herbRepository, UseCaseRepository useCaseRepository,
                       PersonalNoteRepository personalNoteRepository) {
        this.herbRepository = herbRepository;
        this.useCaseRepository = useCaseRepository;
        this.personalNoteRepository = personalNoteRepository;
    }

    public List<HerbResponse> findAll(String search, PlantType plantType, HerbCategory category) {
        List<Herb> herbs;
        if (search != null && !search.isBlank()) {
            herbs = herbRepository.searchCatalog(search.trim());
        } else if (plantType != null && category != null) {
            herbs = herbRepository.findByPlantTypeAndCategoryOrderByCommonNameAsc(plantType, category);
        } else if (plantType != null) {
            herbs = herbRepository.findByPlantTypeOrderByCommonNameAsc(plantType);
        } else if (category != null) {
            herbs = herbRepository.findByCategoryOrderByCommonNameAsc(category);
        } else {
            herbs = herbRepository.findAll().stream()
                    .sorted(java.util.Comparator.comparing(Herb::getCommonName))
                    .toList();
        }
        return herbs.stream().map(CatalogMapper::toResponse).toList();
    }

    public HerbResponse findById(Long id) {
        return CatalogMapper.toResponse(getHerb(id));
    }

    @Transactional
    public HerbResponse create(HerbRequest request) {
        Herb herb = new Herb(request.commonName().trim(), request.scientificName().trim(), request.plantType(), request.category(),
                request.description().trim(), request.safetySummary(), request.imageUrl(), request.imageCredit(),
                request.imageCreditUrl(), request.primarySourceUrl());
        herb.replaceUseCases(resolveUseCases(request.useCaseIds()));
        return CatalogMapper.toResponse(herbRepository.save(herb));
    }

    @Transactional
    public HerbResponse update(Long id, HerbRequest request) {
        Herb herb = getHerb(id);
        herb.update(request.commonName().trim(), request.scientificName().trim(), request.plantType(), request.category(),
                request.description().trim(), request.safetySummary(), request.imageUrl(), request.imageCredit(),
                request.imageCreditUrl(), request.primarySourceUrl());
        herb.replaceUseCases(resolveUseCases(request.useCaseIds()));
        return CatalogMapper.toResponse(herbRepository.save(herb));
    }

    @Transactional
    public void delete(Long id) {
        Herb herb = getHerb(id);
        herb.getRecipes().forEach(recipe -> recipe.removeHerb(herb));
        herb.replaceUseCases(Collections.emptySet());
        personalNoteRepository.deleteByHerbId(id);
        herbRepository.delete(herb);
    }

    public Herb getHerb(Long id) {
        return herbRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Herb", id));
    }

    private Set<UseCase> resolveUseCases(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptySet();
        }
        Set<UseCase> useCases = new LinkedHashSet<>();
        for (Long id : ids) {
            useCases.add(useCaseRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Use case", id)));
        }
        return useCases;
    }
}
