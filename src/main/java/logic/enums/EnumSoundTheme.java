package logic.enums;

public enum EnumSoundTheme {

	FOREST(false),

	RAIN(false),

	LOFI(true);

    private final boolean isPremium;

    private EnumSoundTheme(boolean isPremium) {
        this.isPremium = isPremium;
    }

    public boolean isPremium() {
        return isPremium;
    }
}
