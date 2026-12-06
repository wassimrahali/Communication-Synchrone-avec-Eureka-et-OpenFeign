package tn.awd.candidature.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tn.awd.candidature.FeignTestSupport;
import tn.awd.candidature.client.CandidatClient;
import tn.awd.candidature.dto.ApplicationRequest;
import tn.awd.candidature.exception.BusinessException;
import tn.awd.candidature.exception.GlobalExceptionHandler;
import tn.awd.candidature.service.ApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Verifie le mapping exceptions -> codes HTTP (404, 409, 400, 502, 503). */
@ExtendWith(MockitoExtension.class)
class ErrorMappingTest {

    @Mock ApplicationService service;
    @Mock CandidatClient candidatClient;

    MockMvc mvc;

    static final String BODY = "{\"candidateId\":1,\"jobId\":10,\"motivation\":\"Motive\"}";

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new CandidatureController(candidatClient, service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    private void perform(Throwable t, int expected) throws Exception {
        when(service.create(any(ApplicationRequest.class))).thenThrow(t);
        mvc.perform(post("/mic3/candidature/applications").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().is(expected))
                .andExpect(jsonPath("$.status").value(expected));
    }

    @Test void feignNotFound_404() throws Exception { perform(FeignTestSupport.notFound(), 404); }
    @Test void serviceDown_503() throws Exception { perform(FeignTestSupport.unreachable(), 503); }
    @Test void noInstanceInEureka_503() throws Exception { perform(FeignTestSupport.loadBalancerUnavailable(), 503); }
    @Test void unreadableJson_502() throws Exception { perform(FeignTestSupport.undecodable(), 502); }
    @Test void conflict_409() throws Exception { perform(new BusinessException(HttpStatus.CONFLICT, "dup"), 409); }

    @Test
    void missingMotivation_400() throws Exception {
        mvc.perform(post("/mic3/candidature/applications").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"candidateId\":1,\"jobId\":10}"))
                .andExpect(status().isBadRequest());
    }
}
