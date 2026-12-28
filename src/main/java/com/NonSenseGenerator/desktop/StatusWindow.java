package com.NonSenseGenerator.desktop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.AWTError;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.HeadlessException;
import java.net.URL;
import java.util.ResourceBundle;

/** Says that the application is running and lets the user open the page or quit. Closing it also quits. */
final class StatusWindow {

    private static final Logger logger = LoggerFactory.getLogger(StatusWindow.class);

    private final ResourceBundle texts = ResourceBundle.getBundle("messages");
    // All null when there is no screen; the application then runs without a window
    private JLabel status;
    private JButton openButton;
    private JFrame frame;
    private String url;

    static StatusWindow open() {
        StatusWindow window = new StatusWindow();
        try {
            SwingUtilities.invokeAndWait(window::build);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception | AWTError e) {
            logger.warn("Running without a window: {}", String.valueOf(e.getCause()));
        }
        return window;
    }

    private void build() throws HeadlessException {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            logger.debug("Using the default look", e);
        }
        JFrame newFrame = new JFrame(texts.getString("app.title"));
        URL icon = StatusWindow.class.getResource("/static/icons/icon.png");
        if (icon != null) {
            newFrame.setIconImage(new ImageIcon(icon).getImage());
        }

        status = new JLabel(texts.getString("desktop.starting"));
        openButton = new JButton(texts.getString("desktop.open"));
        openButton.setEnabled(false);
        openButton.addActionListener(event -> Browser.open(url));
        JButton quitButton = new JButton(texts.getString("desktop.quit"));
        quitButton.addActionListener(event -> System.exit(0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttons.add(openButton);
        buttons.add(Box.createHorizontalStrut(8));
        buttons.add(quitButton);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(status);
        content.add(Box.createVerticalStrut(16));
        content.add(buttons);

        newFrame.setContentPane(content);
        newFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        newFrame.setResizable(false);
        show(newFrame);
        frame = newFrame;
    }

    private static void show(JFrame window) {
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    void showRunning(String address) {
        url = address;
        update(texts.getString("desktop.running").replace("{0}", address), true);
    }

    void showFailure() {
        if (frame == null) {
            System.exit(1);
        }
        update(texts.getString("desktop.failed"), false);
    }

    private void update(String message, boolean canOpen) {
        if (frame == null) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            status.setText(message);
            openButton.setEnabled(canOpen);
            frame.pack();
        });
    }
}
