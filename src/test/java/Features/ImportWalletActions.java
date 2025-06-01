package Features;

import Locators.*;
import Utilities.AllureLogger;
import Utilities.CommonUtilities;

public class ImportWalletActions {
    static CommonUtilities utility = new CommonUtilities();
    AllureLogger logger = new AllureLogger();
    public void importWallet() throws InterruptedException {
        logger.logStep("Importing an existing wallet");
        utility.clickElement(MainScreenLocators.ACCOUNT_ICON_XPATH);
        utility.clickElement(MainScreenLocators.ADD_WALLET_BUTTON_XPATH);
        utility.clickElement(MainScreenLocators.ADD_EXISTING_WALLET_BUTTON_XPATH);
        utility.customWait(MainScreenLocators.SECRET_PHRASE_BUTTON_XPATH,10);
        utility.clickElement(MainScreenLocators.SECRET_PHRASE_BUTTON_XPATH);
        utility.customWait(MainScreenLocators.SAFETY_QUESTION_1_XPATH,10);
        utility.clickElement(MainScreenLocators.SAFETY_QUESTION_1_XPATH);
        utility.clickElement(MainScreenLocators.SAFETY_QUESTION_2_XPATH);
        utility.clickElement(MainScreenLocators.SAFETY_QUESTION_3_XPATH);
        utility.clickElement(MainScreenLocators.CONTINUE_BUTTON_XPATH);
        logger.logStep("Selecting Multi Coin Wallet");
        utility.clickElement(MainScreenLocators.MULTI_COIN_WALLET_XPATH);
        utility.enterText(MainScreenLocators.SECRET_PHRASE_INPUT_XPATH,utility.getTestData("secretPhrase"));
        utility.clickElement(MainScreenLocators.RESTORE_WALLET_BUTTON_XPATH);
        utility.customWait(WalletReadyLocators.SKIP_XPATH,10);
        logger.logStep("Skipping Wallet Ready screen");
        utility.clickElement(WalletReadyLocators.SKIP_XPATH);
        utility.verifyElementIsVisible(MainScreenLocators.TOP_BAR_WALLET_NAME_TEXT_XPATH);
        utility.verifyText(MainScreenLocators.TOP_BAR_WALLET_NAME_TEXT_XPATH, "Main Wallet 2");
        logger.logStep("Wallet restored successfully");
    }
}