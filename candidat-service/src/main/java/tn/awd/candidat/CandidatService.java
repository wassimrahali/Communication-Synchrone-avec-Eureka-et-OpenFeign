package tn.awd.candidat;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class CandidatService {

    // Le port est renvoyé dans la réponse : pratique pour voir quelle instance a répondu.
    @Value("${server.port}")
    private String port;

    private final Map<String, String[]> data = Map.of(
            "1", new String[]{"Ali Ben Salah", "ali@example.tn"},
            "2", new String[]{"Sarra Trabelsi", "sarra@example.tn"},
            "3", new String[]{"Mohamed Gharbi", "mohamed@example.tn"});

    public Optional<CandidatDto> findById(String id) {
        return Optional.ofNullable(data.get(id)).map(d -> new CandidatDto(id, d[0], d[1], port));
    }

    public List<CandidatDto> findAll() {
        return data.keySet().stream().sorted().map(k -> findById(k).orElseThrow()).toList();
    }
}
