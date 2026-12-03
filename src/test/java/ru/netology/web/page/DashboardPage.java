package ru.netology.web.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.$;

public class DashboardPage {
    private final ElementsCollection cards = $$(".list__item");
    private final SelenideElement heading = $("[data-test-id='dashboard']");

    public DashboardPage() {
        heading.shouldBe(Condition.visible, Duration.ofSeconds(10));
    }

    public int getCardBalance(int index) {
        // Извлекаем текст карточки
        String text = cards.get(index).shouldBe(Condition.visible).getText();
        return extractBalance(text);
    }

    // Простая и надежная реализация из инструкции
    private int extractBalance(String text) {
        String balanceStart = "баланс: ";
        String balanceFinish = " р.";
        int start = text.indexOf(balanceStart);
        int finish = text.indexOf(balanceFinish);
        String value = text.substring(start + balanceStart.length(), finish);
        // Убираем пробелы, которые могут быть в сумме (например, "10 000" -> "10000")
        return Integer.parseInt(value.replaceAll("\\s", ""));
    }

    public TransferPage clickTopUpButton(int index) {
        cards.get(index).$("[data-test-id='action-deposit']").click();
        return new TransferPage();
    }
}