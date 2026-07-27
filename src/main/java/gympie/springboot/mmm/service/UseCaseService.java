package gympie.springboot.mmm.service;

import gympie.springboot.mmm.dto.UseCaseRequest;
import gympie.springboot.mmm.dto.UseCaseResponse;
import gympie.springboot.mmm.entity.UseCase;
import gympie.springboot.mmm.exception.ResourceNotFoundException;
import gympie.springboot.mmm.mapper.CatalogMapper;
import gympie.springboot.mmm.repository.UseCaseRepository;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UseCaseService {

    private final UseCaseRepository useCaseRepository;

    public UseCaseService(UseCaseRepository useCaseRepository) {
        this.useCaseRepository = useCaseRepository;
    }

    public List<UseCaseResponse> findAll() {
        return useCaseRepository.findAll().stream()
                .sorted(Comparator.comparing(UseCase::getName))
                .map(CatalogMapper::toResponse)
                .toList();
    }

    public UseCaseResponse findById(Long id) {
        return CatalogMapper.toResponse(getUseCase(id));
    }

    @Transactional
    public UseCaseResponse create(UseCaseRequest request) {
        UseCase useCase = new UseCase(request.name().trim(), request.effect().trim(), request.description().trim(),
                request.organs(), request.evidenceLevel(), request.sourceUrl());
        return CatalogMapper.toResponse(useCaseRepository.save(useCase));
    }

    @Transactional
    public UseCaseResponse update(Long id, UseCaseRequest request) {
        UseCase useCase = getUseCase(id);
        useCase.update(request.name().trim(), request.effect().trim(), request.description().trim(), request.organs(),
                request.evidenceLevel(), request.sourceUrl());
        return CatalogMapper.toResponse(useCaseRepository.save(useCase));
    }

    @Transactional
    public void delete(Long id) {
        UseCase useCase = getUseCase(id);
        new HashSet<>(useCase.getHerbs()).forEach(herb -> herb.removeUseCase(useCase));
        useCaseRepository.delete(useCase);
    }

    private UseCase getUseCase(Long id) {
        return useCaseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Use case", id));
    }
}
