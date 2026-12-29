package br.com.home.lab.softwaretesting.automation.selenium.webdriver.pageobject;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.LoadableComponent;

import java.util.Objects;

@Slf4j
public abstract class BasePage extends LoadableComponent<BasePage> {

    private final WebDriver webDriver;

    public BasePage(WebDriver webDriver) {
        this.webDriver = Objects.requireNonNull(webDriver);
    }

    public WebDriver getWebDriver() {
        return Objects.requireNonNull(webDriver);
    }

    /**
     * <p>The default behavior the page do nothing to load, its will loaded by the <i>BaseSeleniumTest</i>,
     * on <code>BaseSeleniumTest::access</code> method. <b>But if will be necessary you can implement this method(load),
     * but be aware what you are doing</b></p>
     * <p>Each BasePage instance must implement the
     * <code>LoadableComponemt::isLoaded</code> method</p>
     */
    @Override
    protected void load() {}

    @Override
    protected void isLoaded() throws Error {
        boolean loaded = false;
        try{
            loaded = isReady();
        }catch (Exception e){
            log.error("Error on checking whether page is loaded: {}", e.getMessage());
        }
        if(!loaded){
            throw new Error(String.format("%s is not loaded yet :/", this.getClass().getSimpleName()));
        }
    }

    protected abstract boolean isReady();
}
