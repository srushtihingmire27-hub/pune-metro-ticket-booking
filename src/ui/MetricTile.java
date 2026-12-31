package ui;

import java.awt.*;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

/** Small soft tile used for Stops / Stations / Fare summaries. */
public class MetricTile extends RoundedPanel {

    public MetricTile(String caption, JLabel valueLabel, Color fill, Color border, Color valueColor) {
        super(12, fill, border, 0);
        setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        JLabel cap = Ui.text(caption.toUpperCase(Locale.ROOT), Theme.caps(9.5f), Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.bold(19f));
        valueLabel.setForeground(valueColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(cap);
        add(Box.createVerticalStrut(4));
        add(valueLabel);
    }
}
