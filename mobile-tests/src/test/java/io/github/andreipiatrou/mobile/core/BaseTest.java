package io.github.andreipiatrou.mobile.core;

import io.appium.java_client.AppiumDriver;
import io.github.andreipiatrou.mobile.config.MobileConfig;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public abstract class BaseTest implements TestWatcher {

    protected AppiumDriver driver;

    @BeforeEach
    void startDriver() {
        driver = DriverFactory.create();
        driver.manage().timeouts().implicitlyWait(MobileConfig.IMPLICIT_WAIT);
    }

    @AfterEach
    void stopDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        if (driver instanceof TakesScreenshot ts) {
            byte[] png = ts.getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(
                    "screenshot-on-failure-" + context.getDisplayName(),
                    "image/png",
                    new ByteArrayInputStream(png),
                    ".png");
        }
    }
}
