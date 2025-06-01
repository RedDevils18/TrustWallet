package Locators;

public enum WelcomeScreenLocators {
    CREATE_NEW_WALLET_BUTTON_XPATH("//android.view.View[@resource-id='CreateNewWalletButton']/android.widget.Button"),
    I_ALREADY_HAVE_A_WALLET_XPATH("//android.view.View[@resource-id='ImportWalletButton']/android.widget.Button");

    @Override
    public String toString() {
        return this.label;
    }

    public final String label;

    WelcomeScreenLocators(String label) {
        this.label = label;
    }
}