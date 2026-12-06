package tn.awd.candidature.config;

import tn.awd.candidature.exception.BusinessException;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

/** Bonus : ErrorDecoder Feign personnalise (active avec app.feign.custom-error-decoder=true). */
@Configuration
public class FeignConfig {

    @Bean
    @ConditionalOnProperty(name = "app.feign.custom-error-decoder", havingValue = "true")
    public ErrorDecoder customErrorDecoder() {
        ErrorDecoder defaultDecoder = new ErrorDecoder.Default();
        return (methodKey, response) -> {
            if (response.status() == 404) {
                return new BusinessException(HttpStatus.NOT_FOUND,
                        "Ressource distante introuvable (" + methodKey + ")");
            }
            return defaultDecoder.decode(methodKey, response);
        };
    }
}
