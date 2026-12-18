package com.framework.pages;

import org.openqa.selenium.By;

/**
 * Page object for the login form at {@code /login} on the demo site
 * (the-internet.herokuapp.com).
 */
public class LoginPage extends BasePage {

    private static final By USERNAME_FIELD = By.id("username");
    private static final By PASSWORD_FIELD = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FLASH_MESSAGE = By.id("flash");

    /**
     * Navigates to the login page.
     *
     * @return this page object for chaining
     */
    public LoginPage open() {
        open("/login");
        return this;
    }

    /**
     * Fills in the credentials and submits the form.
     *
     * @param username the username to type
     * @param password the password to type
     * @return this page object (the app navigates to the secure area on success)
     */
    public LoginPage loginAs(String username, String password) {
        type(USERNAME_FIELD, username);
        type(PASSWORD_FIELD, password);
        click(LOGIN_BUTTON);
        return this;
    }

    /**
     * Returns the flash banner text shown after a login attempt.
     *
     * @return the flash message text
     */
    public String getFlashMessage() {
        return getText(FLASH_MESSAGE).trim();
    }

    /**
     * Reports whether the last login attempt succeeded.
     *
     * @return {@code true} when the browser is on the secure area
     */
    public boolean isLoggedIn() {
        return driver.getCurrentUrl().contains("/secure");
    }
}
