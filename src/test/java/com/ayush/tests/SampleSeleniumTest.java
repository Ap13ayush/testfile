package com.ayush.tests;

import com.ayush.base.BaseTest;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SampleSeleniumTest extends BaseTest {

    @Test
    public void verifyPageTitleAndHeading() {
        getDriver().get("data:text/html;charset=utf-8,<html><head><title>Selenium TestNG</title></head><body><h1 id='msg'>Ready</h1></body></html>");
        Assert.assertEquals(getDriver().getTitle(), "Selenium TestNG");
        Assert.assertEquals(getDriver().findElement(By.id("msg")).getText(), "Ready");
    }
}
