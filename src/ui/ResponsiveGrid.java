package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Equal-width card grid that wraps to fewer columns on narrow windows. Cards
 * all share the same fixed height. Used as a direct child of a {@link Page}.
 */
public class ResponsiveGrid extends JPanel {

    private final int minCellWidth;
    private final int gap;
    private final int cellHeight;

    public ResponsiveGrid(int minCellWidth, int gap, int cellHeight) {
        this.minCellWidth = minCellWidth;
        this.gap = gap;
        this.cellHeight = cellHeight;
        setOpaque(false);
        setLayout(null);
    }

    private List<Component> cells() {
        List<Component> list = new ArrayList<>();
        for (Component c : getComponents()) {
            if (c.isVisible()) {
                list.add(c);
            }
        }
        return list;
    }

    private int columnsFor(int width, int count) {
        if (count <= 0) {
            return 1;
        }
        if (width <= 0) {
            return Math.min(count, 2);
        }
        int cols = (width + gap) / (minCellWidth + gap);
        return Math.max(1, Math.min(count, cols));
    }

    private int heightFor(int width) {
        int n = cells().size();
        if (n == 0) {
            return 0;
        }
        int cols = columnsFor(width, n);
        int rows = (n + cols - 1) / cols;
        return rows * cellHeight + (rows - 1) * gap;
    }

    @Override
    public void doLayout() {
        List<Component> visible = cells();
        int n = visible.size();
        if (n == 0) {
            return;
        }
        int width = Math.max(1, getWidth());
        int cols = columnsFor(width, n);
        int cellW = Math.max(40, (width - gap * (cols - 1)) / cols);
        for (int i = 0; i < n; i++) {
            int row = i / cols;
            int col = i % cols;
            visible.get(i).setBounds(col * (cellW + gap), row * (cellHeight + gap), cellW, cellHeight);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int w = getWidth() > 0 ? getWidth() : 800;
        return new Dimension(w, heightFor(w));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
