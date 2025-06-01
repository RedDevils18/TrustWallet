package Locators;

public enum WalletReadyLocators {
    SKIP_XPATH("//android.widget.TextView[@text=\"Skip, I'll do it later\"]");

    @Override
    public String toString() {
        return this.label;
    }

    public final String label;

    WalletReadyLocators(String label) {
        this.label = label;
    }
}
