package io.github.andreipiatrou.mobile.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.andreipiatrou.mobile.core.BaseTest;
import io.github.andreipiatrou.mobile.pages.HomePage;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Mobile")
@Feature("ApiDemos navigation")
class NavigationTest extends BaseTest {

    @Test
    @Story("Open Views category")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("App opens on the home screen showing 'API Demos' title")
    @Description("Smoke test: app launches and the action-bar title is correct.")
    @Tag("smoke")
    void appLaunches_andShowsExpectedTitle() {
        HomePage home = new HomePage(driver);
        assertThat(home.getTitle()).isEqualTo("API Demos");
    }

    @Test
    @Story("Open Views category")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Tapping 'Views' lists the standard Views demos")
    void openingViews_displaysExpectedItems() {
        HomePage home = new HomePage(driver);
        var items = home.openViews().visibleItemTitles();
        assertThat(items).contains("Buttons", "Lists", "TextSwitcher");
    }
}
