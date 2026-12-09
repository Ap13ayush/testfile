package com.ayush.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Explicit wait helpers to ensure reliable synchronization without Thread.sleep.
 */
public final class WaitUtils {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    private WaitUtils() {
    }

    public static WebDriverWait getWait(WebDriver driver) {
        return new WebDriverWait(driver, DEFAULT_TIMEOUT);
    }

    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement waitForVisible(WebDriver driver, WebElement element) {
        return getWait(driver).until(ExpectedConditions.visibilityOf(element));
    }

    public static boolean waitForInvisible(WebDriver driver, WebElement element) {
        return getWait(driver).until(ExpectedConditions.invisibilityOf(element));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static WebElement waitForClickable(WebDriver driver, WebElement element) {
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    public static List<WebElement> waitForAllVisible(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static boolean waitForUrlContains(WebDriver driver, String fragment) {
        return getWait(driver).until(ExpectedConditions.urlContains(fragment));
    }

    public static void waitForSelectOptionsLoaded(WebDriver driver, By selectLocator) {
        getWait(driver).until(d -> d.findElements(selectLocator).stream()
                .findFirst()
                .map(sel -> sel.findElements(By.tagName("option")).size() > 1)
                .orElse(false));
    }

    public static void waitForNonEmptyText(WebDriver driver, WebElement element) {
        getWait(driver).until(d -> element.isDisplayed() && !element.getText().trim().isEmpty());
    }

    public static void waitForAjaxIdle(WebDriver driver) {
        getWait(driver).until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript(
                "return !window.jQuery || window.jQuery.active === 0;")));
    }
}
