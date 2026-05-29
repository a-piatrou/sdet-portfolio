package io.github.andreipiatrou.mobile.core;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.github.andreipiatrou.mobile.config.MobileConfig;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;

public final class DriverFactory {

    private DriverFactory() {}

    public static AppiumDriver create() {
        URL server = toUrl(MobileConfig.APPIUM_SERVER.toString());
        return switch (MobileConfig.PLATFORM) {
            case ANDROID -> new AndroidDriver(server, androidOptions());
            case IOS -> new IOSDriver(server, iosOptions());
        };
    }

    private static UiAutomator2Options androidOptions() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setDeviceName(MobileConfig.DEVICE_NAME)
                .setPlatformVersion(MobileConfig.PLATFORM_VERSION)
                .setNewCommandTimeout(java.time.Duration.ofSeconds(120))
                .setNoReset(false)
                .setAutoGrantPermissions(true);
        if (!MobileConfig.APP_PATH.isBlank()) {
            options.setApp(Path.of(MobileConfig.APP_PATH).toAbsolutePath().toString());
        }
        return options;
    }

    private static XCUITestOptions iosOptions() {
        XCUITestOptions options = new XCUITestOptions()
                .setPlatformName("iOS")
                .setAutomationName("XCUITest")
                .setDeviceName(MobileConfig.DEVICE_NAME)
                .setPlatformVersion(MobileConfig.PLATFORM_VERSION)
                .setNewCommandTimeout(java.time.Duration.ofSeconds(120));
        if (!MobileConfig.APP_PATH.isBlank()) {
            options.setApp(Path.of(MobileConfig.APP_PATH).toAbsolutePath().toString());
        }
        return options;
    }

    private static URL toUrl(String raw) {
        try {
            return new URL(raw);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid Appium server URL: " + raw, e);
        }
    }
}
