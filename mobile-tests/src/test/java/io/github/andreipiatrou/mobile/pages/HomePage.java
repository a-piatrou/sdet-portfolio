package io.github.andreipiatrou.mobile.pages;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class HomePage extends BasePage {

    private static final By VIEWS_CATEGORY = By.xpath("//android.widget.TextView[@text='Views']");
    private static final By APP_CATEGORY = By.xpath("//android.widget.TextView[@text='App']");
    private static final By TITLE_BAR = By.id("android:id/action_bar_title");

    public HomePage(AppiumDriver driver) {
        super(driver);
    }

    @Step("Open the Views category")
    public ViewsPage openViews() {
        tap(VIEWS_CATEGORY);
        return new ViewsPage(driver);
    }

    @Step("Open the App category")
    public HomePage openApp() {
        tap(APP_CATEGORY);
        return this;
    }

    @Step("Read the action-bar title")
    public String getTitle() {
        return waitVisible(TITLE_BAR).getText();
    }
}
