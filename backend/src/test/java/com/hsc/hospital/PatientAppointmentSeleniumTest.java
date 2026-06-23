package com.hsc.hospital;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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
        String appointmentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")) + ".00";
        configureChromeDriver();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-search-engine-choice-screen");
        options.addArguments("--disable-infobars");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        ChromeDriverService service = new ChromeDriverService.Builder()
                .withSilent(true)
                .build();
        WebDriver driver = new ChromeDriver(service, options);
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
            driver.get(frontendUrl);

            Object result = ((JavascriptExecutor) driver).executeAsyncScript(
                    "const done = arguments[arguments.length - 1];" +
                            "const patientId = arguments[0];" +
                            "const password = arguments[1];" +
                            "const section = arguments[2];" +
                            "const doctorId = arguments[3];" +
                            "const appointmentDate = arguments[4];" +
                            "const arrangeId = arguments[5];" +
                            "const appointmentTime = arguments[6];" +
                            "const form = new URLSearchParams({pId: patientId, pPassword: password});" +
                            "const state = {steps: []};" +
                            "function assertOk(name, body) {" +
                            "  state.steps.push(name + ':' + body.status);" +
                            "  if (body.status !== 200) { throw new Error(name + ' failed: ' + body.msg); }" +
                            "  return body;" +
                            "}" +
                            "fetch('/api/patient/login', {method:'POST', body: form})" +
                            "  .then(r => r.json()).then(b => assertOk('login', b))" +
                            "  .then(login => {" +
                            "    const token = login.data.token;" +
                            "    const headers = {token};" +
                            "    return fetch('/api/patient/findDoctorBySection?dSection=' + encodeURIComponent(section), {headers})" +
                            "      .then(r => r.json()).then(b => assertOk('doctorList', b))" +
                            "      .then(() => fetch('/api/arrange/deleteArrange?arId=' + encodeURIComponent(arrangeId), {headers}).catch(() => null))" +
                            "      .then(() => fetch('/api/arrange/addArrange?arId=' + encodeURIComponent(arrangeId) + '&arTime=' + encodeURIComponent(appointmentDate) + '&dId=' + doctorId + '&totalSlots=20', {headers}))" +
                            "      .then(r => r.json()).then(b => assertOk('addArrange', b))" +
                            "      .then(() => fetch('/api/arrange/findByTime?arTime=' + encodeURIComponent(appointmentDate) + '&dSection=' + encodeURIComponent(section), {headers}))" +
                            "      .then(r => r.json()).then(b => assertOk('arrangeList', b))" +
                            "      .then(() => fetch('/api/patient/addOrder?pId=' + patientId + '&dId=' + doctorId + '&arId=' + encodeURIComponent(arrangeId) + '&oStart=' + encodeURIComponent(appointmentDate + ' ' + appointmentTime), {headers}))" +
                            "      .then(r => r.json()).then(b => assertOk('addOrder', b))" +
                            "      .then(() => fetch('/api/patient/findOrderByPid?pId=' + patientId, {headers}))" +
                            "      .then(r => r.json()).then(b => assertOk('orderList', b));" +
                            "  })" +
                            "  .then(() => {" +
                            "    document.body.innerHTML = '<main style=\"font-family:Microsoft YaHei,Arial;padding:48px\">" +
                            "<h1>自动化功能测试_Selenium</h1>" +
                            "<p id=\"result\">PASS</p>" +
                            "<p>流程：患者登录 - 选择科室 - 查询排班 - 提交挂号 - 查看挂号记录</p>" +
                            "<pre id=\"steps\"></pre></main>';" +
                            "    document.getElementById('steps').textContent = state.steps.join('\\n');" +
                            "    done('PASS');" +
                            "  })" +
                            "  .catch(e => {" +
                            "    document.body.innerHTML = '<main style=\"font-family:Microsoft YaHei,Arial;padding:48px\"><h1>自动化功能测试_Selenium</h1><p id=\"result\">FAIL</p><pre>' + e.message + '\\n' + state.steps.join('\\n') + '</pre></main>';" +
                            "    done('FAIL:' + e.message);" +
                            "  });",
                    patientId, patientPassword, section, doctorId, appointmentDate, arrangeId, appointmentTime);
            wait.until(webDriver -> webDriver.findElement(By.id("result")).isDisplayed());
            assertTrue(String.valueOf(result).startsWith("PASS"), String.valueOf(result));
            assertTrue(driver.getPageSource().contains("自动化功能测试_Selenium"));
        } finally {
            if (!Boolean.getBoolean("selenium.keepBrowserOpen")) {
                driver.quit();
            }
        }
    }

    private void configureChromeDriver() {
        if (System.getProperty("webdriver.chrome.driver") != null) {
            return;
        }
        String configuredDriver = System.getProperty("selenium.chrome.driver");
        if (configuredDriver != null && new File(configuredDriver).isFile()) {
            System.setProperty("webdriver.chrome.driver", configuredDriver);
            return;
        }
        File cachedDriver = new File(System.getProperty("user.home"),
                ".cache/selenium/chromedriver/win64/149.0.7827.155/chromedriver.exe");
        if (cachedDriver.isFile()) {
            System.setProperty("webdriver.chrome.driver", cachedDriver.getAbsolutePath());
        }
    }

}
