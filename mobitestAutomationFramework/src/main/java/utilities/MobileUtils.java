package utilities;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;

import configuration.DriverFactory;

import java.net.MalformedURLException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MobileUtils {
	private RemoteWebDriver driver;

	public MobileUtils() throws MalformedURLException {
		this.driver = DriverFactory.getDriver();
	}

	/**
	 * Installs the application on the device.
	 * 
	 * @param appPath Path of the application file (.apk or .ipa).
	 */
	public void installApp(String appPath) {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).installApp(appPath);
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).installApp(appPath);
		} else {
			throw new UnsupportedOperationException("installApp is not supported for this driver");
		}
	}

	/**
	 * Launches the specified app.
	 * 
	 * @param appPackageOrBundleId Package name (Android) or Bundle ID (iOS) of the
	 *                             app.
	 */
	public void launchApp(String appPackageOrBundleId) {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).activateApp(appPackageOrBundleId);
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).activateApp(appPackageOrBundleId);
		} else {
			throw new UnsupportedOperationException("activateApp is not supported for this driver");
		}
	}

	/**
	 * Closes the application.
	 */
	public void closeApp() {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).terminateApp(driver.getCapabilities().getCapability("appPackage").toString());
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).terminateApp(driver.getCapabilities().getCapability("bundleId").toString());
		} else {
			throw new UnsupportedOperationException("closeApp is not supported for this driver");
		}
	}

	/**
	 * Relaunches the application.
	 */
	public void relaunchApp(String appPackageOrBundleId) {
		closeApp();
		launchApp(appPackageOrBundleId);
	}

	/**
	 * Reset the application.
	 */
	public void resetApp() {
		String appPackageOrBundleId = driver.getCapabilities().getCapability("appPackage") != null
				? driver.getCapabilities().getCapability("appPackage").toString()
				: driver.getCapabilities().getCapability("bundleId").toString();
		relaunchApp(appPackageOrBundleId);
	}

	/**
	 * Sends the app to the background for a specified duration.
	 * 
	 * @param seconds Time in seconds to keep the app in the background.
	 */
	public void backgroundApp(int seconds) {
		Map<String, Object> params = new HashMap<>();
		params.put("seconds", seconds);
		driver.executeScript("mobile: backgroundApp", params);
	}

	/**
	 * Terminates the specified app.
	 * 
	 * @param bundleIdOrPackage Package name (Android) or Bundle ID (iOS) of the
	 *                          app.
	 */
	public void terminateApp(String bundleIdOrPackage) {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).terminateApp(bundleIdOrPackage);
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).terminateApp(bundleIdOrPackage);
		} else {
			throw new UnsupportedOperationException("terminateApp is not supported for this driver");
		}
	}

	/**
	 * Activates the specified app.
	 * 
	 * @param bundleIdOrPackage Package name (Android) or Bundle ID (iOS) of the
	 *                          app.
	 */
	public void activateApp(String bundleIdOrPackage) {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).activateApp(bundleIdOrPackage);
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).activateApp(bundleIdOrPackage);
		} else {
			throw new UnsupportedOperationException("activateApp is not supported for this driver");
		}
	}

	/**
	 * Locks the device for a specified duration.
	 * 
	 * @param seconds Duration in seconds.
	 */
	public void lockDevice(int seconds) {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).lockDevice(Duration.ofSeconds(seconds));
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).lockDevice(Duration.ofSeconds(seconds));
		} else {
			throw new UnsupportedOperationException("lockDevice is not supported for this driver");
		}
	}

	/**
	 * Unlocks the device.
	 */
	public void unlockDevice() {
		if (driver instanceof AndroidDriver) {
			((AndroidDriver) driver).unlockDevice();
		} else if (driver instanceof IOSDriver) {
			((IOSDriver) driver).unlockDevice();
		} else {
			throw new UnsupportedOperationException("unlockDevice is not supported for this driver");
		}
	}

	/**
	 * Checks if the device is locked.
	 * 
	 * @return true if the device is locked, false otherwise.
	 */
	public boolean isDeviceLocked() {
		if (driver instanceof AndroidDriver) {
			return ((AndroidDriver) driver).isDeviceLocked();
		} else if (driver instanceof IOSDriver) {
			return ((IOSDriver) driver).isDeviceLocked();
		} else {
			throw new UnsupportedOperationException("isDeviceLocked is not supported for this driver");
		}
	}

	/**
	 * Shakes the device (only applicable for iOS devices).
	 */
	public void shakeDevice() {
		if (driver instanceof IOSDriver) {
			((IOSDriver) driver).shake();
		}
	}

	/**
	 * Performs a double tap on an element.
	 * 
	 * @param locator Locator of the element to be double-tapped.
	 */
	public void doubleTap(By locator) {
		WebElement element = driver.findElement(locator);
		Map<String, Object> params = new HashMap<>();
		params.put("element", element);
		driver.executeScript("mobile: doubleTap", params);
	}

	/**
	 * Swipes on the screen by percentage coordinates.
	 * 
	 * @param startX Starting X position as a percentage of screen width.
	 * @param startY Starting Y position as a percentage of screen height.
	 * @param endX   Ending X position as a percentage of screen width.
	 * @param endY   Ending Y position as a percentage of screen height.
	 */
	public void swipeByPercentage(double startX, double startY, double endX, double endY) {
		Dimension size = driver.manage().window().getSize();
		int start_x = (int) (size.width * startX);
		int start_y = (int) (size.height * startY);
		int end_x = (int) (size.width * endX);
		int end_y = (int) (size.height * endY);

		Map<String, Object> params = new HashMap<>();
		params.put("duration", 500);
		params.put("fromX", start_x);
		params.put("fromY", start_y);
		params.put("toX", end_x);
		params.put("toY", end_y);

		driver.executeScript("mobile: swipe", params);
	}

	/**
	 * Checks if an app is installed on the device.
	 * 
	 * @param bundleIdOrPackage Package name (Android) or Bundle ID (iOS) of the
	 *                          app.
	 * @return true if the app is installed, false otherwise.
	 */
	public boolean isAppInstalled(String bundleIdOrPackage) {
		if (driver instanceof AndroidDriver) {
			return ((AndroidDriver) driver).isAppInstalled(bundleIdOrPackage);
		} else if (driver instanceof IOSDriver) {
			return ((IOSDriver) driver).isAppInstalled(bundleIdOrPackage);
		} else {
			throw new UnsupportedOperationException("isAppInstalled is not supported for this driver");
		}
	}

	/**
	 * Gets the current device time.
	 * 
	 * @return Device time as a String.
	 */
	public String getDeviceTime() {
		if (driver instanceof AndroidDriver) {
			return ((AndroidDriver) driver).getDeviceTime();
		} else if (driver instanceof IOSDriver) {
			return ((IOSDriver) driver).getDeviceTime();
		} else {
			throw new UnsupportedOperationException("getDeviceTime is not supported for this driver");
		}
	}
}
