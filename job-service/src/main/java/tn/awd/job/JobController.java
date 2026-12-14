package tn.awd.job;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.awd.job.producer.JobProducer;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Job", description = "Gestion des offres d'emploi")
public class JobController {

    @Value("${server.port}")
    private String port;

    private final JobProducer jobProducer;

    public JobController(JobProducer jobProducer) {
        this.jobProducer = jobProducer;
    }

    private final Map<String, String[]> data = new ConcurrentHashMap<>(Map.of(
            "1", new String[]{"Développeur Full-Stack", "Carthys Tech"},
            "2", new String[]{"Ingénieur DevOps", "TunisTelecom"},
            "3", new String[]{"Data Analyst", "Poulina"}));

    // Disponibilité des offres (Atelier 3 - règle 3 de candidature). Toutes ouvertes au départ.
    private final Map<String, Boolean> availability = new ConcurrentHashMap<>(
            Map.of("1", true, "2", true, "3", true));

    // Prochain identifiant pour les offres créées via POST /jobs (les offres 1 à 3 existent déjà).
    private final AtomicInteger nextId = new AtomicInteger(4);

    private JobDto toDto(String id) {
        String[] d = data.get(id);
        return new JobDto(id, d[0], d[1], port, availability.getOrDefault(id, true));
    }

    @Operation(summary = "Lister les offres")
    @GetMapping
    public List<JobDto> getAll() {
        return data.keySet().stream().sorted(Comparator.comparingInt(Integer::parseInt)).map(this::toDto).toList();
    }

    @Operation(summary = "Créer une offre et notifier les candidats via RabbitMQ")
    @ApiResponse(responseCode = "201", description = "Offre créée")
    @ApiResponse(responseCode = "400", description = "titre ou entreprise manquant")
    @PostMapping
    public ResponseEntity<JobDto> create(@RequestBody JobRequest request) {
        if (request == null || isBlank(request.titre()) || isBlank(request.entreprise())) {
            return ResponseEntity.badRequest().build();
        }
        String id = String.valueOf(nextId.getAndIncrement());
        data.put(id, new String[]{request.titre(), request.entreprise()});
        availability.put(id, true);

        // Publication asynchrone dans RabbitMQ (le service Candidat affiche la notification).
        jobProducer.envoyerNotification("Nouvelle offre disponible : " + request.titre());

        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(id));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    @Operation(summary = "Récupérer une offre par ID")
    @ApiResponse(responseCode = "200", description = "Offre trouvée")
    @ApiResponse(responseCode = "404", description = "Offre introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<JobDto> getJob(@PathVariable String id) {
        if (!data.containsKey(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(toDto(id));
    }

    @Operation(summary = "Ouvrir ou fermer une offre (available=true|false)")
    @ApiResponse(responseCode = "200", description = "Disponibilité modifiée")
    @ApiResponse(responseCode = "404", description = "Offre introuvable")
    @PatchMapping("/{id}/availability")
    public ResponseEntity<JobDto> setAvailability(@PathVariable String id, @RequestParam boolean available) {
        if (!data.containsKey(id)) return ResponseEntity.notFound().build();
        availability.put(id, available);
        return ResponseEntity.ok(toDto(id));
    }
}
