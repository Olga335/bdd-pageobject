package ru.netology.web.test;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.web.data.DataHelper;
import ru.netology.web.page.DashboardPage;
import ru.netology.web.page.LoginPage;
import ru.netology.web.page.TransferPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MoneyTransferTest {

    DashboardPage dashboardPage;
    DataHelper.AuthInfo authInfo = DataHelper.getAuthInfo();
    DataHelper.VerificationCode code = DataHelper.getVerificationCodeFor(authInfo);

    @BeforeEach
    void setUp() {
        Configuration.timeout = 15000;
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
        // Используем DataHelper для получения номера карты
        dashboardPage = transferPage.makeTransfer(String.valueOf(amount), DataHelper.getSecondCardNumber());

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
        // Используем DataHelper для получения номера карты
        dashboardPage = transferPage.makeTransfer(String.valueOf(amount), DataHelper.getFirstCardNumber());

        int afterFirst = dashboardPage.getCardBalance(0);
        int afterSecond = dashboardPage.getCardBalance(1);

        assertEquals(beforeFirst - amount, afterFirst);
        assertEquals(beforeSecond + amount, afterSecond);
    }
}