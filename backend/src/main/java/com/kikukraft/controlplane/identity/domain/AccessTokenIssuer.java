package com.kikukraft.controlplane.identity.domain;

public interface AccessTokenIssuer {

    AccessToken issueFor(User user);
}
