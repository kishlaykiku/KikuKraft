package com.kikukraft.controlplane.workspace.web;

import com.kikukraft.controlplane.shared.error.Problems;
import com.kikukraft.controlplane.workspace.domain.WorkspaceNotFoundException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE) // must win over the global catch-all
class WorkspaceExceptionHandler {

    @ExceptionHandler(WorkspaceNotFoundException.class)
    ProblemDetail notFound(WorkspaceNotFoundException e) {
        return Problems.of(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
