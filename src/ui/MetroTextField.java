package ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Rounded, flat text input with placeholder and error state. */
public class MetroTextField extends JTextField {

    private final String placeholder;
    private final int fieldHeight;
    private boolean error;
    private boolean hovered;

    public MetroTextField(String placeholder) {
        this(placeholder, 46);
    }

    public MetroTextField(String placeholder, int fieldHeight) {
        this.placeholder = placeholder;
        this.fieldHeight = fieldHeight;
        setOpaque(false);
        setFont(Theme.regular(14.5f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.PRIMARY);
        setSelectionColor(Theme.PRIMARY_SOFT_2);
        setSelectedTextColor(Theme.TEXT);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repaint();
            }
        });
    }

    public void setError(boolean error) {
        if (this.error != error) {
            this.error = error;
            repaint();
        }
    }

    public boolean isError() {
        return error;
    }

    /** Trimmed field contents. */
    public String value() {
        return getText() == null ? "" : getText().trim();
    }

    public void clear() {
        setText("");
        setError(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        boolean focused = isFocusOwner();
        Color border = error ? Theme.DANGER
                : focused ? Theme.PRIMARY
                : hovered ? Theme.PRIMARY_BRIGHT : Theme.BORDER_STRONG;
        float bw = (error || focused) ? 1.6f : 1.2f;
        Theme.fillRounded(g2, 0, 0, w, h, 12, isEnabled() ? Color.WHITE : new Color(0xF7F6FA));
        Theme.strokeRounded(g2, 0.5, 0.5, w - 1, h - 1, 12, border, bw);
        g2.dispose();

        super.paintComponent(g);

        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D g3 = (Graphics2D) g.create();
            Theme.prepare(g3);
            g3.setFont(getFont());
            g3.setColor(Theme.TEXT_MUTED);
            FontMetrics fm = g3.getFontMetrics();
            Insets in = getInsets();
            Shape clip = g3.getClip();
            g3.clipRect(in.left, 0, Math.max(0, w - in.left - in.right), h);
            int maxW = Math.max(10, w - in.left - in.right);
            String text = Theme.ellipsize(placeholder, fm, maxW);
            g3.drawString(text, in.left, (h - fm.getHeight()) / 2f + fm.getAscent());
            g3.setClip(clip);
            g3.dispose();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(Math.max(90, super.getPreferredSize().width), fieldHeight);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(70, fieldHeight);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, fieldHeight);
    }
}
