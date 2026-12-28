package com.kikukraft.controlplane.shared.security;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("kikukraft.security")
public record OriginProperties(List<String> allowedOrigins) {
}
