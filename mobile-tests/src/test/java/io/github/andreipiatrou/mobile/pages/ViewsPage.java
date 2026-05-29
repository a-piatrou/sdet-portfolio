package io.github.andreipiatrou.mobile.pages;

import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Step;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class ViewsPage extends BasePage {

    private static final By LIST_ITEMS = By.className("android.widget.TextView");

    public ViewsPage(AppiumDriver driver) {
        super(driver);
    }

    @Step("Collect visible Views menu item titles")
    public List<String> visibleItemTitles() {
        return driver.findElements(LIST_ITEMS).stream()
                .map(WebElement::getText)
                .filter(s -> s != null && !s.isBlank())
                .toList();
    }

    @Step("Tap on Views menu item: {label}")
    public ViewsPage tapItem(String label) {
        tap(By.xpath("//android.widget.TextView[@text='" + label + "']"));
        return this;
    }
}
