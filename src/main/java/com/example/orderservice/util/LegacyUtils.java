package com.example.orderservice.util;

import javax.xml.bind.DatatypeConverter;
import java.io.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Base64;
import java.util.Date;

/**
 * Legacy utility class with deprecated APIs for migration demo.
 * 
 * jdeprscan will detect these issues:
 * 1. finalize() - Deprecated for removal (JDK 9)
 * 2. AccessController - Deprecated for removal (JDK 17)
 * 3. new URL(String) - Deprecated (JDK 20)
 * 4. Thread.stop() - Deprecated for removal (JDK 1.2)
 * 5. Runtime.exec(String) - Deprecated
 */
public class LegacyUtils {

    private static volatile boolean shutdownRequested = false;
    private InputStream resourceStream;

    // ============================================================
    // ISSUE 1: Deprecated URL constructor (JDK 20)
    // ============================================================
    @SuppressWarnings("deprecation")
    public static URL createUrl(String urlString) throws MalformedURLException {
        return new URL(urlString);  // DEPRECATED
    }

    public static URL createUrlModern(String urlString) throws MalformedURLException {
        return URI.create(urlString).toURL();  // Replacement
    }

    // ============================================================
    // ISSUE 2: AccessController - Deprecated for removal (JDK 17)
    // ============================================================
    @SuppressWarnings("removal")
    public static String getSystemPropertySecure(String key) {
        return AccessController.doPrivileged(
            (PrivilegedAction<String>) () -> System.getProperty(key)
        );
    }

    @SuppressWarnings("removal")
    public static String getSystemPropertySecure(String key, String defaultValue) {
        return AccessController.doPrivileged(
            (PrivilegedAction<String>) () -> System.getProperty(key, defaultValue)
        );
    }

    public static String getSystemPropertyModern(String key) {
        return System.getProperty(key);  // Replacement
    }

    // ============================================================
    // ISSUE 3: finalize() - Deprecated for removal (JDK 9)
    // ============================================================
    public void openResource(String path) throws FileNotFoundException {
        this.resourceStream = new FileInputStream(path);
    }
    
    @Override
    @SuppressWarnings("removal")
    protected void finalize() throws Throwable {
        try {
            if (resourceStream != null) {
                resourceStream.close();
            }
        } finally {
            super.finalize();  // DEPRECATED FOR REMOVAL
        }
    }

    // ============================================================
    // ISSUE 4: Thread.stop() - Deprecated for removal
    // ============================================================
    @SuppressWarnings("removal")
    public static void stopThreadUnsafe(Thread thread) {
        thread.stop();  // DEPRECATED FOR REMOVAL - dangerous!
    }

    public static void stopThreadSafe(Thread thread) {
        thread.interrupt();  // Proper replacement
        shutdownRequested = true;
    }

    // ============================================================
    // ISSUE 5: JAXB DatatypeConverter (removed from JDK 11+)
    // ============================================================
    public static String encodeBase64Legacy(byte[] data) {
        return DatatypeConverter.printBase64Binary(data);
    }

    public static byte[] decodeBase64Legacy(String data) {
        return DatatypeConverter.parseBase64Binary(data);
    }

    public static String encodeBase64Modern(byte[] data) {
        return Base64.getEncoder().encodeToString(data);  // Replacement
    }

    public static byte[] decodeBase64Modern(String data) {
        return Base64.getDecoder().decode(data);  // Replacement
    }

    // ============================================================
    // ISSUE 6: Runtime.exec(String) - Deprecated
    // ============================================================
    public static Process executeCommand(String command) throws IOException {
        return Runtime.getRuntime().exec(command);  // DEPRECATED
    }

    public static Process executeCommandModern(String... command) throws IOException {
        return new ProcessBuilder(command).redirectErrorStream(true).start();
    }

    // ============================================================
    // Legacy Date API (should use java.time)
    // ============================================================
    public static Date getCurrentDate() {
        return new Date();
    }

    public static Date addDays(Date date, int days) {
        return new Date(date.getTime() + days * 24L * 60L * 60L * 1000L);
    }

    public static java.time.LocalDateTime getCurrentDateTimeModern() {
        return java.time.LocalDateTime.now();
    }

    public static java.time.LocalDateTime addDaysModern(java.time.LocalDateTime dt, int days) {
        return dt.plusDays(days);
    }

    // ============================================================
    // File reading with default charset (behavior changed in Java 18+)
    // ============================================================
    public static String readFileDefaultCharset(File file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            return content.toString();
        }
    }

    public static String readFileModern(File file) throws IOException {
        return java.nio.file.Files.readString(file.toPath(), StandardCharsets.UTF_8);
    }

    // Demo method using multiple deprecated APIs
    @SuppressWarnings({"removal", "deprecation"})
    public static void demonstrateAllLegacyPatterns() throws Exception {
        URL url = new URL("https://example.com");
        System.out.println("URL: " + url);

        String javaVersion = AccessController.doPrivileged(
            (PrivilegedAction<String>) () -> System.getProperty("java.version")
        );
        System.out.println("Java: " + javaVersion);

        String encoded = DatatypeConverter.printBase64Binary("test".getBytes());
        System.out.println("Encoded: " + encoded);
    }
}
