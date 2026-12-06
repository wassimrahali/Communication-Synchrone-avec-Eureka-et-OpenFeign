package tn.awd.candidature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** Corps du POST : postuler a un job. */
public record ApplicationRequest(
        @NotNull(message = "candidateId est obligatoire") Long candidateId,
        @NotNull(message = "jobId est obligatoire") Long jobId,
        @NotBlank(message = "motivation est obligatoire") String motivation,
        LocalDate applicationDate) {
}
