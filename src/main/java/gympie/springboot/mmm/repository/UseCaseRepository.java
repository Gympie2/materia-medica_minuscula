package gympie.springboot.mmm.repository;

import gympie.springboot.mmm.entity.UseCase;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UseCaseRepository extends JpaRepository<UseCase, Long> {
    Optional<UseCase> findByNameIgnoreCase(String name);
}
