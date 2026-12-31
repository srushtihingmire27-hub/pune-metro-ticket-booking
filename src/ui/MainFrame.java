package ui;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Main application window: purple navigation rail on the left, page header on
 * top and the currently selected page in the centre. Implements
 * {@link AppNavigator} so views can navigate and trigger refreshes.
 */
public class MainFrame extends JFrame implements AppNavigator {

    private static final String APP_TITLE = "Pune Metro – Ticket Booking";

    private final MetroBackend backend;
    private final Sidebar sidebar;
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();
    private final JPanel pages = new JPanel(new CardLayout());
    private final Map<String, JComponent> pageComponents = new LinkedHashMap<>();
    private MetroButton headerBookButton;

    private final DashboardView dashboardView;
    private final BookTicketView bookTicketView;
    private final TicketDetailsView ticketDetailsView;
    private final HistoryView historyView;
    private final CancelTicketView cancelTicketView;

    private final Map<String, String[]> headerText = Map.of(
            PAGE_DASHBOARD, new String[]{"Dashboard", "Welcome back! Where would you like to go today?"},
            PAGE_BOOK, new String[]{"Book Ticket", "Choose your stations and passenger details."},
            PAGE_DETAILS, new String[]{"Ticket Details", "Look up a ticket using its Ticket ID."},
            PAGE_HISTORY, new String[]{"Booking History", "Every booking made in this session."},
            PAGE_CANCEL, new String[]{"Cancel Ticket", "Cancel an active ticket in a few clicks."});

    private String currentPage = PAGE_DASHBOARD;

    public MainFrame(MetroBackend backend) {
        super(APP_TITLE);
        this.backend = backend;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);

        // ------------------------------------------------------------- sidebar
        sidebar = new Sidebar(this::navigateFromSidebar, backend.stations().size());
        root.add(sidebar, BorderLayout.WEST);

        // -------------------------------------------------------- main column
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.setOpaque(true);
        root.add(main, BorderLayout.CENTER);

        main.add(buildHeader(), BorderLayout.NORTH);

        pages.setOpaque(true);
        pages.setBackground(Theme.BG);
        pages.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        dashboardView = new DashboardView(this);
        bookTicketView = new BookTicketView(this);
        ticketDetailsView = new TicketDetailsView(this);
        historyView = new HistoryView(this);
        cancelTicketView = new CancelTicketView(this);

        registerPage(PAGE_DASHBOARD, dashboardView.component());
        registerPage(PAGE_BOOK, bookTicketView.component());
        registerPage(PAGE_DETAILS, ticketDetailsView.component());
        registerPage(PAGE_HISTORY, historyView.component());
        registerPage(PAGE_CANCEL, cancelTicketView.component());

        main.add(pages, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1040, 700));
        setSize(1320, 860);
        setLocationRelativeTo(null);

        showPage(PAGE_DASHBOARD);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(true);
        header.setBackground(Theme.BG);
        header.setBorder(BorderFactory.createEmptyBorder(22, 28, 12, 28));

        pageTitle.setFont(Theme.bold(25f));
        pageTitle.setForeground(Theme.TEXT);
        pageSubtitle.setFont(Theme.regular(13.3f));
        pageSubtitle.setForeground(Theme.TEXT_SECONDARY);
        JPanel titles = Ui.vbox(pageTitle, 4, pageSubtitle);
        header.add(titles, BorderLayout.CENTER);

        PillLabel status = PillLabel.dot("Service operational", Theme.SUCCESS, Theme.SUCCESS_BG, Theme.SUCCESS);
        headerBookButton = MetroButton.primary("Book Ticket", "ticket").compact();
        headerBookButton.setToolTipText("Book a new ticket");
        headerBookButton.addActionListener(e -> showPage(PAGE_BOOK));
        JPanel right = Ui.hbox(status, 12, headerBookButton);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private void registerPage(String key, JComponent component) {
        pageComponents.put(key, component);
        pages.add(component, key);
    }

    private void navigateFromSidebar(String page) {
        showPage(page);
    }

    // ------------------------------------------------------------ AppNavigator
    @Override
    public void showPage(String page) {
        if (!pageComponents.containsKey(page)) {
            page = PAGE_DASHBOARD;
        }
        currentPage = page;
        String[] texts = headerText.get(page);
        pageTitle.setText(texts[0]);
        pageSubtitle.setText(texts[1]);
        sidebar.setActive(page);
        headerBookButton.setVisible(!PAGE_BOOK.equals(page));
        ((CardLayout) pages.getLayout()).show(pages, page);

        switch (page) {
            case PAGE_DASHBOARD -> dashboardView.refresh();
            case PAGE_BOOK -> bookTicketView.onShow();
            case PAGE_DETAILS -> ticketDetailsView.onShow();
            case PAGE_HISTORY -> historyView.onShow();
            case PAGE_CANCEL -> cancelTicketView.onShow();
            default -> {
            }
        }
        pages.revalidate();
        pages.repaint();
    }

    @Override
    public void openTicketDetails(int ticketId) {
        showPage(PAGE_DETAILS);
        ticketDetailsView.searchById(ticketId);
    }

    @Override
    public void openCancel(int ticketId) {
        showPage(PAGE_CANCEL);
        cancelTicketView.prefill(ticketId);
    }

    @Override
    public void dataChanged() {
        dashboardView.refresh();
        historyView.refresh();
        cancelTicketView.refresh();
        ticketDetailsView.refresh();
    }

    @Override
    public MetroBackend backend() {
        return backend;
    }
}
