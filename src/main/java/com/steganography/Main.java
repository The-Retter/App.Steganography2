package com.steganography;

import com.steganography.ui.SteganographyUI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;

/**
 * Главный класс приложения
 * Запускает графический интерфейс
 */
public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("=== Запуск приложения Стеганографии ===");

        // Запуск в потоке GUI
        SwingUtilities.invokeLater(() -> {
            try {
                SteganographyUI frame = new SteganographyUI();
                frame.setVisible(true);
                logger.info("GUI окно открыто");
            } catch (Exception e) {
                logger.error("Ошибка при запуске GUI", e);
                JOptionPane.showMessageDialog(null,
                        "Ошибка при запуске приложения: " + e.getMessage(),
                        "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
