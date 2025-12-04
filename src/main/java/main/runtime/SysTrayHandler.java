package main.runtime;

import javafx.application.Platform;
import javafx.stage.Stage;
import main.Start;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

import static main.Start.TRAY_ICON_PATH;

public class SysTrayHandler {

    private static TrayIcon trayIcon;

    /** Vytvoří ikonu a menu v systémové liště (System Tray). */
    public static void createTrayIcon(final Stage stage) {
        try {
            InputStream iconStream = Start.class.getResourceAsStream(TRAY_ICON_PATH);

            if (iconStream == null) {
                System.err.println("Chyba: Ikona pro System Tray nebyla nalezena na cestě: " + TRAY_ICON_PATH);
                return;
            }

            java.awt.Image image = ImageIO.read(iconStream);

            PopupMenu popup = new PopupMenu();

            MenuItem openItem = new MenuItem("Otevřít Focus App");
            openItem.addActionListener(e -> Platform.runLater(stage::show));
            popup.add(openItem);

            MenuItem exitItem = new MenuItem("Ukončit");
            exitItem.addActionListener(e -> {
                SystemTray.getSystemTray().remove(trayIcon);
                Platform.exit();
                System.exit(0);
            });
            popup.add(exitItem);

            trayIcon = new TrayIcon(image, "FocusApp Pomodoro (spuštěno)", popup);
            trayIcon.setImageAutoSize(true);
            trayIcon.addActionListener(e -> Platform.runLater(stage::show));

            SystemTray.getSystemTray().add(trayIcon);

        } catch (AWTException | IOException e) {
            System.err.println("Chyba při inicializaci System Tray: " + e.getMessage());
        }
    }

    /** Statická metoda pro bezpečnou aktualizaci popisku TrayIconu. */
    public static void updateTrayTooltip(String timeRemaining) {
        if (trayIcon != null) {
            // Aktualizace AWT komponent musí proběhnout v AWT vlákně
            java.awt.EventQueue.invokeLater(() -> {
                trayIcon.setToolTip("FocusApp – Zbývá: " + timeRemaining);
            });
        }
    }

    public static void minimiseToTray() {
        if (trayIcon != null) {
            trayIcon.displayMessage(
                    "Focus App běží na pozadí",
                    "Pro obnovení klikněte na ikonu v liště.",
                    TrayIcon.MessageType.INFO
            );
        }
    }

    public static TrayIcon getTrayIcon() {
        return trayIcon;
    }
}
