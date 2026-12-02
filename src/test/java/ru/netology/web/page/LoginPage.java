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
        // Ждем, пока поле логина точно появится и станет доступным для ввода
        loginField.shouldBe(Condition.visible, Duration.ofSeconds(10));

        // Вводим логин
        loginField.setValue(info.getLogin());

        // Ждем, пока поле пароля появится и станет доступным
        passwordField.shouldBe(Condition.visible, Duration.ofSeconds(10));

        // Вводим пароль
        passwordField.setValue(info.getPassword());

        // Ждем, пока кнопка станет видимой (на всякий случай) и кликаем
        loginButton.shouldBe(Condition.visible, Duration.ofSeconds(10)).click();

        return new VerificationPage();
    }
}