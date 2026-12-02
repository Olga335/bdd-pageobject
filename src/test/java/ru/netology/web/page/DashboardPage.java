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
        SelenideElement card = cards.get(index).shouldBe(Condition.visible);

        String cardText = card.getText();
        String[] lines = cardText.split("\n");

        String balanceStr = "";
        // Ищем строку, где есть цифры и их меньше 16 (то есть это не номер карты, а баланс)
        for (String line : lines) {
            String digits = line.replaceAll("[^0-9]", "");
            if (!digits.isEmpty() && digits.length() < 16) {
                balanceStr = digits;
                break;
            }
        }

        // Если не нашли по строкам, берем все цифры и отрезаем 16 цифр номера карты
        if (balanceStr.isEmpty()) {
            String allDigits = cardText.replaceAll("[^0-9]", "");
            if (allDigits.length() >= 16) {
                balanceStr = allDigits.substring(16);
            }
        }

        // ВОТ ЭТОТ RETURN БЫЛ ПОТЕРЯН
        return Integer.parseInt(balanceStr);
    }

    public TransferPage clickTopUpButton(int index) {
        // Ждем, пока кнопка появится, и кликаем
        cards.get(index).$("[data-test-id='action-deposit']")
                .shouldBe(Condition.visible, Duration.ofSeconds(10))
                .click();
        return new TransferPage();
    }
}