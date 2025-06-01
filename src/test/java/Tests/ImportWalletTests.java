package Tests;

import Features.ImportWalletActions;
import io.qameta.allure.Description;
import org.testng.annotations.Test;

public class ImportWalletTests {
    ImportWalletActions importWalletActions = new ImportWalletActions();

    @Test(testName = "Import Account", groups = {"Regression"})
    @Description("This test will Import an existing account using secret phrase.")
    void importWallet() throws InterruptedException {
        importWalletActions.importWallet();
    }
}