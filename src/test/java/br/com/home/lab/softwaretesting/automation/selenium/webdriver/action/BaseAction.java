package br.com.home.lab.softwaretesting.automation.selenium.webdriver.action;

import br.com.home.lab.softwaretesting.automation.selenium.webdriver.pageobject.BasePage;
import br.com.home.lab.softwaretesting.automation.util.LoadConfigurationUtil;
import lombok.Getter;
import org.openqa.selenium.WebDriver;

import java.util.Objects;

public abstract class BaseAction<T extends BasePage> {

    private final WebDriver webDriver;

    @Getter
    private final String language;

    protected T page;

    public BaseAction(WebDriver webDriver, T page) {
        this.webDriver = Objects.requireNonNull(webDriver);
        this.page = page;
        this.page.get();
        this.language = LoadConfigurationUtil.getLanguage();
    }

    public WebDriver getWebDriver() {
        return Objects.requireNonNull(webDriver);
    }

    public abstract T getPage();
}
