package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import com.framework.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Sample tests exercising the login flow against the demo application.
 * Credentials come from the configuration, never from this file.
 */
public class LoginTest extends BaseTest {

    @Test(description = "Valid credentials land on the secure area")
    public void validLoginShowsSecureArea() {
        LoginPage loginPage = openLoginPage()
                .loginAs(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));

        Assert.assertTrue(loginPage.isLoggedIn(), "Expected to be on the secure area after a valid login");
        Assert.assertTrue(loginPage.getFlashMessage().contains("You logged into a secure area!"),
                "Expected a success flash message");
    }

    @Test(description = "Invalid credentials show an error flash and stay on the login page")
    public void invalidLoginShowsError() {
        LoginPage loginPage = openLoginPage()
                .loginAs("invalid-user", "invalid-pass");

        Assert.assertFalse(loginPage.isLoggedIn(), "Did not expect to reach the secure area");
        Assert.assertTrue(loginPage.getFlashMessage().contains("Your username is invalid!"),
                "Expected an invalid-credentials flash message");
    }
}
