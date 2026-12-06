package tn.awd.candidature.client;

import tn.awd.candidature.dto.JobDto;
import tn.awd.candidature.exception.BusinessException;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Bonus : fallback Feign quand JOB est indisponible.
 * Un 404 reste un 404 (ce n'est pas une panne) ; toute autre erreur devient un 503 propre.
 */
@Component
public class JobClientFallbackFactory implements FallbackFactory<JobClient> {

    @Override
    public JobClient create(Throwable cause) {
        return id -> {
            if (cause instanceof FeignException.NotFound notFound) {
                throw notFound;
            }
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le service JOB est indisponible (fallback) : " + cause.getClass().getSimpleName());
        };
    }
}
