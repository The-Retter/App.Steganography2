package com.steganography;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;

/**
 * Основной двигатель стеганографии
 * Реализует алгоритм НЗБ (Наименее Значимый Бит)
 */
public class SteganographyEngine {
    private static final Logger logger = LogManager.getLogger(SteganographyEngine.class);

    /**
     * Кодирует текстовое сообщение в изображение методом НЗБ
     */
    public BufferedImage encodeMessage(BufferedImage image, String message) {
        logger.info("Начало кодирования сообщения. Размер: {} символов", message.length());

        byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);

        int maxSize = (image.getWidth() * image.getHeight()) / 8;
        if (messageBytes.length > maxSize) {
            logger.error("Сообщение слишком большое");
            throw new IllegalArgumentException(
                    "Сообщение слишком большое для этого изображения. " +
                            "Максимум: " + maxSize + " байт, ваше: " + messageBytes.length + " байт"
            );
        }

        BufferedImage encodedImage = copyImage(image);

        int messageLength = messageBytes.length;
        byte[] lengthBytes = {
                (byte) (messageLength >> 24),
                (byte) (messageLength >> 16),
                (byte) (messageLength >> 8),
                (byte) messageLength
        };

        logger.info("Кодирование длины сообщения: {}", messageLength);

        int bitIndex = 0;

        for (byte lengthByte : lengthBytes) {
            bitIndex = encodeByte(encodedImage, lengthByte, bitIndex);
        }

        for (byte messageByte : messageBytes) {
            bitIndex = encodeByte(encodedImage, messageByte, bitIndex);
        }

        logger.info("Кодирование завершено. Всего закодировано битов: {}", bitIndex);
        return encodedImage;
    }

    /**
     * Декодирует сообщение из изображения
     */
    public String decodeMessage(BufferedImage image) {
        logger.info("Начало декодирования сообщения");

        int bitIndex = 0;

        byte[] lengthBytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            lengthBytes[i] = decodeByte(image, bitIndex);
            bitIndex += 8;
        }

        int messageLength = ((lengthBytes[0] & 0xFF) << 24) |
                ((lengthBytes[1] & 0xFF) << 16) |
                ((lengthBytes[2] & 0xFF) << 8) |
                (lengthBytes[3] & 0xFF);

        logger.info("Декодирована длина сообщения: {}", messageLength);

        if (messageLength <= 0 || messageLength > (image.getWidth() * image.getHeight()) / 8) {
            logger.error("Некорректная длина сообщения: {}", messageLength);
            throw new IllegalArgumentException("Некорректные данные в изображении");
        }

        byte[] messageBytes = new byte[messageLength];
        for (int i = 0; i < messageLength; i++) {
            messageBytes[i] = decodeByte(image, bitIndex);
            bitIndex += 8;
        }

        String message = new String(messageBytes, StandardCharsets.UTF_8);
        logger.info("Декодирование завершено. Размер: {} символов", message.length());

        return message;
    }

    /**
     * Кодирует один байт в изображение
     */
    private int encodeByte(BufferedImage image, byte data, int startBitIndex) {
        int bitIndex = startBitIndex;

        for (int i = 7; i >= 0; i--) {
            int bit = (data >> i) & 1;

            int pixelIndex = bitIndex;
            int y = pixelIndex / image.getWidth();
            int x = pixelIndex % image.getWidth();

            if (y >= image.getHeight()) {
                throw new IllegalArgumentException("Недостаточно пикселей для кодирования");
            }

            int rgb = image.getRGB(x, y);
            int newRGB = (rgb & 0xFFFFFFFE) | bit;
            image.setRGB(x, y, newRGB);

            bitIndex++;
        }

        return bitIndex;
    }

    /**
     * Декодирует один байт из изображения
     */
    private byte decodeByte(BufferedImage image, int startBitIndex) {
        byte result = 0;

        for (int i = 7; i >= 0; i--) {
            int pixelIndex = startBitIndex + (7 - i);
            int y = pixelIndex / image.getWidth();
            int x = pixelIndex % image.getWidth();

            if (y >= image.getHeight()) {
                throw new IllegalArgumentException("Поврежденные данные в изображении");
            }

            int rgb = image.getRGB(x, y);
            int bit = rgb & 1;

            result = (byte) (result | (bit << i));
        }

        return result;
    }

    /**
     * Создает копию изображения
     */
    private BufferedImage copyImage(BufferedImage image) {
        BufferedImage copy = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                copy.setRGB(x, y, image.getRGB(x, y));
            }
        }

        return copy;
    }
}

