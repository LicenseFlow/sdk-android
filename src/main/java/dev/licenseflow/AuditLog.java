package dev.licenseflow.sdk;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.Locale;
import okhttp3.Interceptor;
import okhttp3.Response;
import okio.Buffer;

/** Opt-in, best-effort local text activity log; never logs payloads or URLs. */
public final class AuditLog implements Interceptor {
    private final boolean enabled;
    private final Path directory;
    private static final Object LOCK = new Object();
    public AuditLog() { this(null, null); }
    public AuditLog(Boolean enabled, java.io.File directory) {
        String flag = System.getenv("LICENSEFLOW_AUDIT_LOG");
        this.enabled = enabled != null ? enabled : flag != null && java.util.Arrays.asList("1", "true", "yes").contains(flag.toLowerCase(Locale.ROOT));
        String override = System.getenv("LICENSEFLOW_AUDIT_DIR");
        String local = System.getenv("LOCALAPPDATA");
        this.directory = directory != null ? directory.toPath() : override != null ? Paths.get(override) :
            System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win") && local != null ? Paths.get(local, "LicenseFlow", "logs") : Paths.get(System.getProperty("user.home", "."), ".licenseflow", "logs");
    }
    public static String mask(String key) {
        if (key == null || key.isEmpty()) return "-";
        if (key.length() <= 4) return "****";
        return "****-" + key.substring(key.length()-4).replaceAll("[^A-Za-z0-9]", "_");
    }
    private static String safe(String value) {
        return value == null ? "-" : value.replaceAll("[^A-Za-z0-9._-]", "_").substring(0, Math.min(value.length(), 120));
    }
    @Override public Response intercept(Chain chain) throws IOException {
        if (!enabled) return chain.proceed(chain.request());
        long start = System.nanoTime(); int status = 0; String rid = "-"; String key = null;
        String path = chain.request().url().encodedPath();
        String action = path.replaceFirst("^/(functions/)?v1/", "").split("/")[0];
        try {
            if (chain.request().body() != null && !chain.request().body().isOneShot() && !chain.request().body().isDuplex()) {
                Buffer b = new Buffer(); chain.request().body().writeTo(b);
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\\"(?:license_key|licenseKey)\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"").matcher(b.readUtf8());
                if (m.find()) key = m.group(1);
            }
        } catch (Exception ignored) { }
        try {
            Response response = chain.proceed(chain.request()); status = response.code(); rid = response.header("x-request-id", "-"); return response;
        } finally {
            write(action, key, status, (System.nanoTime()-start)/1000000, rid);
        }
    }
    private void write(String action, String key, int status, long duration, String rid) {
        synchronized (LOCK) {
            try {
                Instant now = Instant.now(); String day = now.toString().substring(0,10);
                String line = now + " | actor=app | action=" + safe(action) + " | license=" + mask(key) + " | result=" + (status >= 200 && status < 400 ? "ok" : "error") + " | status=" + (status == 0 ? "-" : status) + " | duration_ms=" + duration + " | request_id=" + safe(rid) + "\n";
                Files.createDirectories(directory);
                Path file = directory.resolve("licenseflow-audit-" + day + ".txt");
                for (int i=1; Files.exists(file) && Files.size(file)>=10*1024*1024; i++) file=directory.resolve("licenseflow-audit-"+day+"."+i+".txt");
                Files.write(file, line.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "licenseflow-audit-*.txt")) {
                    for (Path old : files) if (Files.getLastModifiedTime(old).toMillis() < now.toEpochMilli()-14L*86400000) Files.deleteIfExists(old);
                }
            } catch (Exception ignored) { /* Logging must not break requests. */ }
        }
    }
}
