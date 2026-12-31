package ui;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.border.EmptyBorder;

/**
 * The scrolling content area of a page. Sections are stacked vertically and
 * always take the full available width. Width-aware sections
 * ({@link ResponsiveColumns}, {@link ResponsiveGrid}) are measured at the
 * current width so the page reflows when the window is resized.
 */
public class Page extends JPanel implements Scrollable {

    private final int defaultGap;
    private final Map<Component, Integer> gapAfter = new IdentityHashMap<>();

    public Page() {
        this(18);
    }

    public Page(int gap) {
        this.defaultGap = gap;
        setOpaque(false);
        setLayout(null);
        setBorder(new EmptyBorder(4, 28, 28, 28));
    }

    /** Adds a full-width section using the page's default gap. */
    public void addSection(Component component) {
        addSection(component, defaultGap);
    }

    /** Adds a full-width section with a custom gap below it. */
    public void addSection(Component component, int gapBelow) {
        gapAfter.put(component, gapBelow);
        super.add(component);
        revalidate();
    }

    public JScrollPane wrap() {
        JScrollPane scroll = new JScrollPane(this);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        SlimScrollBarUI.install(scroll.getVerticalScrollBar());
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getVerticalScrollBar().setBlockIncrement(200);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Page.this.revalidate();
            }
        });
        return scroll;
    }

    private int measureWidth() {
        int w = 0;
        if (getParent() instanceof JViewport) {
            w = getParent().getWidth();
        }
        if (w <= 0) {
            w = getWidth();
        }
        if (w <= 0) {
            w = 960;
        }
        return w;
    }

    private int layoutSections(boolean applyBounds) {
        int width = measureWidth();
        Insets in = getInsets();
        int available = Math.max(240, width - in.left - in.right);
        int y = in.top;
        int lastGap = 0;
        for (Component c : getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            c.setSize(available, Short.MAX_VALUE);
            int h = Math.max(1, c.getPreferredSize().height);
            if (applyBounds) {
                c.setBounds(in.left, y, available, h);
            }
            int sectionGap = gapAfter.getOrDefault(c, defaultGap);
            y += h + sectionGap;
            lastGap = sectionGap;
        }
        y -= lastGap;
        return y + in.bottom;
    }

    @Override
    public void doLayout() {
        layoutSections(true);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = measureWidth();
        return new Dimension(width, layoutSections(false));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(1000, 620);
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        int page = visibleRect.height - 48;
        return Math.max(64, page);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
