package com.example.orderservice.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyUtilsTest {

    @Test
    @DisplayName("Should encode Base64 using legacy method")
    void shouldEncodeBase64Legacy() {
        byte[] data = "Hello".getBytes(StandardCharsets.UTF_8);
        String encoded = LegacyUtils.encodeBase64Legacy(data);
        assertThat(encoded).isEqualTo("SGVsbG8=");
    }

    @Test
    @DisplayName("Should encode Base64 using modern method")
    void shouldEncodeBase64Modern() {
        byte[] data = "Hello".getBytes(StandardCharsets.UTF_8);
        String encoded = LegacyUtils.encodeBase64Modern(data);
        assertThat(encoded).isEqualTo("SGVsbG8=");
    }

    @Test
    @DisplayName("Legacy and modern Base64 should match")
    void legacyAndModernShouldMatch() {
        byte[] data = "Test data".getBytes(StandardCharsets.UTF_8);
        assertThat(LegacyUtils.encodeBase64Legacy(data))
                .isEqualTo(LegacyUtils.encodeBase64Modern(data));
    }

    @Test
    @DisplayName("Should create URL using deprecated constructor")
    @SuppressWarnings("deprecation")
    void shouldCreateUrlLegacy() throws MalformedURLException {
        URL url = LegacyUtils.createUrl("https://example.com/path");
        assertThat(url.getHost()).isEqualTo("example.com");
        assertThat(url.getPath()).isEqualTo("/path");
    }

    @Test
    @DisplayName("Should create URL using modern method")
    void shouldCreateUrlModern() throws MalformedURLException {
        URL url = LegacyUtils.createUrlModern("https://example.com/path");
        assertThat(url.getHost()).isEqualTo("example.com");
    }

    @Test
    @DisplayName("Should get system property securely")
    @SuppressWarnings("removal")
    void shouldGetSystemProperty() {
        String version = LegacyUtils.getSystemPropertySecure("java.version");
        assertThat(version).isNotNull();
    }

    @Test
    @DisplayName("Should get current date")
    void shouldGetCurrentDate() {
        assertThat(LegacyUtils.getCurrentDate()).isNotNull();
    }

    @Test
    @DisplayName("Should add days to date")
    void shouldAddDays() {
        java.util.Date now = new java.util.Date();
        java.util.Date future = LegacyUtils.addDays(now, 7);
        long diff = future.getTime() - now.getTime();
        assertThat(diff).isEqualTo(7L * 24 * 60 * 60 * 1000);
    }
}
