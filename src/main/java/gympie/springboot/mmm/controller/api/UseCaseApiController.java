package gympie.springboot.mmm.controller.api;

import gympie.springboot.mmm.dto.UseCaseRequest;
import gympie.springboot.mmm.dto.UseCaseResponse;
import gympie.springboot.mmm.service.UseCaseService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/use-cases")
public class UseCaseApiController {
    private final UseCaseService useCaseService;

    public UseCaseApiController(UseCaseService useCaseService) {
        this.useCaseService = useCaseService;
    }

    @GetMapping
    public List<UseCaseResponse> findAll() { return useCaseService.findAll(); }

    @GetMapping("/{id}")
    public UseCaseResponse findById(@PathVariable Long id) { return useCaseService.findById(id); }

    @PostMapping
    public ResponseEntity<UseCaseResponse> create(@Valid @RequestBody UseCaseRequest request) {
        UseCaseResponse created = useCaseService.create(request);
        return ResponseEntity.created(URI.create("/api/use-cases/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public UseCaseResponse update(@PathVariable Long id, @Valid @RequestBody UseCaseRequest request) {
        return useCaseService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        useCaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
