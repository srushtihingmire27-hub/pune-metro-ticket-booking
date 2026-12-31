package ui;

import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Inline success / error / info message strip. */
public class Banner extends RoundedPanel {

    public enum Type { SUCCESS, ERROR, INFO, WARNING }

    private final JLabel iconLabel = new JLabel();
    private final JLabel textLabel = new JLabel();

    public Banner() {
        super(12, Theme.SUCCESS_BG, Theme.SUCCESS_BORDER, 0);
        setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 14));
        setLayout(new BorderLayout(10, 0));
        add(iconLabel, BorderLayout.WEST);
        add(textLabel, BorderLayout.CENTER);
        setVisible(false);
    }

    public void show(Type type, String message) {
        Color bg;
        Color border;
        Color fg;
        Color iconColor;
        String icon;
        switch (type) {
            case SUCCESS -> {
                bg = Theme.SUCCESS_BG;
                border = Theme.SUCCESS_BORDER;
                fg = new Color(0x14532D);
                iconColor = Theme.SUCCESS;
                icon = "checkCircle";
            }
            case ERROR -> {
                bg = Theme.DANGER_BG;
                border = Theme.DANGER_BORDER;
                fg = new Color(0x8F1D1D);
                iconColor = Theme.DANGER;
                icon = "alert";
            }
            case WARNING -> {
                bg = Theme.WARNING_BG;
                border = Theme.WARNING_BORDER;
                fg = new Color(0x7C4706);
                iconColor = Theme.WARNING;
                icon = "alert";
            }
            default -> {
                bg = Theme.INFO_BG;
                border = Theme.INFO_BORDER;
                fg = new Color(0x1E3A8A);
                iconColor = Theme.INFO;
                icon = "info";
            }
        }
        setFill(bg);
        setBorderColor(border);
        iconLabel.setIcon(Icons.icon(icon, 18, iconColor));
        textLabel.setText(message);
        textLabel.setFont(Theme.bold(13f));
        textLabel.setForeground(fg);
        textLabel.setToolTipText(message);
        setVisible(true);
        revalidate();
        repaint();
    }

    public void dismiss() {
        if (isVisible()) {
            setVisible(false);
            revalidate();
            repaint();
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
