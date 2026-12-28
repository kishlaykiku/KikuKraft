package com.kikukraft.controlplane.shared.error;

import com.kikukraft.controlplane.shared.logging.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/** Builds RFC 9457 error bodies that carry the correlation ID. */
public final class Problems {

    private Problems() {
    }

    public static ProblemDetail of(HttpStatusCode status, String detail) {
        return withCorrelationId(ProblemDetail.forStatusAndDetail(status, detail));
    }

    static ProblemDetail withCorrelationId(ProblemDetail problem) {
        problem.setProperty(CorrelationIdFilter.MDC_KEY, MDC.get(CorrelationIdFilter.MDC_KEY));
        return problem;
    }
}
