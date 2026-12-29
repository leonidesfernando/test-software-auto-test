package br.com.home.lab.softwaretesting.automation.selenium.webdriver.helper;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.stream.Stream;

@Slf4j
public class SeleniumUtil {

    private static final int DEFAULT_TIMEOUT_SECONDS = 60;
    private static final int DEFAULT_POLLING_SECONDS = 1;

    public static void waitTillUrlContains(WebDriver driver, String fractionUrl) {
        fluentWait(driver).until(ExpectedConditions.urlContains(fractionUrl));
    }

    public static void waitToBeClickable(WebDriver driver, By by) {
        fluentWait(driver).until(ExpectedConditions.elementToBeClickable(by));
    }

    public static void scrollToElement(WebDriver driver, By by) {
        WebElement element = driver.findElement(by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        fluentWait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement findElementBy(WebDriver driver, By by) {
        return driver.findElement(by);
    }

    public static WebElement waitForElementVisible(WebDriver driver, WebElement element) {
        return fluentWait(driver)
                .until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForElementVisible(WebDriver driver, By by) {
        return fluentWait(driver)
                .until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static Wait<WebDriver> fluentWait(WebDriver driver){
        return fluentWait(driver,
                DEFAULT_TIMEOUT_SECONDS,
                DEFAULT_POLLING_SECONDS);
    }

    public static Boolean waitForElementInvisible(WebDriver driver, By by) {
        return fluentWait(driver)
                .until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public static Boolean waitForElementInvisible(WebDriver driver, WebElement element, int timeoutSeconds) {
        return fluentWait(driver, timeoutSeconds, 200)
                .until(ExpectedConditions.invisibilityOf(element));
    }

    public static Wait<WebDriver> fluentWait(WebDriver driver, int timeout, int polling) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeout))
                .pollingEvery(Duration.ofSeconds(polling))
                .ignoring(StaleElementReferenceException.class);
    }

    public static WebElement waitForPresenceOfXpath(WebDriver driver, String xpath) {
        return waitForPresenceBy(driver, By.xpath(xpath));
    }

    public static void waitAjaxCompleted(WebDriver driver){
        fluentWait(driver)
                .until(dr -> String
                        .valueOf(((JavascriptExecutor) dr).executeScript(
                                "return document.readyState")
                        )
                        .equals("complete"));
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(200));
    }

    public static void fillOutInputWithJS(WebDriver driver, WebElement input, String value){

        waitForElementVisible(driver, input);
        String script = "let element = arguments[0];"
                + "let value = arguments[1];"
                + "element.value = value;"
                + "element.dispatchEvent(new Event('input'));"
                + "element.dispatchEvent(new Event('change'));";

        ((JavascriptExecutor) driver).executeScript(script, input, value);
    }

    public static void jsClick(WebDriver driver, By by) {
        WebElement element = driver.findElement(by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public static WebElement waitForPresenceBy(WebDriver driver, By by) {
        return fluentWait(driver)
                .until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public static Path waitForExcelFile(Duration timeout)
            throws IOException, InterruptedException {

        Path dir = Paths.get(SeleniumBootstrap.getDownloadDir());

        long deadline = System.nanoTime() + timeout.toNanos();

        Path candidate = null;
        long previousSize = -1;
        long lastSizeChange = 0;

        while (System.nanoTime() < deadline) {

            try (Stream<Path> stream = Files.list(dir)) {
                candidate = stream
                        .filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString()
                                .toLowerCase().startsWith("export"))
                        .filter(SeleniumUtil::isExcelFile)
                        .findFirst()
                        .orElse(null);
            }

            if (candidate != null) {
                long currentSize = Files.size(candidate);

                if (currentSize != previousSize) {
                    previousSize = currentSize;
                    lastSizeChange = System.nanoTime();
                } else if (currentSize > 0 &&
                        System.nanoTime() - lastSizeChange >=
                                Duration.ofMillis(1500).toNanos()) {
                    return candidate;
                }
            }

            Thread.sleep(200);
        }

        throw new IOException(
                "Excel file starting with 'export' not found or not fully downloaded within "
                        + timeout);
    }

    private static boolean isExcelFile(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        return name.endsWith(".xlsx") || name.endsWith(".xls");
    }
}
