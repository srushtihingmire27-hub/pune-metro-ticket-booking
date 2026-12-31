package ui;

import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** Compact KPI card: tinted icon tile + big value + caption. */
public class StatCard extends RoundedPanel {

    public StatCard(String icon, String caption, JLabel valueLabel, Color iconBg, Color iconFg) {
        super(16, Theme.CARD, Theme.BORDER, 0);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 14));
        setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(0, 0, 0, 12);
        add(new IconTile(icon, 42, iconBg, iconFg), gc);

        valueLabel.setFont(Theme.bold(24f));
        valueLabel.setForeground(Theme.TEXT);
        JLabel cap = Ui.text(caption, Theme.regular(12.5f), Theme.TEXT_SECONDARY);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(0, 0, 0, 0);
        add(Ui.vbox(valueLabel, 2, cap), gc);
    }
}
