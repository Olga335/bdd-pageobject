package ru.netology.web.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.netology.web.data.DataHelper;
import ru.netology.web.page.DashboardPage;
import ru.netology.web.page.LoginPage;
import ru.netology.web.page.TransferPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MoneyTransferTest {

    DashboardPage dashboardPage;
    DataHelper.AuthInfo authInfo = DataHelper.getAuthInfo();
    DataHelper.VerificationCode code = DataHelper.getVerificationCodeFor(authInfo);

    @BeforeEach
    void setUp() {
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
        dashboardPage = transferPage.makeTransfer(String.valueOf(amount), DataHelper.getFirstCardNumber());

        int afterFirst = dashboardPage.getCardBalance(0);
        int afterSecond = dashboardPage.getCardBalance(1);

        assertEquals(beforeFirst - amount, afterFirst, "Баланс первой карты должен уменьшиться");
        assertEquals(beforeSecond + amount, afterSecond, "Баланс второй карты должен увеличиться");
    }

    @Test
    void shouldNotAllowNegativeBalance() {
        int beforeFirst = dashboardPage.getCardBalance(0);
        int beforeSecond = dashboardPage.getCardBalance(1);

        int amount = 100_000;

        TransferPage transferPage = dashboardPage.clickTopUpButton(0);
        transferPage.makeTransfer(String.valueOf(amount), DataHelper.getSecondCardNumber());

        try {
            int afterFirst = dashboardPage.getCardBalance(0);
            int afterSecond = dashboardPage.getCardBalance(1);

            assertEquals(beforeFirst, afterFirst, "Баланс первой карты не должен меняться при ошибке");
            assertEquals(beforeSecond, afterSecond, "Баланс второй карты не должен меняться при ошибке");
            assertTrue(afterSecond >= 0, "Баланс не может быть отрицательным");
        } catch (Exception e) {

            throw new AssertionError("Операция с превышением баланса не была корректно обработана", e);
        }
    }
}