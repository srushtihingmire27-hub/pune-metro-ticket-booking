package ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/** Small modal confirmation dialog styled like the rest of the app. */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    public static boolean confirm(Component parent, String title, String heading, String message,
                                  String confirmText, String cancelText, boolean danger) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog;
        if (owner instanceof Frame frame) {
            dialog = new JDialog(frame, title, true);
        } else if (owner instanceof Dialog dialogOwner) {
            dialog = new JDialog(dialogOwner, title, true);
        } else {
            dialog = new JDialog((Frame) null, title, true);
        }
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));

        Color fg = danger ? Theme.DANGER : Theme.PRIMARY;
        Color bg = danger ? Theme.DANGER_BG : Theme.PRIMARY_SOFT;
        IconTile tile = new IconTile(danger ? "alert" : "info", 44, bg, fg);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(Theme.bold(18f));
        headingLabel.setForeground(Theme.TEXT);
        headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel messageLabel = new JLabel("<html><div style='width: 255px;'>" + escape(message) + "</div></html>");
        messageLabel.setFont(Theme.regular(13.5f));
        messageLabel.setForeground(Theme.TEXT_SECONDARY);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(headingLabel);
        text.add(Box.createVerticalStrut(6));
        text.add(messageLabel);

        JPanel tileHolder = new JPanel(new BorderLayout());
        tileHolder.setOpaque(false);
        tileHolder.add(tile, BorderLayout.NORTH);

        JPanel top = new JPanel(new BorderLayout(14, 0));
        top.setOpaque(false);
        top.add(tileHolder, BorderLayout.WEST);
        top.add(text, BorderLayout.CENTER);

        final boolean[] confirmed = {false};
        MetroButton cancel = MetroButton.secondary(cancelText, null).compact();
        MetroButton ok = (danger ? MetroButton.danger(confirmText, null) : MetroButton.primary(confirmText, null))
                .compact();
        cancel.addActionListener(e -> dialog.dispose());
        ok.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(ok);

        root.add(top, BorderLayout.NORTH);
        root.add(buttons, BorderLayout.SOUTH);

        JRootPane rootPane = dialog.getRootPane();
        rootPane.setBorder(BorderFactory.createEmptyBorder());
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeDialog");
        rootPane.getActionMap().put("closeDialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.setContentPane(root);
        dialog.pack();
        if (dialog.getWidth() < 440) {
            dialog.setSize(440, dialog.getHeight());
        }
        dialog.setLocationRelativeTo(owner != null ? owner : parent);
        SwingUtilities.invokeLater(cancel::requestFocusInWindow);
        dialog.setVisible(true);
        return confirmed[0];
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
