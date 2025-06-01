package Locators;

public enum MainScreenLocators {
    ACCOUNT_ICON_XPATH("//android.view.View[@resource-id='itemIcon']"),
    ADD_WALLET_BUTTON_XPATH("//android.view.View[@resource-id='addWalletIconButton']/android.widget.Button"),
    ADD_EXISTING_WALLET_BUTTON_XPATH("//android.view.View[@resource-id='AddExistingWallet']"),
    SECRET_PHRASE_BUTTON_XPATH("//android.widget.TextView[@text='Secret phrase']"),
    SAFETY_QUESTION_1_XPATH("//android.widget.TextView[@text='Only you know this secret phrase.']"),
    SAFETY_QUESTION_2_XPATH("//android.widget.TextView[@text='This secret phrase was NOT given to you by anyone, e.g. a company representative.']"),
    SAFETY_QUESTION_3_XPATH("//android.widget.TextView[@text='If someone else has seen it, they can and will steal your funds.']"),
    CONTINUE_BUTTON_XPATH("//android.view.View[@resource-id='infoDialogContent']/android.view.View/android.widget.Button"),
    MULTI_COIN_WALLET_XPATH("//android.widget.TextView[@text='Multi-coin wallet']"),
    SECRET_PHRASE_INPUT_XPATH("//android.widget.EditText[@resource-id='secretPhraseField']"),
    RESTORE_WALLET_BUTTON_XPATH("//android.view.View[@resource-id='restoreWalletButton']/android.widget.Button"),
    TOP_BAR_WALLET_NAME_TEXT_XPATH("//android.widget.TextView[@resource-id='topBarWalletName']");

    @Override
    public String toString() {
        return this.label;
    }

    public final String label;

    MainScreenLocators(String label) {
        this.label = label;
    }
}