package tn.awd.candidature.dto;

/** Offre renvoyee par GET /jobs/{id} du job-service (memes cles que le JSON). */
public record JobDto(String id, String titre, String entreprise, String port, Boolean available) {
}
