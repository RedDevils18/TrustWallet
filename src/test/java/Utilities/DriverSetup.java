package Utilities;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;
public class DriverSetup {
    public static AndroidDriver driver = null;
    AllureLogger logger = new AllureLogger();

    public void initDriver() {
        try {
            String platform = System.getProperty("platform");
            String url;
            if (platform == null) {
                platform = System.getenv("platform"); // fallback to env variable
            }

            String appPath;
            if ("docker".equalsIgnoreCase(platform)) {
                url = "http://host.docker.internal:4723/";
                logger.logStep("Running on Docker. URL = " + url);
                appPath = "/app/latest.apk"; // inside Docker container
            } else {
                url = "http://127.0.0.1:4723/";
                logger.logStep("Running on Local machine. URL = " + url);
                appPath = Paths.get("app", "latest.apk").toAbsolutePath().toString();
            }
            // Set the Appium server URL
            URL serverURL = new URL(url);
            // Set options instead of DesiredCapabilities
            UiAutomator2Options options = new UiAutomator2Options()
                    .setPlatformName("Android")
                    .setDeviceName("emulator-5554") // use "adb devices" to confirm
                    .setAutomationName("UiAutomator2")
                    .setApp(appPath);
            // Start driver session
            driver = new AndroidDriver(serverURL, options);
            // Optional: Implicit wait
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            // Example action or validation
            System.out.println("Session started successfully!");
            // Always quit driver

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}