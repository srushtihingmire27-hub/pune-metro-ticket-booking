package ui;

import java.awt.*;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Small factory helpers that keep the view code compact and consistent. */
public final class Ui {

    private Ui() {
    }

    public static JPanel clear() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        return panel;
    }

    /**
     * Vertical stack. Items may be components, Integer gaps, or null (vertical glue).
     * Its maximum height follows its preferred height, so stacks never stretch
     * awkwardly inside BoxLayout cards that are taller than their content.
     */
    public static JPanel vbox(Object... items) {
        JPanel panel = new Stack(BoxLayout.Y_AXIS);
        for (Object item : items) {
            if (item == null) {
                panel.add(Box.createVerticalGlue());
            } else if (item instanceof Integer gap) {
                panel.add(Box.createVerticalStrut(gap));
            } else if (item instanceof Component c) {
                if (c instanceof JComponent jc) {
                    jc.setAlignmentX(Component.LEFT_ALIGNMENT);
                }
                panel.add(c);
            }
        }
        return panel;
    }

    /**
     * Horizontal row. Items may be components, Integer gaps, or null (horizontal glue).
     */
    public static JPanel hbox(Object... items) {
        JPanel panel = new Stack(BoxLayout.X_AXIS);
        for (Object item : items) {
            if (item == null) {
                panel.add(Box.createHorizontalGlue());
            } else if (item instanceof Integer gap) {
                panel.add(Box.createHorizontalStrut(gap));
            } else if (item instanceof Component c) {
                if (c instanceof JComponent jc) {
                    jc.setAlignmentY(Component.CENTER_ALIGNMENT);
                }
                panel.add(c);
            }
        }
        return panel;
    }

    public static JLabel text(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Wrapping HTML label with a fixed wrap width so its preferred height is stable. */
    public static JLabel html(String text, int width, float fontSize, Color color) {
        JLabel label = new JLabel("<html><div style='width: " + width + "px;'>" + text + "</div></html>");
        label.setFont(Theme.regular(fontSize));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** Small uppercase section heading with letter spacing. */
    public static JLabel section(String text) {
        return text(text, Theme.caps(10.5f), Theme.TEXT_MUTED);
    }

    public static JComponent divider() {
        JPanel line = new JPanel();
        line.setOpaque(false);
        line.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        Dimension d = new Dimension(10, 1);
        line.setPreferredSize(d);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setMinimumSize(d);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    /** Dashed rule that gives ticket cards their "tear here" look. */
    public static JComponent dashedDivider() {
        JComponent line = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(Theme.BORDER_STRONG);
                g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        1f, new float[]{5f, 5f}, 0f));
                g2.drawLine(0, 1, getWidth(), 1);
                g2.dispose();
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(10, 2));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        line.setMinimumSize(new Dimension(10, 2));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    /** Reserved error label under an input (keeps its height so layouts don't jump). */
    public static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(Theme.regular(11.5f));
        label.setForeground(Theme.DANGER);
        label.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 2));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return label;
    }

    public static void setError(JLabel label, String message) {
        label.setText(message == null || message.isBlank() ? " " : message);
    }

    /** Label + input + reserved error label. */
    public static JPanel field(String labelText, JComponent field, JLabel error) {
        JLabel label = text(labelText, Theme.bold(12.5f), Theme.TEXT_SECONDARY);
        return vbox(label, 6, field, error);
    }

    /** Calls the runnable whenever the text of the field changes. */
    public static void onChange(JTextField field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    /**
     * Horizontal row of components with proportional widths (GridBagLayout).
     * The row's maximum height follows its preferred height so it behaves well
     * inside BoxLayout cards.
     */
    public static JPanel columns(int hgap, double[] weights, Component... comps) {
        JPanel row = new GridRow();
        row.setLayout(new GridBagLayout());
        for (int i = 0; i < comps.length; i++) {
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = i;
            gc.gridy = 0;
            gc.weightx = i < weights.length ? weights[i] : 1;
            gc.weighty = 0;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.anchor = GridBagConstraints.WEST;
            int left = i == 0 ? 0 : hgap / 2;
            int right = i == comps.length - 1 ? 0 : hgap / 2;
            gc.insets = new Insets(0, left, 0, right);
            row.add(comps[i], gc);
        }
        return row;
    }

    private static final class GridRow extends JPanel {
        GridRow() {
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    /** BoxLayout panel whose maximum height tracks its current preferred height. */
    private static final class Stack extends JPanel {
        Stack(int axis) {
            setOpaque(false);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setLayout(new BoxLayout(this, axis));
        }

        @Override
        public Dimension getMaximumSize() {
            Dimension pref = getPreferredSize();
            return new Dimension(Integer.MAX_VALUE, pref.height);
        }
    }

    /** Centres a component both horizontally and vertically inside a transparent wrapper. */
    public static JPanel centered(Component content) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(content);
        return wrapper;
    }
}
