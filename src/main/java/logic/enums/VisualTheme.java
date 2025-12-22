package logic.enums;

public enum VisualTheme {

	DARK(false),

	LIGHT(false),

	SYSTEM(false),

    DRACULA(true);

    private final boolean isPremium;

    private VisualTheme(boolean isPremium) {
        this.isPremium = isPremium;
    }

    public boolean isPremium() {
        return isPremium;
    }
}
