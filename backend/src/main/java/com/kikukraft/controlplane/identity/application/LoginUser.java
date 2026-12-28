package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.AccessToken;
import com.kikukraft.controlplane.identity.domain.AccessTokenIssuer;
import com.kikukraft.controlplane.identity.domain.InvalidCredentialsException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginUser {

    private static final Logger log = LoggerFactory.getLogger(LoginUser.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenIssuer tokens;
    private final String dummyHash;

    public LoginUser(UserRepository users, PasswordEncoder passwordEncoder, AccessTokenIssuer tokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public AccessToken login(LoginCommand command) {
        Optional<User> user = users.findByEmail(User.normalizeEmail(command.email()));

        // Verify against a dummy hash for unknown emails, so both cases take similar time.
        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean passwordMatches = passwordEncoder.matches(command.password(), hash);

        if (user.isEmpty() || !passwordMatches || !user.get().isActive()) {
            log.warn("Login failed");
            throw new InvalidCredentialsException();
        }

        log.info("Login succeeded userId={}", user.get().getId());
        return tokens.issueFor(user.get());
    }
}
