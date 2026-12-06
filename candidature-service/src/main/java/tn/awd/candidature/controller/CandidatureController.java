package tn.awd.candidature.controller;

import tn.awd.candidature.client.CandidatClient;
import tn.awd.candidature.dto.*;
import tn.awd.candidature.service.ApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureController {

    private final CandidatClient candidatClient;
    private final ApplicationService service;

    public CandidatureController(CandidatClient candidatClient, ApplicationService service) {
        this.candidatClient = candidatClient;
        this.service = service;
    }

    /** Demonstration guidee : recuperer un candidat par son id via OpenFeign. */
    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") String id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> list(@RequestParam(required = false) Long candidateId,
                                          @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public ApplicationDetailsResponse get(@PathVariable Long id) {
        return service.findDetails(id);
    }

    @PostMapping("/applications")
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/applications/{id}")
    public ApplicationResponse update(@PathVariable Long id, @RequestBody ApplicationUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
