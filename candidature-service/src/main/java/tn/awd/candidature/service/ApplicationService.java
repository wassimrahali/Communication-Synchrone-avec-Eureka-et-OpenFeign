package tn.awd.candidature.service;

import tn.awd.candidature.client.CandidatClient;
import tn.awd.candidature.client.JobClient;
import tn.awd.candidature.dto.*;
import tn.awd.candidature.entity.Application;
import tn.awd.candidature.exception.BusinessException;
import tn.awd.candidature.repository.ApplicationRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository, CandidatClient candidatClient, JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public List<ApplicationResponse> findAll(Long candidateId, Long jobId) {
        List<Application> list;
        if (candidateId != null && jobId != null) {
            list = repository.findByCandidateIdAndJobId(candidateId, jobId);
        } else if (candidateId != null) {
            list = repository.findByCandidateId(candidateId);
        } else if (jobId != null) {
            list = repository.findByJobId(jobId);
        } else {
            list = repository.findAll();
        }
        return list.stream().map(ApplicationResponse::from).toList();
    }

    /** Candidature enrichie : 2 appels Feign (candidat + job). Les erreurs distantes remontent au handler. */
    public ApplicationDetailsResponse findDetails(Long id) {
        Application a = getOrThrow(id);
        Candidate candidate = candidatClient.findById(String.valueOf(a.getCandidateId()));
        JobDto job = jobClient.findById(String.valueOf(a.getJobId()));
        return new ApplicationDetailsResponse(a.getId(), a.getMotivation(), a.getApplicationDate(), candidate, job);
    }

    /** Creation : regles 5 (local), puis 1, 2, 3, 4. */
    public ApplicationResponse create(ApplicationRequest req) {
        // Regle 5 : date non future -> 400 (controle local, avant tout appel distant)
        LocalDate date = req.applicationDate() != null ? req.applicationDate() : LocalDate.now();
        checkNotFuture(date);

        // Regle 1 : le candidat doit exister -> 404 (FeignException.NotFound gere par le handler)
        candidatClient.findById(String.valueOf(req.candidateId()));

        // Regle 2 : le job doit exister -> 404
        JobDto job = jobClient.findById(String.valueOf(req.jobId()));

        // Regle 3 : le job doit etre disponible -> 409
        if (job == null || !Boolean.TRUE.equals(job.available())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Le job " + req.jobId() + " n'est plus disponible");
        }

        // Regle 4 : une seule candidature par (candidat, job) -> 409
        if (repository.existsByCandidateIdAndJobId(req.candidateId(), req.jobId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Ce candidat a deja postule a ce job");
        }

        Application a = new Application();
        a.setCandidateId(req.candidateId());
        a.setJobId(req.jobId());
        a.setMotivation(req.motivation());
        a.setApplicationDate(date);
        try {
            return ApplicationResponse.from(repository.saveAndFlush(a));
        } catch (DataIntegrityViolationException e) { // course critique sur la contrainte d'unicite
            throw new BusinessException(HttpStatus.CONFLICT, "Ce candidat a deja postule a ce job");
        }
    }

    public ApplicationResponse update(Long id, ApplicationUpdateRequest req) {
        Application a = getOrThrow(id);
        if (req.motivation() != null) {
            if (req.motivation().isBlank()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "motivation ne peut pas etre vide");
            }
            a.setMotivation(req.motivation());
        }
        if (req.applicationDate() != null) {
            checkNotFuture(req.applicationDate());
            a.setApplicationDate(req.applicationDate());
        }
        return ApplicationResponse.from(repository.save(a));
    }

    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Application getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new BusinessException(HttpStatus.NOT_FOUND, "Candidature " + id + " introuvable"));
    }

    private void checkNotFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "applicationDate ne peut pas etre dans le futur");
        }
    }
}
