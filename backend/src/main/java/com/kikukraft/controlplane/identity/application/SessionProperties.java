package com.kikukraft.controlplane.identity.application;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param idleLifetime     how long a session survives without being refreshed
 * @param absoluteLifetime how long a login lasts however often it is refreshed
 */
@ConfigurationProperties("kikukraft.security.session")
public record SessionProperties(Duration idleLifetime, Duration absoluteLifetime) {
}
