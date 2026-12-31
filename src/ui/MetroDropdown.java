package ui;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

/**
 * Custom-painted dropdown with a search-free popup list. Used for station
 * selection; behaves like a normal select box (mouse + keyboard).
 */
public class MetroDropdown<E> extends JComponent {

    private static final int FIELD_HEIGHT = 46;
    private static final int ROW_HEIGHT = 38;
    private static final int MAX_ROWS = 6;
    private static final int RADIUS = 12;

    private final List<E> items = new ArrayList<>();
    private final List<ActionListener> listeners = new ArrayList<>();
    private Function<E, String> labeler = String::valueOf;
    private E selected;
    private String placeholder = "Select";
    private boolean error;
    private boolean hovered;
    private boolean popupOpen;
    private int hoverIndex = -1;

    private JPopupMenu popup;
    private JList<E> list;

    public MetroDropdown() {
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

            @Override
            public void mousePressed(MouseEvent e) {
                if (!isEnabled()) {
                    return;
                }
                requestFocusInWindow();
                togglePopup();
            }
        });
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
        installKeyBindings();
    }

    // ------------------------------------------------------------------- API
    public void setItems(Collection<E> newItems) {
        items.clear();
        items.addAll(newItems);
        if (selected != null && !items.contains(selected)) {
            selected = null;
        }
        hidePopup();
        repaint();
    }

    public List<E> getItems() {
        return new ArrayList<>(items);
    }

    public void setLabeler(Function<E, String> labeler) {
        this.labeler = labeler == null ? String::valueOf : labeler;
        repaint();
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public E getSelectedItem() {
        return selected;
    }

    public void setSelectedItem(E item) {
        this.selected = (item != null && items.contains(item)) ? item : null;
        repaint();
    }

    public int getSelectedIndex() {
        return selected == null ? -1 : items.indexOf(selected);
    }

    public void setSelectedIndex(int index) {
        this.selected = (index >= 0 && index < items.size()) ? items.get(index) : null;
        repaint();
    }

    public void setError(boolean error) {
        this.error = error;
        repaint();
    }

    public void addActionListener(ActionListener listener) {
        listeners.add(listener);
    }

    public void removeActionListener(ActionListener listener) {
        listeners.remove(listener);
    }

    private void fireAction() {
        ActionEvent event = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "selectionChanged");
        for (ActionListener listener : new ArrayList<>(listeners)) {
            listener.actionPerformed(event);
        }
    }

    // --------------------------------------------------------------- keyboard
    private void installKeyBindings() {
        InputMap im = getInputMap(WHEN_FOCUSED);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "metroDown");
        am.put("metroDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (popupOpen) {
                    moveHighlight(1);
                } else {
                    showPopup();
                }
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "metroUp");
        am.put("metroUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (popupOpen) {
                    moveHighlight(-1);
                }
            }
        });

        AbstractAction accept = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (popupOpen) {
                    commitHighlight();
                } else {
                    showPopup();
                }
            }
        };
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "metroAccept");
        am.put("metroAccept", accept);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "metroAccept");
        am.put("metroAccept", accept);

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "metroCancel");
        am.put("metroCancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hidePopup();
            }
        });
    }

    private void moveHighlight(int delta) {
        if (!popupOpen || list == null || items.isEmpty()) {
            return;
        }
        int current = hoverIndex;
        int next;
        if (current < 0) {
            next = delta > 0 ? 0 : items.size() - 1;
        } else {
            next = Math.max(0, Math.min(items.size() - 1, current + delta));
        }
        hoverIndex = next;
        list.ensureIndexIsVisible(next);
        list.repaint();
    }

    private void commitHighlight() {
        if (hoverIndex >= 0 && hoverIndex < items.size()) {
            commitIndex(hoverIndex);
        } else {
            hidePopup();
        }
    }

    // ------------------------------------------------------------------ popup
    private void togglePopup() {
        if (popupOpen) {
            hidePopup();
        } else {
            showPopup();
        }
    }

    private void showPopup() {
        if (!isEnabled() || items.isEmpty() || popupOpen) {
            return;
        }
        hoverIndex = selected == null ? -1 : items.indexOf(selected);

        DefaultListModel<E> model = new DefaultListModel<>();
        for (E item : items) {
            model.addElement(item);
        }
        list = new JList<>(model);
        list.setFixedCellHeight(ROW_HEIGHT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setOpaque(false);
        list.setFocusable(false);
        list.setCellRenderer(new Renderer());
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        list.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int idx = list.locationToIndex(e.getPoint());
                if (idx >= 0 && !list.getCellBounds(idx, idx).contains(e.getPoint())) {
                    idx = -1;
                }
                if (idx != hoverIndex) {
                    hoverIndex = idx;
                    list.repaint();
                }
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverIndex = -1;
                list.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = list.locationToIndex(e.getPoint());
                if (idx >= 0 && list.getCellBounds(idx, idx).contains(e.getPoint())) {
                    commitIndex(idx);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(items.size() > MAX_ROWS
                ? ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
                : ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        SlimScrollBarUI.install(scroll.getVerticalScrollBar());
        scroll.getVerticalScrollBar().setUnitIncrement(ROW_HEIGHT);
        int popupWidth = Math.max(getWidth(), 200);
        int rows = Math.min(items.size(), MAX_ROWS);
        scroll.setPreferredSize(new Dimension(popupWidth - 12, rows * ROW_HEIGHT));

        RoundedPanel content = new RoundedPanel(12, Theme.CARD, Theme.BORDER_STRONG, 6);
        content.setLayout(new BorderLayout());
        content.add(scroll, BorderLayout.CENTER);

        popup = new JPopupMenu();
        popup.setLayout(new BorderLayout());
        popup.setBorderPainted(false);
        popup.setOpaque(false);
        popup.setFocusable(false);
        popup.setLightWeightPopupEnabled(false);
        popup.setBorder(BorderFactory.createEmptyBorder());
        popup.add(content, BorderLayout.CENTER);
        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                popupOpen = false;
                repaint();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                popupOpen = false;
                repaint();
            }
        });
        popupOpen = true;
        popup.show(this, 0, getHeight() + 4);
        repaint();
    }

    private void hidePopup() {
        if (popup != null && popup.isVisible()) {
            popup.setVisible(false);
        }
        popupOpen = false;
        repaint();
    }

    private void commitIndex(int index) {
        if (index < 0 || index >= items.size()) {
            hidePopup();
            return;
        }
        selected = items.get(index);
        hidePopup();
        fireAction();
        repaint();
    }

    // ---------------------------------------------------------------- painting
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.prepare(g2);
        int w = getWidth();
        int h = getHeight();
        boolean en = isEnabled();
        boolean focused = isFocusOwner();
        Color border = !en ? Theme.BORDER
                : error ? Theme.DANGER
                : (focused || popupOpen) ? Theme.PRIMARY
                : hovered ? Theme.PRIMARY_BRIGHT : Theme.BORDER_STRONG;
        float bw = (error || focused || popupOpen) ? 1.6f : 1.2f;

        Theme.fillRounded(g2, 0, 0, w, h, RADIUS, en ? Color.WHITE : new Color(0xF7F6FA));
        Theme.strokeRounded(g2, 0.5, 0.5, w - 1, h - 1, RADIUS, border, bw);

        boolean hasValue = selected != null;
        String shown = hasValue ? labeler.apply(selected) : placeholder;
        Font font = Theme.regular(14.5f);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(en && hasValue ? Theme.TEXT : Theme.TEXT_MUTED);

        Shape oldClip = g2.getClip();
        g2.clipRect(1, 1, Math.max(0, w - 2), Math.max(0, h - 2));
        String text = Theme.ellipsize(shown == null ? "" : shown, fm, Math.max(10, w - 14 - 32));
        g2.drawString(text, 14, (h - fm.getHeight()) / 2f + fm.getAscent());
        g2.setClip(oldClip);

        int cs = 16;
        double cx = w - 14 - cs;
        double cy = (h - cs) / 2.0;
        Color chevronColor = !en ? Theme.TEXT_MUTED : (focused || popupOpen) ? Theme.PRIMARY : Theme.TEXT_SECONDARY;
        if (popupOpen) {
            double mx = cx + cs / 2.0;
            double my = cy + cs / 2.0;
            g2.translate(mx, my);
            g2.rotate(Math.PI);
            g2.translate(-mx, -my);
        }
        Icons.paint(g2, "chevronDown", cx, cy, cs, chevronColor);
        g2.dispose();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        if (!enabled) {
            hidePopup();
        }
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(200, FIELD_HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(80, FIELD_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT);
    }

    /** Renders one row of the popup list. */
    private final class Renderer extends JComponent implements ListCellRenderer<E> {
        private E value;
        private boolean highlighted;

        @Override
        public Component getListCellRendererComponent(JList<? extends E> list, E value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            this.value = value;
            this.highlighted = index == hoverIndex;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.prepare(g2);
            int w = getWidth();
            int h = getHeight();
            if (highlighted) {
                Theme.fillRounded(g2, 4, 2, w - 8, h - 4, 9, Theme.PRIMARY_SOFT);
            }
            String text = labeler.apply(value);
            Font font = highlighted ? Theme.bold(14f) : Theme.regular(14f);
            g2.setFont(font);
            g2.setColor(highlighted ? Theme.PRIMARY : Theme.TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(Theme.ellipsize(text == null ? "" : text, fm, Math.max(10, w - 28)),
                    14, (h - fm.getHeight()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }
}
