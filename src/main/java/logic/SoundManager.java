package logic;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import logic.enums.SoundTheme;
import java.net.URL;

public class SoundManager {
    private static SoundManager instance;
    private MediaPlayer mediaPlayer;
    private SoundTheme currentTheme; // Pamatujeme si, co právě hraje
    private double currentVolume = 0.5;
    private boolean isMuted = false;

    private SoundManager() {}

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public void playTheme(SoundTheme theme) {
        if (this.currentTheme == theme && mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        if (theme == null) {
            stop();
            return;
        }

        stop();

        try {
            String path = "/sounds/" + theme.name() + ".mp3";
            URL resource = getClass().getResource(path);

            if (resource != null) {
                Media media = new Media(resource.toString());
                mediaPlayer = new MediaPlayer(media);

                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                updatePlayerSettings();

                mediaPlayer.play();
                this.currentTheme = theme;
                System.out.println("Hraji: " + path);
            } else {
                System.err.println("Zvukový soubor nenalezen: " + path);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setVolume(double volume) {
        this.currentVolume = volume;
        updatePlayerSettings();
    }

    public void setMute(boolean muted) {
        this.isMuted = muted;
        updatePlayerSettings();
    }

    public double getVolume() {
        return currentVolume;
    }

    public boolean isMuted() {
        return isMuted;
    }

    private void updatePlayerSettings() {
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(currentVolume);
            mediaPlayer.setMute(isMuted);
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        this.currentTheme = null; // Resetujeme uložené téma
    }
}