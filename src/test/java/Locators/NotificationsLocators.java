package Locators;

public enum NotificationsLocators {
    SKIP_NOTIFICATION_XPATH("//android.widget.TextView[@resource-id='secondaryAction']");

    @Override
    public String toString() {
        return this.label;
    }

    public final String label;

    NotificationsLocators(String label) {
        this.label = label;
    }
}
