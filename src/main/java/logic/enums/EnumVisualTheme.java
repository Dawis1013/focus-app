package logic.enums;

public enum EnumVisualTheme {

	DARK(false),

	LIGHT(false),

	SYSTEM(false),

    DRACULA(true);

    private final boolean isPremium;

    private EnumVisualTheme(boolean isPremium) {
        this.isPremium = isPremium;
    }

    public boolean isPremium() {
        return isPremium;
    }
}
