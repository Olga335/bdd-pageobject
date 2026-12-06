package ru.netology.web.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.netology.web.data.DataHelper;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;

public class LoginPage {
    private final SelenideElement loginField = $("[data-test-id='login'] input");
    private final SelenideElement passwordField = $("[data-test-id='password'] input");
    private final SelenideElement loginButton = $("[data-test-id='action-login']");

    public VerificationPage validLogin(DataHelper.AuthInfo info) {
        loginField.shouldBe(Condition.visible, Duration.ofSeconds(10));
        loginField.setValue(info.getLogin());
        passwordField.shouldBe(Condition.visible, Duration.ofSeconds(10));
        passwordField.setValue(info.getPassword());
        loginButton.shouldBe(Condition.visible, Duration.ofSeconds(10)).click();

        return new VerificationPage();
    }
}