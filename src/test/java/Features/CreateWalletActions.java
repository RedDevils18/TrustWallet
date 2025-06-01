package Features;

import Locators.*;
import Utilities.AllureLogger;
import Utilities.CommonUtilities;

public class CreateWalletActions {
    static CommonUtilities utility = new CommonUtilities();
    AllureLogger logger = new AllureLogger();
    public void createWallet() throws InterruptedException {
        logger.logStep("Creating a new wallet");
        utility.clickElement(WelcomeScreenLocators.CREATE_NEW_WALLET_BUTTON_XPATH);
        logger.logStep("Entering Passcode");
        utility.clickElement(PasscodeLocators.KEYBOARD_1_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_2_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_3_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_4_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_5_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_6_XPATH);
        logger.logStep("Entering Confirm Passcode");
        utility.clickElement(PasscodeLocators.KEYBOARD_1_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_2_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_3_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_4_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_5_XPATH);
        utility.clickElement(PasscodeLocators.KEYBOARD_6_XPATH);
        logger.logStep("Skipping Notifications");
        utility.customWait(NotificationsLocators.SKIP_NOTIFICATION_XPATH,30);
        utility.clickElement(NotificationsLocators.SKIP_NOTIFICATION_XPATH);
        logger.logStep("Skipping Wallet Ready screen");
        utility.customWait(WalletReadyLocators.SKIP_XPATH,30);
        utility.clickElement(WalletReadyLocators.SKIP_XPATH);
        utility.verifyElementIsVisible(MainScreenLocators.TOP_BAR_WALLET_NAME_TEXT_XPATH);
        utility.verifyText(MainScreenLocators.TOP_BAR_WALLET_NAME_TEXT_XPATH, "Main Wallet 1");
        logger.logStep("Wallet created successfully");
    }
}