package gympie.springboot.mmm.controller.api;

import gympie.springboot.mmm.dto.HerbRequest;
import gympie.springboot.mmm.dto.HerbResponse;
import gympie.springboot.mmm.entity.PlantType;
import gympie.springboot.mmm.entity.HerbCategory;
import gympie.springboot.mmm.service.HerbService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/herbs")
public class HerbApiController {

    private final HerbService herbService;

    public HerbApiController(HerbService herbService) {
        this.herbService = herbService;
    }

    @GetMapping
    public List<HerbResponse> findAll(@RequestParam(required = false) String search,
                                      @RequestParam(required = false) PlantType plantType,
                                      @RequestParam(required = false) HerbCategory category) {
        return herbService.findAll(search, plantType, category);
    }

    @GetMapping("/{id}")
    public HerbResponse findById(@PathVariable Long id) {
        return herbService.findById(id);
    }

    @PostMapping
    public ResponseEntity<HerbResponse> create(@Valid @RequestBody HerbRequest request) {
        HerbResponse created = herbService.create(request);
        return ResponseEntity.created(URI.create("/api/herbs/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public HerbResponse update(@PathVariable Long id, @Valid @RequestBody HerbRequest request) {
        return herbService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        herbService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
