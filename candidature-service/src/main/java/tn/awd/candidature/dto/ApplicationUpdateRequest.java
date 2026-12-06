package tn.awd.candidature.dto;

import java.time.LocalDate;

/** Corps du PUT : motivation et/ou date (champs absents = inchanges). */
public record ApplicationUpdateRequest(String motivation, LocalDate applicationDate) {
}
