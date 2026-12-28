package com.kikukraft.controlplane.shared.security;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
class JwtConfig {

    @Bean
    JwtEncoder jwtEncoder(JwtProperties properties) {
        return NimbusJwtEncoder
                .withKeyPair(publicKey(properties), privateKey(properties))
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey(properties))
                .signatureAlgorithm(SignatureAlgorithm.RS256) // never trust the token's own choice
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.issuer()));
        return decoder;
    }

    private static RSAPublicKey publicKey(JwtProperties properties) {
        try (InputStream pem = open(properties.publicKeyLocation())) {
            return RsaKeyConverters.x509().convert(pem);
        } catch (IOException e) {
            throw missingKey(properties.publicKeyLocation(), e);
        }
    }

    private static RSAPrivateKey privateKey(JwtProperties properties) {
        try (InputStream pem = open(properties.privateKeyLocation())) {
            return RsaKeyConverters.pkcs8().convert(pem);
        } catch (IOException e) {
            throw missingKey(properties.privateKeyLocation(), e);
        }
    }

    private static InputStream open(Resource resource) throws IOException {
        return resource.getInputStream();
    }

    private static IllegalStateException missingKey(Resource location, IOException cause) {
        return new IllegalStateException(
                "Cannot read JWT key " + location.getDescription()
                        + ". For local development run: java scripts/GenerateDevKeys.java", cause);
    }
}
