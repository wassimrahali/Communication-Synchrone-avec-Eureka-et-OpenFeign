package tn.awd.candidature.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import tn.awd.candidature.FeignTestSupport;
import tn.awd.candidature.client.CandidatClient;
import tn.awd.candidature.client.JobClient;
import tn.awd.candidature.dto.*;
import tn.awd.candidature.entity.Application;
import tn.awd.candidature.exception.BusinessException;
import tn.awd.candidature.repository.ApplicationRepository;
import feign.FeignException;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock ApplicationRepository repository;
    @Mock CandidatClient candidatClient;
    @Mock JobClient jobClient;

    ApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ApplicationService(repository, candidatClient, jobClient);
    }

    private static JobDto job(boolean available) {
        return new JobDto("10", "Dev Java", "Carthys Tech", "8081", available);
    }

    private static ApplicationRequest request(LocalDate date) {
        return new ApplicationRequest(1L, 10L, "Je suis motive", date);
    }

    @Test
    void create_ok_defaultsDateToToday() {
        when(jobClient.findById("10")).thenReturn(job(true));
        when(repository.existsByCandidateIdAndJobId(1L, 10L)).thenReturn(false);
        when(repository.saveAndFlush(any(Application.class))).thenAnswer(i -> {
            Application a = i.getArgument(0);
            a.setId(5L);
            return a;
        });

        ApplicationResponse r = service.create(request(null));

        assertThat(r.id()).isEqualTo(5L);
        assertThat(r.applicationDate()).isEqualTo(LocalDate.now());
        verify(candidatClient).findById("1");
    }

    @Test
    void rule1_candidateNotFound_propagatesFeignNotFound() {
        when(candidatClient.findById("1")).thenThrow(FeignTestSupport.notFound());

        assertThatThrownBy(() -> service.create(request(null))).isInstanceOf(FeignException.NotFound.class);
        verifyNoInteractions(jobClient);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rule2_jobNotFound_propagatesFeignNotFound() {
        when(jobClient.findById("10")).thenThrow(FeignTestSupport.notFound());

        assertThatThrownBy(() -> service.create(request(null))).isInstanceOf(FeignException.NotFound.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rule3_jobNotAvailable_409() {
        when(jobClient.findById("10")).thenReturn(job(false));

        assertThatThrownBy(() -> service.create(request(null)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rule4_duplicateApplication_409() {
        when(jobClient.findById("10")).thenReturn(job(true));
        when(repository.existsByCandidateIdAndJobId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request(null)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rule5_futureDate_400_beforeAnyRemoteCall() {
        assertThatThrownBy(() -> service.create(request(LocalDate.now().plusDays(1))))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(candidatClient, jobClient);
    }

    @Test
    void update_futureDate_400() {
        Application a = new Application();
        a.setId(1L);
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(a));

        assertThatThrownBy(() -> service.update(1L,
                new ApplicationUpdateRequest(null, LocalDate.now().plusDays(2))))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void delete_unknown_404() {
        when(repository.findById(99L)).thenReturn(java.util.Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void findDetails_enrichesWithCandidateAndJob() {
        Application a = new Application();
        a.setId(1L);
        a.setCandidateId(1L);
        a.setJobId(10L);
        a.setMotivation("m");
        a.setApplicationDate(LocalDate.now());
        Candidate c = new Candidate("1", "Ali Ben Salah", "ali@example.tn", "8082");
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(a));
        when(candidatClient.findById("1")).thenReturn(c);
        when(jobClient.findById("10")).thenReturn(job(true));

        ApplicationDetailsResponse r = service.findDetails(1L);

        assertThat(r.candidate()).isEqualTo(c);
        assertThat(r.job().titre()).isEqualTo("Dev Java");
    }
}
