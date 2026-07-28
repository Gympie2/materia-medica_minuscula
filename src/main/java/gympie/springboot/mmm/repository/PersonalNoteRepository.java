package gympie.springboot.mmm.repository;

import gympie.springboot.mmm.entity.PersonalNote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonalNoteRepository extends JpaRepository<PersonalNote, Long> {
    List<PersonalNote> findByAuthorUsernameOrderByCreatedAtDesc(String username);
    List<PersonalNote> findByAuthorId(Long authorId);
    void deleteByHerbId(Long herbId);
}
