package configuration;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.safari.SafariDriver;
import io.appium.java_client.safari.options.SafariOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import utilities.AllureListener;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Collections;
import java.util.Map;

import org.testng.TestNG;


public class DriverFactory {
    protected static RemoteWebDriver driver;

    public static RemoteWebDriver getDriver() throws MalformedURLException {
        if (driver == null) {
            initializeDriver();
        }
        return driver;
    }

    private static void initializeDriver() throws MalformedURLException {
        ConfigReader.loadConfig();
        String userPlatform = ConfigReader.get("userPlatform");
        String phoneOS = ConfigReader.get("phoneOS");
        String cloudApp = ConfigReader.get("cloudApp");
        String appType = ConfigReader.get("appType");
        String browser = ConfigReader.get("browser");
        

        String deviceName = ConfigReader.get("deviceName");
        String platformVersion = ConfigReader.get("platformVersion");
        String appPath = ConfigReader.get("appPath");
        String appPackageOrBundleId = ConfigReader.get("appPackageOrBundleId"); // Add this in your config

       
        if("Web".equalsIgnoreCase(userPlatform)) {
        	switch (browser.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--start-maximized"); // Start maximized
                chromeOptions.addArguments("--incognito"); // Open in Incognito mode
                chromeOptions.addArguments("--disable-notifications"); // Block notifications
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--private"); // Open in Private mode
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized");
                edgeOptions.addArguments("--inprivate"); // Open in InPrivate mode
                driver = new EdgeDriver(edgeOptions);
                break;

            case "safari":
                if (System.getProperty("os.name").toLowerCase().contains("mac")) {
                    SafariOptions safariOptions = new SafariOptions();
                  
                    driver = new SafariDriver(safariOptions);
                } else {
                    throw new RuntimeException("Safari is only supported on macOS.");
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid browser name: " + browser);
        }

        }
        else if("Mobile".equalsIgnoreCase(userPlatform)) {
        	 DesiredCapabilities capabilities = new DesiredCapabilities();
        if ("Android".equalsIgnoreCase(phoneOS)) {
            capabilities.setCapability("platformName", "Android");
            capabilities.setCapability("deviceName", deviceName);
            capabilities.setCapability("platformVersion", platformVersion);
            capabilities.setCapability("automationName", "UiAutomator2");

            if ("hybrid".equalsIgnoreCase(appType) || "native".equalsIgnoreCase(appType)) {
                capabilities.setCapability("app", appPath);
            }

            if ("BrowserStack".equalsIgnoreCase(cloudApp)) {
                Map<String, String> bsCredentials = ConfigReader.getMap("browserStack");
                capabilities.setCapability("browserstack.user", bsCredentials.get("user"));
                capabilities.setCapability("browserstack.key", bsCredentials.get("key"));
                driver = new AndroidDriver(URI.create("https://hub.browserstack.com/wd/hub").toURL(), capabilities);
            } else if ("SauceLabs".equalsIgnoreCase(cloudApp)) {
                Map<String, String> slCredentials = ConfigReader.getMap("sauceLabs");
                capabilities.setCapability("username", slCredentials.get("user"));
                capabilities.setCapability("accessKey", slCredentials.get("key"));
                driver = new AndroidDriver(URI.create("https://ondemand.saucelabs.com/wd/hub").toURL(), capabilities);
            } else {
                driver = new AndroidDriver(URI.create("http://localhost:4723/wd/hub").toURL(), capabilities);
            }

            // **Check if the app is installed, install if not, and then launch it**
            AndroidDriver androidDriver = (AndroidDriver) driver;
            if (!androidDriver.isAppInstalled(appPackageOrBundleId)) {
                androidDriver.installApp(appPath);
            }
            androidDriver.activateApp(appPackageOrBundleId); // **Launch the app**

        } else if ("iOS".equalsIgnoreCase(phoneOS)) {
            capabilities.setCapability("platformName", "iOS");
            capabilities.setCapability("deviceName", deviceName);
            capabilities.setCapability("platformVersion", platformVersion);
            capabilities.setCapability("automationName", "XCUITest");

            if ("hybrid".equalsIgnoreCase(appType) || "native".equalsIgnoreCase(appType)) {
                capabilities.setCapability("app", appPath);
            }

            if ("BrowserStack".equalsIgnoreCase(cloudApp)) {
                Map<String, String> bsCredentials = ConfigReader.getMap("browserStack");
                capabilities.setCapability("browserstack.user", bsCredentials.get("user"));
                capabilities.setCapability("browserstack.key", bsCredentials.get("key"));
                driver = new IOSDriver(URI.create("https://hub.browserstack.com/wd/hub").toURL(), capabilities);
            } else if ("SauceLabs".equalsIgnoreCase(cloudApp)) {
                Map<String, String> slCredentials = ConfigReader.getMap("sauceLabs");
                capabilities.setCapability("username", slCredentials.get("user"));
                capabilities.setCapability("accessKey", slCredentials.get("key"));
                driver = new IOSDriver(URI.create("https://ondemand.saucelabs.com/wd/hub").toURL(), capabilities);
            } else {
                driver = new IOSDriver(URI.create("http://localhost:4723/wd/hub").toURL(), capabilities);
            }

            // **Check if the app is installed, install if not, and then launch it**
            IOSDriver iosDriver = (IOSDriver) driver;
            if (!iosDriver.isAppInstalled(appPackageOrBundleId)) {
                iosDriver.installApp(appPath);
            }
            iosDriver.activateApp(appPackageOrBundleId); // **Launch the app**
        }
        }
        registerAllureListener();
    }

    private static void registerAllureListener() {
        TestNG testng = new TestNG();
        testng.setListenerClasses(Collections.singletonList(AllureListener.class));
        testng.run();
    }

    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
