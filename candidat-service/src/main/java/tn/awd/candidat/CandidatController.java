package tn.awd.candidat;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/candidat")
@Tag(name = "Candidat", description = "Gestion des candidats")
public class CandidatController {

    private final CandidatService candidatService;

    public CandidatController(CandidatService candidatService) {
        this.candidatService = candidatService;
    }

    @Operation(summary = "Lister les candidats")
    @GetMapping
    public List<CandidatDto> getAll() {
        return candidatService.findAll();
    }

    @Operation(summary = "Récupérer un candidat par ID")
    @ApiResponse(responseCode = "200", description = "Candidat trouvé")
    @ApiResponse(responseCode = "404", description = "Candidat introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<CandidatDto> getCandidat(@PathVariable String id) {
        return candidatService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
