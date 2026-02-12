package com.steganography.ui;

import com.steganography.ImageProcessor;
import com.steganography.SteganographyEngine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Графический интерфейс приложения стеганографии
 * Красивый интерфейс для сокрытия сообщений в изображениях
 */
public class SteganographyUI extends JFrame {
    private static final Logger log = LogManager.getLogger(SteganographyUI.class);

    private SteganographyEngine stegoEngine;
    private ImageProcessor imageHandler;

    private BufferedImage activeImage;
    private BufferedImage sourceImage;
    private BufferedImage bitplaneImage;

    private JLabel previewLabel;
    private JTextArea inputArea;
    private JLabel dimensionsLabel;
    private JLabel capacityLabel;
    private JLabel charsLabel;
    private JProgressBar usageBar;

    public SteganographyUI() {
        stegoEngine = new SteganographyEngine();
        imageHandler = new ImageProcessor();

        initWindow();
        setupComponents();

        log.info("Приложение стеганографии запущено");
    }

    private void initWindow() {
        setTitle("Шифрование и расшифрование сообщений");
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            log.warn("Не удалось применить системную тему");
        }
    }

    private void setupComponents() {
        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        root.setBackground(new Color(245, 248, 255)); // Светло-голубой фон

        // Верхняя панель с кнопками (теперь кнопки по центру)
        JPanel header = createHeader();
        root.add(header, BorderLayout.NORTH);

        // Основной контент
        JPanel workspace = createWorkspace();
        root.add(workspace, BorderLayout.CENTER);

        // Статус бар
        JPanel status = createStatusBar();
        root.add(status, BorderLayout.SOUTH);

        add(root);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 118, 210)); // Темно-синий градиентный
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("СТЕГАНОГРАФИЯ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(255, 255, 255));
        panel.add(title, BorderLayout.NORTH);

        // Кнопки теперь в центре снизу
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        controls.setOpaque(false);

        // НОВЫЕ названия кнопок на русском
        JButton sourceBtn = makeButton(" Загрузить исходник", new Color(39, 174, 96));  // Зеленый
        sourceBtn.addActionListener(e -> openSourceImage());

        JButton targetBtn = makeButton(" Загрузить закодированное", new Color(243, 156, 18));  // Оранжевый
        targetBtn.addActionListener(e -> openTargetImage());

        JButton vizBtn = makeButton(" Показать LSB", new Color(52, 152, 219));  // Голубой
        vizBtn.addActionListener(e -> visualizeBits());

        JButton hideBtn = makeButton(" ДОБАВИТЬ ТЕКСТ", new Color(155, 89, 182));  // Фиолетовый
        hideBtn.addActionListener(e -> hideMessage());

        JButton extractBtn = makeButton("ИЗВЛЕЧЬ ТЕКСТ", new Color(231, 76, 60));  // Красный
        extractBtn.addActionListener(e -> extractMessage());

        // Переставил порядок кнопок
        controls.add(sourceBtn);
        controls.add(targetBtn);
        controls.add(vizBtn);
        controls.add(hideBtn);
        controls.add(extractBtn);

        panel.add(controls, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createWorkspace() {
        JPanel split = new JPanel(new GridLayout(1, 2, 15, 0));
        split.setOpaque(false);

        JPanel imgPanel = createImagePanel();
        split.add(imgPanel);

        JPanel txtPanel = createTextPanel();
        split.add(txtPanel);

        return split;
    }

    private JPanel createImagePanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));

        TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113), 3),  // Зеленая рамка
                " ПРЕДВАРИТЕЛЬНЫЙ ПРОСМОТР",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                new Color(46, 204, 113)
        );
        container.setBorder(titleBorder);
        container.setBackground(new Color(255, 253, 250));  // Кремовый фон

        previewLabel = new JLabel("Загрузите BMP изображение", SwingConstants.CENTER);
        previewLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        previewLabel.setOpaque(true);
        previewLabel.setBackground(new Color(248, 249, 250));
        previewLabel.setPreferredSize(new Dimension(400, 400));
        previewLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 2));
        container.add(previewLabel, BorderLayout.CENTER);

        JPanel stats = new JPanel(new GridLayout(2, 2, 10, 10));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        dimensionsLabel = new JLabel("Размер: --");
        capacityLabel = new JLabel("Ёмкость: -- байт");
        JLabel typeLabel = new JLabel("Формат: Только BMP");
        JLabel methodLabel = new JLabel("Метод: LSB (младший бит)");

        stats.add(dimensionsLabel);
        stats.add(capacityLabel);
        stats.add(typeLabel);
        stats.add(methodLabel);

        container.add(stats, BorderLayout.SOUTH);
        return container;
    }

    private JPanel createTextPanel() {
        JPanel container = new JPanel(new BorderLayout());

        TitledBorder titleBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(155, 89, 182), 3),  // Фиолетовая рамка
                " РЕДАКТОР СООБЩЕНИЯ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 13),
                new Color(155, 89, 182)
        );
        container.setBorder(titleBorder);
        container.setBackground(new Color(250, 248, 255));  // Лавандовый фон

        inputArea = new JTextArea(14, 25);
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        inputArea.setMargin(new Insets(15, 15, 15, 15));
        inputArea.setBackground(new Color(255, 255, 255));

        inputArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshStats(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshStats(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshStats(); }
        });

        JScrollPane scroll = new JScrollPane(inputArea);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        container.add(scroll, BorderLayout.CENTER);

        JPanel metrics = new JPanel(new BorderLayout());
        metrics.setOpaque(false);
        metrics.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        charsLabel = new JLabel("Символов: 0");
        usageBar = new JProgressBar(0, 100);
        usageBar.setStringPainted(true);
        usageBar.setString("0%");
        usageBar.setForeground(new Color(39, 174, 96));  // Зеленый прогресс

        metrics.add(charsLabel, BorderLayout.WEST);
        metrics.add(usageBar, BorderLayout.CENTER);
        container.add(metrics, BorderLayout.SOUTH);

        return container;
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(25, 118, 210)), "📊 СТАТУС"));
        bar.setBackground(new Color(240, 245, 255));

        JLabel status = new JLabel("Готов к работе - Загрузите изображение");
        status.setFont(new Font("Arial", Font.BOLD, 12));
        bar.add(status);

        return bar;
    }

    private JButton makeButton(String label, Color bgColor) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(12, 22, 12, 22));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor.brighter().brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    // Остальные методы остаются ТЕМИ ЖЕ
    private void refreshStats() {
        if (activeImage == null) {
            charsLabel.setText("Символов: 0 (нет изображения)");
            usageBar.setValue(0);
            return;
        }

        int length = inputArea.getText().length();
        int maxChars = imageHandler.getMaxMessageSize(activeImage);

        charsLabel.setText(String.format("Символов: %d/%d", length, maxChars));

        int percent = maxChars > 0 ? Math.min((length * 100) / maxChars, 100) : 0;
        usageBar.setValue(percent);
        usageBar.setString(percent + "%");

        if (percent > 85) usageBar.setForeground(new Color(231, 76, 60));      // Красный
        else if (percent > 65) usageBar.setForeground(new Color(243, 156, 18)); // Оранжевый
        else usageBar.setForeground(new Color(39, 174, 96));                    // Зеленый
    }

    private void openSourceImage() {
        File file = showFileDialog(true);
        if (file != null) {
            try {
                sourceImage = imageHandler.loadImage(file.getAbsolutePath());
                activeImage = sourceImage;
                refreshPreview();
                inputArea.setText("");
                refreshStats();
                log.info("Исходное изображение загружено: {}", file.getName());
            } catch (Exception ex) {
                showError("Не удается загрузить изображение: " + ex.getMessage());
                log.error("Ошибка загрузки изображения", ex);
            }
        }
    }

    private void openTargetImage() {
        File file = showFileDialog(true);
        if (file != null) {
            try {
                activeImage = imageHandler.loadImage(file.getAbsolutePath());
                refreshPreview();
                log.info("Закодированное изображение загружено: {}", file.getName());
            } catch (Exception ex) {
                showError("Не удается загрузить изображение: " + ex.getMessage());
                log.error("Ошибка загрузки целевого изображения", ex);
            }
        }
    }

    private void hideMessage() {
        if (activeImage == null) {
            showWarning("Сначала загрузите изображение");
            return;
        }
        if (inputArea.getText().trim().isEmpty()) {
            showWarning("Введите сообщение для сокрытия");
            return;
        }

        try {
            activeImage = stegoEngine.encodeMessage(activeImage, inputArea.getText());
            refreshPreview();
            saveImage("закодированное.bmp");
            showSuccess("Сообщение успешно спрятано!");
            log.info("Кодирование завершено");
        } catch (Exception ex) {
            showError("Ошибка кодирования: " + ex.getMessage());
            log.error("Ошибка сокрытия сообщения", ex);
        }
    }

    private void extractMessage() {
        if (activeImage == null) {
            showWarning("Сначала загрузите изображение");
            return;
        }

        try {
            String message = stegoEngine.decodeMessage(activeImage);
            inputArea.setText(message);
            refreshStats();
            showSuccess("Сообщение извлечено!");
            log.info("Декодирование завершено");
        } catch (Exception ex) {
            showError("Не удается извлечь сообщение: " + ex.getMessage());
            log.error("Ошибка извлечения", ex);
        }
    }

    private void visualizeBits() {
        if (activeImage == null) {
            showWarning("Сначала загрузите изображение");
            return;
        }

        try {
            bitplaneImage = imageHandler.extractLSBImage(activeImage);
            saveImage("lsb_визуализация.bmp");
            showSuccess("LSB визуализация сохранена!");
            log.info("LSB визуализация создана");
        } catch (Exception ex) {
            showError("Ошибка визуализации: " + ex.getMessage());
            log.error("Ошибка LSB визуализации", ex);
        }
    }

    private File showFileDialog(boolean isOpen) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("BMP файлы (*.bmp)", "bmp"));
        chooser.setAcceptAllFileFilterUsed(false);

        int result = isOpen ? chooser.showOpenDialog(this) : chooser.showSaveDialog(this);
        return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    private void saveImage(String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("BMP файлы (*.bmp)", "bmp"));
        chooser.setSelectedFile(new File(defaultName));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                imageHandler.saveImage(activeImage, chooser.getSelectedFile().getAbsolutePath());
                log.info("Изображение сохранено: {}", chooser.getSelectedFile().getName());
            } catch (Exception ex) {
                showError("Ошибка сохранения: " + ex.getMessage());
            }
        }
    }

    private void refreshPreview() {
        if (activeImage != null) {
            Image scaled = activeImage.getScaledInstance(380, 380, Image.SCALE_SMOOTH);
            previewLabel.setIcon(new ImageIcon(scaled));

            dimensionsLabel.setText(String.format("Размер: %dx%d",
                    activeImage.getWidth(), activeImage.getHeight()));

            int capacity = imageHandler.getMaxMessageSize(activeImage);
            capacityLabel.setText(String.format("Ёмкость: %d байт", capacity));
        }
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, " Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, " Предупреждение", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, " Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
