package com.kikukraft.controlplane.identity.web;

import com.kikukraft.controlplane.identity.domain.AccountUnavailableException;
import com.kikukraft.controlplane.identity.domain.EmailAlreadyRegisteredException;
import com.kikukraft.controlplane.identity.domain.InvalidCredentialsException;
import com.kikukraft.controlplane.identity.domain.InvalidRefreshTokenException;
import com.kikukraft.controlplane.shared.error.Problems;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE) // must win over the global catch-all
class IdentityExceptionHandler {

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ProblemDetail emailAlreadyRegistered(EmailAlreadyRegisteredException e) {
        return Problems.of(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({InvalidCredentialsException.class, InvalidRefreshTokenException.class,
            AccountUnavailableException.class})
    ProblemDetail unauthorized(RuntimeException e) {
        return Problems.of(HttpStatus.UNAUTHORIZED, e.getMessage());
    }
}
