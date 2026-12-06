package tn.awd.candidature.client;

import tn.awd.candidature.dto.Candidate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// name = nom du service dans Eureka (spring.application.name=candidat) : aucune URL ni port en dur
@FeignClient(name = "candidat")
public interface CandidatClient {

    // chemin exact du CandidatController
    @GetMapping("/candidat/{id}")
    Candidate findById(@PathVariable("id") String id);
}
