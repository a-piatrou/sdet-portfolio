package io.github.andreipiatrou.mobile.config;

import java.net.URI;
import java.time.Duration;

public final class MobileConfig {

    public static final Platform PLATFORM = Platform.from(System.getProperty("mobile.platform", "android"));
    public static final URI APPIUM_SERVER =
            URI.create(System.getProperty("mobile.appiumServer", "http://127.0.0.1:4723"));
    public static final String APP_PATH = System.getProperty("mobile.appPath", "");
    public static final String DEVICE_NAME = System.getProperty("mobile.deviceName", "Android Emulator");
    public static final String PLATFORM_VERSION = System.getProperty("mobile.platformVersion", "13");
    public static final Duration IMPLICIT_WAIT = Duration.ofSeconds(5);
    public static final Duration EXPLICIT_WAIT = Duration.ofSeconds(15);

    private MobileConfig() {}

    public enum Platform {
        ANDROID,
        IOS;

        static Platform from(String raw) {
            return switch (raw.toLowerCase()) {
                case "ios" -> IOS;
                default -> ANDROID;
            };
        }
    }
}
