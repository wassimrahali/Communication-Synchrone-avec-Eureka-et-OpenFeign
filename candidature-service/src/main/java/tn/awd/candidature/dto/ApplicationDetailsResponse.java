package tn.awd.candidature.dto;

import java.time.LocalDate;

/** Candidature enrichie avec le candidat et le job (2 appels Feign). */
public record ApplicationDetailsResponse(Long id, String motivation, LocalDate applicationDate,
                                         Candidate candidate, JobDto job) {
}
