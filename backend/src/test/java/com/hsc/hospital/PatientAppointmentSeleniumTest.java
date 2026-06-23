package com.hsc.hospital;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientAppointmentSeleniumTest {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Test
    void patientCanLoginPrepareArrangeAndSubmitAppointment() {
        Assumptions.assumeTrue(Boolean.getBoolean("selenium.e2e"),
                "Set -Dselenium.e2e=true to run the Selenium functional test.");

        String frontendUrl = System.getProperty("selenium.frontend.url", "http://localhost:8090");
        String patientId = System.getProperty("selenium.patient.id", "232089");
        String patientPassword = System.getProperty("selenium.patient.password", "123456");
        String section = System.getProperty("selenium.section", "神经内科");
        String doctorId = System.getProperty("selenium.doctor.id", "232189");
        String appointmentDate = System.getProperty("selenium.appointment.date", LocalDate.now().format(DATE));
        String arrangeId = doctorId + appointmentDate;

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            driver.get(frontendUrl);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".loginForm")));

            WebElement account = driver.findElement(By.cssSelector(".loginForm input[placeholder='请输入账号']"));
            WebElement password = driver.findElement(By.cssSelector(".loginForm input[placeholder='请输入密码']"));
            WebElement captcha = driver.findElement(By.cssSelector(".captcha-input input"));
            account.sendKeys(patientId);
            password.sendKeys(patientPassword);

            Object captchaCode = ((JavascriptExecutor) driver).executeScript(
                    "return document.querySelector('.login-index').__vue__.captchaCode;");
            captcha.sendKeys(String.valueOf(captchaCode));
            driver.findElement(By.cssSelector(".login-btn")).click();
            wait.until(ExpectedConditions.urlContains("patientLayout"));

            prepareArrange(driver, frontendUrl, arrangeId, appointmentDate, doctorId);

            driver.get(frontendUrl + "/#/sectionMessage?sectionOpt=" + section);
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".dateUl button")));
            String monthDay = appointmentDate.substring(5);
            driver.findElements(By.cssSelector(".dateUl button")).stream()
                    .filter(button -> button.getText().contains(monthDay))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Cannot find date button " + monthDay))
                    .click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".el-table__body")));
            driver.findElements(By.xpath("//button[contains(.,'挂号')]")).stream()
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Cannot find appointment button"))
                    .click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".el-dialog")));
            driver.findElement(By.cssSelector(".el-dialog .el-select input")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".el-select-dropdown__item")));
            driver.findElements(By.cssSelector(".el-select-dropdown__item")).get(0).click();
            driver.findElements(By.xpath("//button[contains(.,'确')]")).stream()
                    .filter(WebElement::isDisplayed)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Cannot find confirm button"))
                    .click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".el-message--success")));
            driver.get(frontendUrl + "/#/myOrder");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".el-table")));
            assertTrue(driver.getPageSource().contains(patientId) || driver.getPageSource().contains(appointmentDate));
        } finally {
            driver.quit();
        }
    }

    private void prepareArrange(WebDriver driver, String frontendUrl, String arId, String arTime, String doctorId) {
        Map<String, Object> params = new HashMap<>();
        params.put("arId", arId);
        params.put("arTime", arTime);
        params.put("dId", doctorId);
        params.put("totalSlots", "20");
        ((JavascriptExecutor) driver).executeAsyncScript(
                "const done = arguments[arguments.length - 1];" +
                        "const params = new URLSearchParams(arguments[0]);" +
                        "const token = sessionStorage.getItem('token');" +
                        "fetch('" + frontendUrl + "/api/arrange/deleteArrange?arId=' + arguments[0].arId, " +
                        "{headers: {token}}).finally(() => " +
                        "fetch('" + frontendUrl + "/api/arrange/addArrange?' + params.toString(), " +
                        "{headers: {token}})).then(r => r.json()).then(done).catch(e => done({status: 500, msg: e.message}));",
                params
        );
    }
}
