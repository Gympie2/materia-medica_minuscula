package gympie.springboot.mmm.repository;

import gympie.springboot.mmm.entity.RemedyRecipe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RemedyRecipeRepository extends JpaRepository<RemedyRecipe, Long> {
    List<RemedyRecipe> findAllByOrderByTitleAsc();
    List<RemedyRecipe> findByAuthorUsernameOrderByTitleAsc(String username);
    List<RemedyRecipe> findByAuthorId(Long authorId);
}
