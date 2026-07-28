package gympie.springboot.mmm.service;

import gympie.springboot.mmm.dto.NoteRequest;
import gympie.springboot.mmm.dto.NoteResponse;
import gympie.springboot.mmm.entity.AppUser;
import gympie.springboot.mmm.entity.PersonalNote;
import gympie.springboot.mmm.exception.ForbiddenOperationException;
import gympie.springboot.mmm.exception.ResourceNotFoundException;
import gympie.springboot.mmm.mapper.CatalogMapper;
import gympie.springboot.mmm.repository.AppUserRepository;
import gympie.springboot.mmm.repository.HerbRepository;
import gympie.springboot.mmm.repository.PersonalNoteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NoteService {
    private final PersonalNoteRepository noteRepository;
    private final AppUserRepository userRepository;
    private final HerbRepository herbRepository;

    public NoteService(PersonalNoteRepository noteRepository, AppUserRepository userRepository, HerbRepository herbRepository) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.herbRepository = herbRepository;
    }

    public List<NoteResponse> findMine(String username) {
        return noteRepository.findByAuthorUsernameOrderByCreatedAtDesc(username).stream()
                .map(CatalogMapper::toResponse).toList();
    }

    public NoteResponse findForEditor(Long id, String username, boolean admin) {
        return CatalogMapper.toResponse(getOwnedNote(id, username, admin));
    }

    @Transactional
    public NoteResponse create(NoteRequest request, String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        PersonalNote note = new PersonalNote(user, herbRepository.findById(request.herbId())
                .orElseThrow(() -> new ResourceNotFoundException("Herb", request.herbId())), request.content().trim());
        return CatalogMapper.toResponse(noteRepository.save(note));
    }

    @Transactional
    public NoteResponse update(Long id, NoteRequest request, String username, boolean admin) {
        PersonalNote note = getOwnedNote(id, username, admin);
        if (!note.getHerb().getId().equals(request.herbId())) {
            note.changeHerb(herbRepository.findById(request.herbId())
                    .orElseThrow(() -> new ResourceNotFoundException("Herb", request.herbId())));
        }
        note.updateContent(request.content().trim());
        return CatalogMapper.toResponse(noteRepository.save(note));
    }

    @Transactional
    public void delete(Long id, String username, boolean admin) {
        noteRepository.delete(getOwnedNote(id, username, admin));
    }

    private PersonalNote getOwnedNote(Long id, String username, boolean admin) {
        PersonalNote note = noteRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Note", id));
        if (!admin && !note.getAuthor().getUsername().equals(username)) {
            throw new ForbiddenOperationException("You may only change notes you created.");
        }
        return note;
    }
}
