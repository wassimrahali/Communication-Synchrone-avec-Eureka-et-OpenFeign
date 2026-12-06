package tn.awd.candidature;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tn.awd.candidature.client.CandidatClient;
import tn.awd.candidature.client.JobClient;
import tn.awd.candidature.dto.Candidate;
import tn.awd.candidature.dto.JobDto;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Scenarios 1 a 4 du sujet, de bout en bout (H2 + clients Feign simules, Eureka desactive). */
@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
class CandidatureIntegrationTest {

    @Autowired MockMvc mvc;
    @MockBean CandidatClient candidatClient;
    @MockBean JobClient jobClient;

    private static String body(long candidateId, long jobId, String extra) {
        return "{\"candidateId\":" + candidateId + ",\"jobId\":" + jobId + ",\"motivation\":\"Motive\"" + extra + "}";
    }

    private void apply(String json, int expected) throws Exception {
        mvc.perform(post("/mic3/candidature/applications").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expected));
    }

    @Test
    void fullScenario() throws Exception {
        when(candidatClient.findById("1")).thenReturn(new Candidate("1", "Ali Ben Salah", "ali@example.tn", "8082"));
        when(candidatClient.findById("404")).thenThrow(FeignTestSupport.notFound());
        when(jobClient.findById("10")).thenReturn(new JobDto("10", "Dev", "Carthys Tech", "8081", true));
        when(jobClient.findById("11")).thenReturn(new JobDto("11", "Closed", "Corp", "8081", false));

        // 1. candidat + job existants -> 201
        apply(body(1, 10, ""), 201);
        // 2. deuxieme candidature au meme job -> 409
        apply(body(1, 10, ""), 409);
        // 3. job ferme -> 409
        apply(body(1, 11, ""), 409);
        // 4. candidat inexistant -> 404
        apply(body(404, 10, ""), 404);
        // 5. date future -> 400
        apply(body(1, 10, ",\"applicationDate\":\"" + LocalDate.now().plusDays(3) + "\""), 400);

        mvc.perform(get("/mic3/candidature/applications").param("candidateId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/mic3/candidature/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.nom").value("Ali Ben Salah"))
                .andExpect(jsonPath("$.job.titre").value("Dev"));
        mvc.perform(put("/mic3/candidature/applications/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivation\":\"Nouvelle motivation\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivation").value("Nouvelle motivation"));
        mvc.perform(delete("/mic3/candidature/applications/1")).andExpect(status().isNoContent());
        mvc.perform(get("/mic3/candidature/applications/1")).andExpect(status().isNotFound());
    }
}
