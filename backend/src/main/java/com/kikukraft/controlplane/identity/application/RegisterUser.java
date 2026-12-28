package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.EmailAlreadyRegisteredException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import com.kikukraft.controlplane.workspace.application.CreatePersonalWorkspace;
import com.kikukraft.controlplane.workspace.application.PersonalWorkspace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUser {

    private static final Logger log = LoggerFactory.getLogger(RegisterUser.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final CreatePersonalWorkspace createPersonalWorkspace;

    public RegisterUser(UserRepository users,
                        PasswordEncoder passwordEncoder,
                        CreatePersonalWorkspace createPersonalWorkspace) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.createPersonalWorkspace = createPersonalWorkspace;
    }

    /** The account and its workspace are created together or not at all. */
    @Transactional
    public RegisteredUser register(RegisterUserCommand command) {
        if (users.existsByEmail(User.normalizeEmail(command.email()))) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = User.register(
                command.email(),
                passwordEncoder.encode(command.password()),
                command.displayName());
        users.add(user);

        PersonalWorkspace workspace = createPersonalWorkspace.createFor(user.getId(), user.getDisplayName());

        log.info("User registered userId={} workspaceId={}", user.getId(), workspace.id());
        return new RegisteredUser(user.getId(), user.getEmail(), user.getDisplayName(), workspace);
    }
}
