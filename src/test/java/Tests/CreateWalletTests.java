package Tests;

import Features.CreateWalletActions;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

public class CreateWalletTests {
    CreateWalletActions createWalletActions = new CreateWalletActions();

    @Test(testName = "Create Wallet", groups = {"Regression"})
    @Description("This test will create a new wallet.")
    void createWallet() throws InterruptedException {
        createWalletActions.createWallet();
    }
}