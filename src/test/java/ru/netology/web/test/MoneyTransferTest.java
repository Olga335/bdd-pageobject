package ru.netology.web.test;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.chrome.ChromeOptions;
import ru.netology.web.data.DataHelper;
import ru.netology.web.page.DashboardPage;
import ru.netology.web.page.LoginPage;
import ru.netology.web.page.TransferPage;

import java.util.HashMap;
import java.util.Map;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoneyTransferTest {

    DashboardPage dashboardPage;
    DataHelper.AuthInfo authInfo = DataHelper.getAuthInfo();
    DataHelper.VerificationCode code = DataHelper.getVerificationCodeFor(authInfo);

    @BeforeEach
    void setUp() {
        Configuration.timeout = 15000;

        // Отключаем всплывающие окна Chrome (сохранение паролей, уведомления и т.д.)
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false); // Отключает окно "Смените пароль"
        prefs.put("profile.default_content_setting_values.notifications", 2); // Блокирует уведомления
        options.setExperimentalOption("prefs", prefs);
        Configuration.browserCapabilities = options;

        open("http://localhost:9999");
        LoginPage loginPage = new LoginPage();
        dashboardPage = loginPage.validLogin(authInfo).validVerify(code);
    }

    @Test
    void shouldTransferMoneyFromSecondToFirstCard() {
        int beforeFirst = dashboardPage.getCardBalance(0);
        int beforeSecond = dashboardPage.getCardBalance(1);

        int amount = 1000;

        TransferPage transferPage = dashboardPage.clickTopUpButton(0);
        dashboardPage = transferPage.makeTransfer(String.valueOf(amount), "5559 0000 0000 0002");

        int afterFirst = dashboardPage.getCardBalance(0);
        int afterSecond = dashboardPage.getCardBalance(1);

        assertEquals(beforeFirst + amount, afterFirst, "Баланс первой карты должен увеличиться");
        assertEquals(beforeSecond - amount, afterSecond, "Баланс второй карты должен уменьшиться");
    }

    @Test
    void shouldTransferMoneyFromFirstToSecondCard() {
        int beforeFirst = dashboardPage.getCardBalance(0);
        int beforeSecond = dashboardPage.getCardBalance(1);

        int amount = 500;

        TransferPage transferPage = dashboardPage.clickTopUpButton(1);
        dashboardPage = transferPage.makeTransfer(String.valueOf(amount), "5559 0000 0000 0001");

        int afterFirst = dashboardPage.getCardBalance(0);
        int afterSecond = dashboardPage.getCardBalance(1);

        assertEquals(beforeFirst - amount, afterFirst);
        assertEquals(beforeSecond + amount, afterSecond);
    }
}