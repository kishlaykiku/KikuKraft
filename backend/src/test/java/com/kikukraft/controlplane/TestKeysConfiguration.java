package com.kikukraft.controlplane;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;

/** Generates throwaway signing keys, so that no private key is ever committed. */
@TestConfiguration(proxyBeanMethods = false)
public class TestKeysConfiguration {

    @Bean
    DynamicPropertyRegistrar testJwtKeys() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair pair = generator.generateKeyPair();
            Path privateKey = write("PRIVATE KEY", pair.getPrivate().getEncoded());
            Path publicKey = write("PUBLIC KEY", pair.getPublic().getEncoded());

            return registry -> {
                registry.add("kikukraft.security.jwt.private-key-location", () -> privateKey.toUri().toString());
                registry.add("kikukraft.security.jwt.public-key-location", () -> publicKey.toUri().toString());
            };
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Path write(String type, byte[] der) {
        try {
            Path file = Files.createTempFile("jwt-test-", ".pem");
            file.toFile().deleteOnExit();
            String body = Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(der);
            return Files.writeString(file,
                    "-----BEGIN " + type + "-----\n" + body + "\n-----END " + type + "-----\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
