package logic;

import logic.enums.Language;
import logic.enums.SoundTheme;
import logic.enums.VisualTheme;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SettingsTest {

    @Test
    public void testDefaultSettings() {
        Settings settings = new Settings();
        assertEquals(VisualTheme.DARK, settings.getVisualTheme());
        assertEquals(SoundTheme.FOREST, settings.getSoundTheme());
        assertEquals(1.0, settings.getVolume());
        assertEquals(Language.SYSTEM, settings.getLanguage());
    }

    @Test
    public void testSettersAndGetters() {
        Settings settings = new Settings();
        settings.setUserId(1L);
        assertEquals(1L, settings.getUserId());

        
        settings.setVolume(0.5);
        assertEquals(0.5, settings.getVolume());
        
        settings.setLanguage(Language.EN);
        assertEquals(Language.EN, settings.getLanguage());
        
        settings.setVisualTheme(VisualTheme.LIGHT);
        assertEquals(VisualTheme.LIGHT, settings.getVisualTheme());
        
        settings.setSoundTheme(SoundTheme.RAIN);
        assertEquals(SoundTheme.RAIN, settings.getSoundTheme());
    }
}
