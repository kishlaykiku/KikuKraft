package com.kikukraft.controlplane.identity.application;

import com.kikukraft.controlplane.identity.domain.AccountUnavailableException;
import com.kikukraft.controlplane.identity.domain.User;
import com.kikukraft.controlplane.identity.domain.UserRepository;
import com.kikukraft.controlplane.workspace.application.ListUserWorkspaces;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetCurrentUser {

    private final UserRepository users;
    private final ListUserWorkspaces listUserWorkspaces;

    public GetCurrentUser(UserRepository users, ListUserWorkspaces listUserWorkspaces) {
        this.users = users;
        this.listUserWorkspaces = listUserWorkspaces;
    }

    @Transactional(readOnly = true)
    public CurrentUser byId(UUID userId) {
        // A token can outlive its account, so check the account again.
        User user = users.findById(userId)
                .filter(User::isActive)
                .orElseThrow(AccountUnavailableException::new);
        return new CurrentUser(user.getId(), user.getEmail(), user.getDisplayName(),
                listUserWorkspaces.forUser(userId));
    }
}
