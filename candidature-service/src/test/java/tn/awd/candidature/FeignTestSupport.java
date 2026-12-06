package tn.awd.candidature;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import feign.RetryableException;
import feign.codec.DecodeException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/** Fabrique des exceptions Feign pour les tests. */
public final class FeignTestSupport {

    private FeignTestSupport() {}

    public static Request request() {
        return Request.create(Request.HttpMethod.GET, "http://CANDIDAT/mic1/candidates/1",
                Collections.emptyMap(), null, StandardCharsets.UTF_8, new RequestTemplate());
    }

    public static FeignException notFound() {
        return new FeignException.NotFound("404", request(), null, Collections.emptyMap());
    }

    public static RetryableException unreachable() {
        return new RetryableException(-1, "Connection refused", Request.HttpMethod.GET,
                new java.net.ConnectException("refused"), (Long) null, request());
    }

    public static DecodeException undecodable() {
        return new DecodeException(200, "JSON illisible", request());
    }

    public static FeignException loadBalancerUnavailable() {
        return new FeignException.ServiceUnavailable("503", request(), null, Collections.emptyMap());
    }
}
