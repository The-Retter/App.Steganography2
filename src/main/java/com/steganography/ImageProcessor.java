package com.steganography;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Класс для работы с BMP изображениями
 * Загрузка, сохранение и изменение изображений
 */
public class ImageProcessor {
    private static final Logger logger = LogManager.getLogger(ImageProcessor.class);

    /**
     * Загружает изображение из файла
     */
    public BufferedImage loadImage(String filepath) throws IOException {
        logger.info("Загрузка изображения: {}", filepath);
        File file = new File(filepath);

        if (!file.exists()) {
            logger.error("Файл не найден: {}", filepath);
            throw new IOException("Файл не найден: " + filepath);
        }

        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            logger.error("Не удалось прочитать изображение: {}", filepath);
            throw new IOException("Не удалось прочитать изображение");
        }

        logger.info("Изображение загружено. Размер: {}x{}", image.getWidth(), image.getHeight());
        return image;
    }

    /**
     * Сохраняет изображение в файл BMP
     */
    public void saveImage(BufferedImage image, String filepath) throws IOException {
        logger.info("Сохранение изображения: {}", filepath);
        File file = new File(filepath);

        file.getParentFile().mkdirs();

        boolean success = ImageIO.write(image, "bmp", file);
        if (!success) {
            logger.error("Не удалось сохранить изображение: {}", filepath);
            throw new IOException("Не удалось сохранить изображение");
        }

        logger.info("Изображение успешно сохранено");
    }

    /**
     * Получает максимальный размер текста в байтах
     */
    public int getMaxMessageSize(BufferedImage image) {
        int pixels = image.getWidth() * image.getHeight();
        int maxSize = pixels / 8;
        logger.info("Максимальный размер сообщения: {} байт", maxSize);
        return maxSize;
    }

    /**
     * Извлекает только младшие биты из изображения для визуализации
     */
    public BufferedImage extractLSBImage(BufferedImage image) {
        logger.info("Извлечение младших битов");
        BufferedImage lsbImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);

                int r = ((rgb >> 16) & 0xFF) & 1;
                int g = ((rgb >> 8) & 0xFF) & 1;
                int b = (rgb & 0xFF) & 1;

                r = r * 255;
                g = g * 255;
                b = b * 255;

                int newRGB = (r << 16) | (g << 8) | b;
                lsbImage.setRGB(x, y, newRGB);
            }
        }

        logger.info("Младшие биты успешно извлечены");
        return lsbImage;
    }
}
