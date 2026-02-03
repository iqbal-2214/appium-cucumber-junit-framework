package stepdefs;

import pages.HomePage;
import pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.java.en.And;
import org.junit.jupiter.api.Assertions;

public class LoginSteps {

    private final LoginPage loginPage = new LoginPage();
    private final HomePage homePage = new HomePage();

    @Given("I launch the application")
    public void i_launch_the_application() {
        // Driver is initialized in Hooks
    }

    @When("I enter username {string} and password {string}")
    public void i_enter_username_and_password(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
    }

    @And("I click the login button")
    public void i_click_the_login_button() {
        loginPage.clickLogin();
    }

    @Then("I should be on the home screen")
    public void i_should_be_on_the_home_screen() {
        Assertions.assertTrue(homePage.isProductTitleDisplayed(), "Product title is not displayed!");
    }
}
