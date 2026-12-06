package tn.awd.candidature.client;

import tn.awd.candidature.dto.JobDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Le fallback n'est utilise que si spring.cloud.openfeign.circuitbreaker.enabled=true (bonus Resilience4j)
@FeignClient(name = "job", fallbackFactory = JobClientFallbackFactory.class)
public interface JobClient {

    // chemin exact du JobController
    @GetMapping("/jobs/{id}")
    JobDto findById(@PathVariable("id") String id);
}
