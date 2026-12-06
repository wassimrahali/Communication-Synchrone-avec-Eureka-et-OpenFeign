package tn.awd.candidature.dto;

/** Candidat renvoye par GET /candidat/{id} du candidat-service (memes cles que le JSON). */
public record Candidate(String id, String nom, String email, String port) {
}
