package Utilities;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import io.qameta.allure.AllureLifecycle;
import io.qameta.allure.Attachment;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.SystemUtils;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestClass;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.Test;
import org.yaml.snakeyaml.Yaml;
import java.io.*;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.function.Function;

import static Utilities.DriverSetup.driver;

public class CommonUtilities {
    AllureLogger logger  = new AllureLogger();
    private WebDriverWait customWait;
    private static final String DEFAULT_PLATFORM = "Android";
    private static final String DEFAULT_DEVICE = "emulator-5554";
    private static final String DEFAULT_TIMEOUT = "2";
    static final String USER_DIR_CONSTANT = "user.dir";
    private static final String APK_NAME_VERSION = "APK_NAME_VERSION";
    private static String suiteName;
    public static String platform;
    private static String device;
    static WebDriverWait wait;
    private static String defaultTimeout;
    private static Map<String, String> envAttributes;
    private static Map<String, HashMap<String, String>> testCasesData;
    private static Map<String, String> testCaseAttributes;

    public void customWait(Enum<?> enumValue, int time) throws InterruptedException {
        customHardWait(1);
        By locator = getLocator(enumValue);

        // Wait for element to be present in DOM
        WebElement element = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(time))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .ignoring(ElementNotInteractableException.class)
                .ignoring(InvalidElementStateException.class)
                .ignoring(ElementClickInterceptedException.class)
                .until(new Function<WebDriver, WebElement>() {
                    @Override
                    public WebElement apply(WebDriver driver) {
                        return driver.findElement(locator);
                    }
                });

        // Now wait for it to be clickable
        new WebDriverWait(driver, Duration.ofSeconds(time))
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    public void customHardWait(int time) throws InterruptedException {
        Thread.sleep(time * 1000L);
    }
    public boolean verifyElementIsVisible(Enum<?> enumValue) {
        WebElement elementToCheck = getElement(driver, enumValue);
        WebDriverWait wait = new WebDriverWait(driver,Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOf(elementToCheck));
        return elementToCheck.isDisplayed();
    }

    public void verifyText(Enum<?> enumValue, String expectedText) {
        String actualText = getElementText(enumValue);
        Assertions.assertThat(actualText).isEqualTo(expectedText);
    }

    public String getTestData(String attributeKey) {
        verifyAttribute(testCaseAttributes, attributeKey, "Attribute is not present in Test case data in TestData.yaml : ");
        return testCaseAttributes.get(attributeKey);
    }

    public static By getLocator(Enum<?> enumValue) {
        By locator;
        String enumKey = enumValue.name();
        String locatorType = enumKey.substring(enumKey.lastIndexOf("_") + 1);

        switch (locatorType) {
            case "ACCESSIBILITYID":
            locator = AppiumBy.accessibilityId(enumValue.toString());
            return locator;
            case "UIAUTOMATOR":
                locator = AppiumBy.androidUIAutomator(enumValue.toString());
                return locator;
            case "IOSPREDICATE":
                locator = AppiumBy.iOSNsPredicateString(enumValue.toString());
                return locator;
            case "ID":
                locator = By.id(enumValue.toString());
                return locator;
            case "NAME":
                locator = By.name(enumValue.toString());
                return locator;
            case "CLASSNAME":
                locator = By.className(enumValue.toString());
                return locator;
            case "LINKTEXT":
                locator = By.linkText(enumValue.toString());
                return locator;
            case "PARTIALLINKTEXT":
                locator = By.partialLinkText(enumValue.toString());
                return locator;
            case "XPATH":
                locator = By.xpath(enumValue.toString());
                return locator;
            case "CSS":
                locator = By.cssSelector(enumValue.toString());
                return locator;
            case "TAGNAME":
                locator = By.tagName(enumValue.toString());
                return locator;
            default:
                throw new CustomExceptions(
                        "Locator " + enumValue.name() + " is not correct at " + enumValue.getDeclaringClass());
        }
    }

    public void initPlatform(ITestContext context) {
        platform = context.getCurrentXmlTest().getParameter("browser");
        if (platform == null || platform.equals("${browser}")) {
            platform = DEFAULT_PLATFORM;
        } else {
            platform = context.getCurrentXmlTest().getParameter("browser");
        }
    }

    public void validateSuite(ITestContext context) {
        suiteName = context.getCurrentXmlTest().getSuite().getName();
        logger.logStep("Suite Name = " + suiteName);
    }

    public void setupDefaultTimeout(ITestContext context) {
        defaultTimeout = context.getCurrentXmlTest().getParameter("defaultTimeout");
        if (defaultTimeout == null || defaultTimeout.equals("${defaultTimeout}")) {
            defaultTimeout = DEFAULT_TIMEOUT;
        } else {
            defaultTimeout = context.getCurrentXmlTest().getParameter(("defaultTimeout"));
        }
        logger.logStep("The default timeout is set for waiting operations : " + defaultTimeout);
    }

    public static String getCurrentDateTimeStamp() {
        SimpleDateFormat formDate = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
        return formDate.format(new Date());
    }

    public void setTestCaseNameInAllure(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        if (method.isAnnotationPresent(Test.class) && !method.getAnnotation(Test.class).testName().isBlank()) {
            Test test = method.getAnnotation(Test.class);
            AllureLifecycle lifecycle = Allure.getLifecycle();
            lifecycle.updateTestCase(testResult -> testResult.setName(test.testName()));
        } else {
            logger.logStep("testName property is missing in @Test annotation of method : " + result.getName() + "in Test Class "
                    + result.getTestClass().getName());
        }
    }



    public void loadTestCaseData(ITestResult result) {
        String currentMethodName = result.getMethod().getMethodName();
        logger.logStep("Loading Test data for Method : " + currentMethodName);
        testCaseAttributes = new HashMap<>();
        try {
            if (testCasesData.containsKey(currentMethodName) && testCasesData.size() != 0) {
                for (Map.Entry<String, String> entry : testCasesData.get(currentMethodName).entrySet()) {
                    testCaseAttributes.put(entry.getKey(), entry.getValue());
                }
            } else {
                logger.logStep("WARNING: Test Case Data is not present in TestData.yaml for Method : " + currentMethodName);
            }
        }
        catch(Exception e){
            logger.logStep("WARNING: Test Case Data is not present in TestData.yaml for Method : " + currentMethodName);
        }
    }

    public void loadTestClassData(ITestClass testClass) {
        String className = testClass.getRealClass().getSimpleName();
        logger.logStep("Loading Test data for Class : " + className);
        testCasesData = new HashMap<>();
        Map<String, Object> classData = readYamlFile("TestData.yaml");
        List<HashMap<String, HashMap<String, String>>> testCaseDataList = (List<HashMap<String, HashMap<String, String>>>) classData.get(className);
        if (testCaseDataList != null && !testCaseDataList.isEmpty()) {
            for (HashMap<String, HashMap<String, String>> testCase : testCaseDataList) {
                for (Map.Entry<String, HashMap<String, String>> entry : testCase.entrySet()) {
                    testCasesData.put(entry.getKey(), entry.getValue());
                }
            }
        } else {
            logger.logStep("WARNING: Test Data is not present in TestData.yaml for Class : " + className);
        }
    }

    public void  readEnvironmentData(ITestContext context) {
        HashMap<String, Object> result = readYamlFile("Environments.yaml");
        envAttributes = new HashMap<>();
        platform = context.getCurrentXmlTest().getParameter("environment");
        if (platform == null || platform.equals("${environment}")) {
            platform = DEFAULT_PLATFORM.toUpperCase();
        } else {
            platform = context.getCurrentXmlTest().getParameter("environment").toUpperCase();
        }
        logger.logStep("Reading the Environment Details for : " + platform);
        if (result.containsKey(platform)) {
            HashMap<String, String> envDetails = (HashMap<String, String>) result.get(platform);
            for (Map.Entry<String, String> entry : envDetails.entrySet()) {
                envAttributes.put(entry.getKey(), entry.getValue());
            }
        } else {
            throw new CustomExceptions("Invalid Environment detail is present in testng xml file or Environments.yaml file : " + platform);
        }
    }

    private static HashMap<String, Object> readYamlFile(String fileName) {
        Yaml yaml = new Yaml();
        String filePath = System.getProperty(USER_DIR_CONSTANT) + File.separator + "src" + File.separator + "resources" + File.separator + "TestData" + File.separator + fileName;
        InputStream inputStream;
        try {
            inputStream = new FileInputStream(filePath);
        } catch (FileNotFoundException e) {
            throw new CustomExceptions(
                    "The Specified file : " + fileName + " is not present in specified file Path : " + filePath);
        }
        return yaml.load(inputStream);
    }

    public String getEnvironmentData(String attributeKey) {
        verifyAttribute(envAttributes, attributeKey,
                "Environment Attribute is not present for Environment - " + platform + " in Environments.yaml file : " + attributeKey);
        return envAttributes.get(attributeKey);
    }
        public void verifyAttribute(Map<String, String> dataMap, String attributeKey, String message) {
            if (!dataMap.containsKey(attributeKey)) {
                throw new CustomExceptions(message + attributeKey);
            }
        }

    public void setAllureEnvironment(ITestContext context) {
        suiteName = context.getCurrentXmlTest().getSuite().getName();
        if (!"Default Suite".equalsIgnoreCase(suiteName) && !"Local Test Suite".equalsIgnoreCase(suiteName)) {
            platform = context.getCurrentXmlTest().getParameter("browser");
            device = context.getCurrentXmlTest().getParameter("device");
            if (platform == null || platform.equals("${browser}")) {
                platform = DEFAULT_PLATFORM;
            }
            if (device == null || device.equals("${environment}")) {
                device = DEFAULT_DEVICE;
            }
            platform = platform.toLowerCase();
            device = device.toLowerCase();
            String filePath = System.getProperty(USER_DIR_CONSTANT) + File.separator + "allure-results" + File.separator
                    + "environment.properties";
            Properties props = new Properties();
            try (FileInputStream in = new FileInputStream(filePath)) {
                props.load(in);
            } catch (FileNotFoundException e1) {
                logger.logStep("Allure Environment property file is not present in allure-results folder.");
            } catch (IOException e1) {
                logger.logStep("There is problem while loading the environment.properties file.");
            }
            try (FileOutputStream out = new FileOutputStream(filePath)) {
                props.setProperty("Platform", platform.substring(0, 1).toUpperCase() + platform.substring(1));
                props.setProperty("Device", device.substring(0, 1).toUpperCase() + device.substring(1));
                props.setProperty("APK Name and Version", getEnvironmentData(APK_NAME_VERSION));
                props.setProperty("Operating System", System.getProperty("os.name"));
                props.store(out, null);
            } catch (FileNotFoundException e1) {
                throw new CustomExceptions("Allure Environment property file is not present in allure-results folder.");
            } catch (IOException e1) {
                throw new CustomExceptions("There is problem while loading the environment.properties file.");
            }
        }
    }

    public void deleteAllureReportsAndAttachments() {
        deleteExistingAllureReports();
        deleteExistingAttachments();
    }

    private  void deleteExistingAttachments() {
        File scriptScreenshots = new File(System.getProperty(USER_DIR_CONSTANT) + File.separator + "screenshots");
        if (scriptScreenshots.exists() && scriptScreenshots.isDirectory()) {
            try {
                for (File f : scriptScreenshots.listFiles()) {
                    FileUtils.forceDelete(f);
                }
                logger.logStep("Cleaned up the old Screen Screenshots !!");
            } catch (Exception e) {
                throw new CustomExceptions(
                        "There is problem while deleting the old screen Screenshots from screenshots folder."
                                + e.getMessage());
            }
        }
    }

    private void deleteExistingAllureReports() {
        File allureResults = new File(System.getProperty(USER_DIR_CONSTANT) + File.separator + "allure-results");
        if (allureResults.exists() && allureResults.isDirectory()) {
            try {
                for (File f : allureResults.listFiles()) {
                    if (!f.getName().equalsIgnoreCase("environment.properties")
                            && !f.getName().equalsIgnoreCase("categories.json")) {
                        FileUtils.forceDelete(f);
                    }
                }
                logger.logStep("Cleaned up the old allure reports !!");
            } catch (Exception e) {
                throw new CustomExceptions(
                        "There is problem while deleting the old allure reports from allure-results folder."
                                + e.getMessage());
            }
        }
    }

    public void generateAllureReport(ITestContext context) {
        if (!"Default Suite".equalsIgnoreCase(context.getSuite().getName())) {
            if (SystemUtils.IS_OS_WINDOWS) {
                try {
                    Runtime.getRuntime().exec("cmd /c start cmd.exe /K \"allure serve allure-results\"");
                } catch (IOException e) {
                    logger.logStep("Failed to generate allure report: " + e.getMessage());
                    logger.logStep("Allure report needs to be manually generated for now");
                }
            } else if (SystemUtils.IS_OS_LINUX) {
                try {
                    String[] args = new String[]{"/bin/sh", "-c", "allure serve allure-results"};
                    new ProcessBuilder(args).start();
                } catch (IOException e) {
                    logger.logStep("Failed to generate allure report: " + e.getMessage());
                    logger.logStep("Allure report needs to be manually generated for now");
                }
            } else if (SystemUtils.IS_OS_MAC) {
                try {
                    String[] args = new String[]{"/bin/zsh", "-c", "allure serve allure-results"};
                    new ProcessBuilder(args).start();
                } catch (IOException e) {
                    logger.logStep("Failed to generate allure report: " + e.getMessage());
                    logger.logStep("Allure report needs to be manually generated for now");
                }
            } else {
                logger.logStep("Allure report needs to be manually generated for now");
            }
        }
    }

    public void captureScreenshot(String methodName) {

        try {
            File fileObj = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(fileObj, new File(System.getProperty(USER_DIR_CONSTANT) + "/screenshots/" + methodName
                    + "_" + getCurrentDateTimeStamp() + "driver" + ".png"));
        }
        catch (Exception e) {
            logger.logStep("Issue while capturing screenshot : " + e.getMessage());
        }
    }
    @Attachment(value = "{0}", type = "image/png")
    public byte[] captureAllureScreenshot() {
        try {
            if (driver != null) {
                logger.logStep("Capturing screenshot for allure");
                return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            } else {
                logger.logStep("Unable to capture screenshot for Allure because the browser is already closed.");
                return new byte[0];
            }
        } catch (WebDriverException e) {
            logger.logStep("Error capturing screenshot: " + e.getMessage());
            return new byte[0];
        }
    }



    private void waitForElementIsVisible(WebDriver driver, By locator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }


    public WebElement getElement(WebDriver driver, Enum<?> enumValue) {
        By locator = getLocator(enumValue);
        waitForElementIsVisible(driver, locator);
        return driver.findElement(locator);
    }

    private void waitForElementIsClickable(WebElement element) {
        wait = new WebDriverWait(driver,Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    public void clickElement(Enum<?> enumValue) {
        try {
            WebElement element = getElement(driver, enumValue);
            waitForElementIsClickable(element);
            element.click();
        } catch (Exception e) {
            Assert.fail("Failed to click element: " + e.getMessage());
        }
    }

    public void enterText(Enum<?> enumValue, String text) {
        try {
            WebElement element = getElement(driver, enumValue);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            element.clear();
            element.sendKeys(text);
            logger.logStep("Entered text: '" + text + "'");
        } catch (Exception e) {
            Assert.fail("Failed to enter text: " + e.getMessage());
        }
    }

    public String getElementText(Enum<?> enumValue) {
        try {
            WebElement element = getElement(driver, enumValue);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            String text = element.getText();
            logger.logStep("Got element text: " + text);
            return text;
        } catch (Exception e) {
            Assert.fail("Failed to get text: " + e.getMessage());
            return null;
        }
    }

    public boolean isElementDisplayed(Enum<?> enumValue) {
        try {
            WebElement element = getElement(driver, enumValue);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            boolean displayed = element.isDisplayed();
            return displayed;
        } catch (Exception e) {
            Assert.fail("Element not displayed: " + e.getMessage());
            return false;
        }
    }

    public void longPressElement(Enum<?> enumValue) {
        try {
            WebElement element = getElement(driver, enumValue);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            new io.appium.java_client.TouchAction<>(driver)
                    .longPress(new io.appium.java_client.touch.offset.ElementOption().withElement(element))
                    .release()
                    .perform();
            System.out.println("Long pressed element.");
        } catch (Exception e) {
            Assert.fail("Failed to long press: " + e.getMessage());
        }
    }

    public void tapElement(Enum<?> enumValue) {
        try {
            WebElement element = getElement(driver, enumValue);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            new io.appium.java_client.TouchAction<>(driver)
                    .tap(new io.appium.java_client.touch.offset.ElementOption().withElement(element))
                    .perform();
            System.out.println("Tapped on element.");
        } catch (Exception e) {
            Assert.fail("Failed to tap: " + e.getMessage());
        }
    }

    public void swipe(int startX, int startY, int endX, int endY, int duration) {
        try {
            new io.appium.java_client.TouchAction<>(driver)
                    .press(point(startX, startY))
                    .waitAction(io.appium.java_client.touch.WaitOptions.waitOptions(java.time.Duration.ofMillis(duration)))
                    .moveTo(point(endX, endY))
                    .release()
                    .perform();
            System.out.println("Swiped successfully.");
        } catch (Exception e) {
            Assert.fail("Failed to swipe: " + e.getMessage());
        }
    }

    public void hideKeyboard() {
        try {
            driver.hideKeyboard();
            System.out.println("Keyboard hidden.");
        } catch (Exception e) {
            Assert.fail("Failed to hide keyboard: " + e.getMessage());
        }
    }

    public WebElement  findElement(By locator) {
        try {
            WebElement  element = driver.findElement(locator);
            wait = new WebDriverWait(driver,Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOf(element));
            System.out.println("Found element using locator: " + locator.toString());
            return element;
        } catch (NoSuchElementException e) {
            Assert.fail("Element not found: " + locator.toString());
            return null;
        }
    }

    // Helper method for point (used in swipe)
    private io.appium.java_client.touch.offset.PointOption<?> point(int x, int y) {
        return io.appium.java_client.touch.offset.PointOption.point(x, y);
    }
}