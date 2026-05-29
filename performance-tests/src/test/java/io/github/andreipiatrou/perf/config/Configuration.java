package io.github.andreipiatrou.perf.config;

public final class Configuration {

    public static final String BASE_URL = System.getProperty("perf.baseUrl", "http://localhost:8080");
    public static final int USERS = Integer.parseInt(System.getProperty("perf.users", "20"));
    public static final int DURATION_SECONDS = Integer.parseInt(System.getProperty("perf.duration", "60"));
    public static final int RAMP_SECONDS = Integer.parseInt(System.getProperty("perf.ramp", "10"));
    public static final int P95_MAX_MS = Integer.parseInt(System.getProperty("perf.p95MaxMs", "500"));
    public static final double MAX_ERROR_PERCENT =
            Double.parseDouble(System.getProperty("perf.maxErrorPercent", "1.0"));

    private Configuration() {}
}
