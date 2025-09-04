package utilities;


import io.qameta.allure.Attachment;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import configuration.DriverFactory;

import java.net.MalformedURLException;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;

public class AllureListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        try {
			saveScreenshot();
		} catch (MalformedURLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (WebDriverException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        saveTextLog(result.getThrowable().getMessage());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        saveTextLog(result.getName() + " passed successfully.");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        saveTextLog(result.getName() + " was skipped.");
    }

    @Attachment(value = "Screenshot", type = "image/png")
    public byte[] saveScreenshot() throws MalformedURLException, WebDriverException {
        if (DriverFactory.getDriver() != null) {
            return ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
        }
        return new byte[0];
    }

    @Attachment(value = "Log", type = "text/plain")
    public String saveTextLog(String message) {
        return message;
    }

    @Override
    public void onStart(ITestContext context) {}

    @Override
    public void onFinish(ITestContext context) {}
}
