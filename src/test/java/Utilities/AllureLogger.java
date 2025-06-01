package Utilities;


import io.qameta.allure.Step;

public class AllureLogger {
    @Step("LOG: {message}")
    public void logStep(String message) {
        System.out.println(message);
    }
}