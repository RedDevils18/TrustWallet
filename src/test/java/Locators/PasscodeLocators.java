package Locators;

public enum PasscodeLocators {
    KEYBOARD_1_XPATH("//android.widget.TextView[@text='1']"),
    KEYBOARD_2_XPATH("//android.widget.TextView[@text='2']"),
    KEYBOARD_3_XPATH("//android.widget.TextView[@text='3']"),
    KEYBOARD_4_XPATH("//android.widget.TextView[@text='4']"),
    KEYBOARD_5_XPATH("//android.widget.TextView[@text='5']"),
    KEYBOARD_6_XPATH("//android.widget.TextView[@text='6']");

    @Override
    public String toString() {
        return this.label;
    }

    public final String label;

    PasscodeLocators(String label) {
        this.label = label;
    }
}


