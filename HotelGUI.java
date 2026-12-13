import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HotelGUI extends JFrame {

    private final Color NAVY = new Color(25, 42, 75);
    private final Color BLUE = new Color(48, 91, 160);
    private final Color BG = new Color(244, 247, 252);
    private final Color GREEN = new Color(35, 145, 100);
    private final Color RED = new Color(190, 65, 65);
    private final Color ORANGE = new Color(230, 140, 40);
    private final Color HOVER = new Color(60, 85, 130);

    private final ArrayList<Room> rooms = new ArrayList<>();
    private final ArrayList<Reservation> bookings = new ArrayList<>();

    private JPanel contentPanel;
    private JPanel sidebar;
    private JLabel totalRoomsLabel, availableRoomsLabel, bookingsLabel;
    private JLabel statusBar;
    private JLabel clockLabel;
    private JButton activeButton;
    private String currentPage = "Dashboard";

    public HotelGUI() {
        setTitle("Hotel Reservation Management System");
        setSize(1150, 750);
        setMinimumSize(new Dimension(950, 620));
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initializeRooms();
        createInterface();
        showDashboard();
        startClock();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        HotelGUI.this,
                        "Save data and exit?",
                        "Exit Confirmation",
                        JOptionPane.YES_NO_CANCEL_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    saveData();
                    dispose();
                } else if (choice == JOptionPane.NO_OPTION) {
                    dispose();
                }
            }
        });

        setupKeyboardShortcuts();
        setVisible(true);
    }

    private void setupKeyboardShortcuts() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke("control B"), "book");
        am.put("book", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { showBookingForm(); }
        });

        im.put(KeyStroke.getKeyStroke("control D"), "dash");
        am.put("dash", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { showDashboard(); }
        });

        im.put(KeyStroke.getKeyStroke("control Q"), "quit");
        am.put("quit", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { saveData(); dispose(); }
        });
    }

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            if (clockLabel != null) {
                clockLabel.setText(LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  HH:mm:ss")));
            }
        });
        timer.start();
    }

    private void initializeRooms() {
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
    }

    // ================= INTERFACE =================
    private void createInterface() {

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("HOTEL MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Reservation Management System");
        subtitle.setForeground(new Color(180, 195, 225));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        clockLabel = new JLabel("", SwingConstants.RIGHT);
        clockLabel.setForeground(new Color(200, 215, 240));
        clockLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(clockLabel, BorderLayout.EAST);

        // SIDEBAR
        sidebar = new JPanel(new GridLayout(8, 1, 8, 10));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        String[] menuItems = {
                "Dashboard", "All Rooms", "Available Rooms", "Book a Room",
                "Cancel Booking", "View Bookings", "Saved Bookings", "Exit"
        };

        for (String item : menuItems) {
            JButton button = createSidebarButton(item);
            sidebar.add(button);
            if (item.equals("Dashboard")) activeButton = button;
        }

        // CONTENT
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // STATUS BAR
        statusBar = new JLabel(" Ready");
        statusBar.setOpaque(true);
        statusBar.setBackground(new Color(230, 235, 245));
        statusBar.setForeground(NAVY);
        statusBar.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(43, 65, 105));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (button != activeButton) button.setBackground(HOVER);
            }
            public void mouseExited(MouseEvent e) {
                if (button != activeButton) button.setBackground(new Color(43, 65, 105));
            }
        });

        button.addActionListener(e -> {
            setActive(button);
            handleMenu(text);
        });

        return button;
    }

    private void setActive(JButton button) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(43, 65, 105));
        }
        activeButton = button;
        if (button != null) button.setBackground(BLUE);
    }

    private void setStatus(String msg) {
        statusBar.setText(" " + msg);
    }

    private void handleMenu(String item) {
        currentPage = item;
        switch (item) {
            case "Dashboard": showDashboard(); break;
            case "All Rooms": showRooms(false); break;
            case "Available Rooms": showRooms(true); break;
            case "Book a Room": showBookingForm(); break;
            case "Cancel Booking": cancelBooking(); break;
            case "View Bookings": showBookings(); break;
            case "Saved Bookings": showSavedBookings(); break;
            case "Exit":
                int c = JOptionPane.showConfirmDialog(this, "Save and exit?", "Exit", JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) saveData();
                dispose();
                break;
        }
    }

    private JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 26));
        label.setForeground(NAVY);
        return label;
    }

    // ================= DASHBOARD =================
    private void showDashboard() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(20, 25));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headingPanel.setOpaque(false);
        headingPanel.add(createHeading("Dashboard"));

        JLabel subtitle = new JLabel("Welcome! Here is your hotel overview.");
        subtitle.setForeground(Color.GRAY);
        headingPanel.add(subtitle);

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(700, 140));

        totalRoomsLabel = new JLabel();
        availableRoomsLabel = new JLabel();
        bookingsLabel = new JLabel();

        JPanel totalCard = createCard("TOTAL ROOMS", totalRoomsLabel, BLUE);
        JPanel availCard = createCard("AVAILABLE ROOMS", availableRoomsLabel, GREEN);
        JPanel bookCard = createCard("CONFIRMED BOOKINGS", bookingsLabel, NAVY);

        totalCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        availCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bookCard.setCursor(new Cursor(Cursor.HAND_CURSOR));

        totalCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { setActive(findSidebarBtn("All Rooms")); showRooms(false); }
        });
        availCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { setActive(findSidebarBtn("Available Rooms")); showRooms(true); }
        });
        bookCard.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { setActive(findSidebarBtn("View Bookings")); showBookings(); }
        });

        cards.add(totalCard);
        cards.add(availCard);
        cards.add(bookCard);

        // Quick Actions panel
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actions.setOpaque(false);

        JButton bookBtn = makeActionButton("+ New Booking", GREEN);
        bookBtn.addActionListener(e -> { setActive(findSidebarBtn("Book a Room")); showBookingForm(); });

        JButton refreshBtn = makeActionButton("⟳ Refresh Stats", BLUE);
        refreshBtn.addActionListener(e -> { refreshDashboard(); setStatus("Dashboard refreshed"); });

        actions.add(bookBtn);
        actions.add(refreshBtn);

        // Welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout(10, 15));
        welcomePanel.setBackground(Color.WHITE);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel welcome = new JLabel("Welcome to Our Hotel!", SwingConstants.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 26));
        welcome.setForeground(NAVY);

        JLabel message = new JLabel(
                "<html><center>Manage rooms and reservations easily.<br>Use the sidebar or the quick actions above.</center></html>",
                SwingConstants.CENTER);
        message.setFont(new Font("Arial", Font.PLAIN, 15));
        message.setForeground(Color.GRAY);

        welcomePanel.add(welcome, BorderLayout.NORTH);
        welcomePanel.add(message, BorderLayout.CENTER);
        welcomePanel.add(actions, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(15, 20));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(welcomePanel, BorderLayout.CENTER);

        contentPanel.add(headingPanel, BorderLayout.NORTH);
        contentPanel.add(center, BorderLayout.CENTER);

        refreshDashboard();
        refreshPage();
        setStatus("Dashboard loaded");
    }

    private JButton findSidebarBtn(String text) {
        for (Component c : sidebar.getComponents()) {
            if (c instanceof JButton && ((JButton) c).getText().equals(text)) return (JButton) c;
        }
        return null;
    }

    private JButton makeActionButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(160, 38));
        return b;
    }

    private JPanel createCard(String title, JLabel number, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.BOLD, 13));
        name.setForeground(Color.GRAY);

        number.setFont(new Font("Arial", Font.BOLD, 34));
        number.setForeground(color);

        card.add(name);
        card.add(number);
        return card;
    }

    private int countAvailable() {
        int c = 0;
        for (Room r : rooms) if (r.isAvailable()) c++;
        return c;
    }

    private int countConfirmed() {
        int c = 0;
        for (Reservation b : bookings) if (b.isConfirmed()) c++;
        return c;
    }

    private void refreshDashboard() {
        if (totalRoomsLabel != null) {
            totalRoomsLabel.setText(String.valueOf(rooms.size()));
            availableRoomsLabel.setText(String.valueOf(countAvailable()));
            bookingsLabel.setText(String.valueOf(countConfirmed()));
        }
    }

    // ================= ROOMS =================
    private void showRooms(boolean availableOnly) {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(15, 20));

        JLabel heading = createHeading(availableOnly ? "Available Rooms" : "All Hotel Rooms");

        String[] columns = {"Room #", "Type", "Price / Night", "Status", "Action"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Room room : rooms) {
            if (availableOnly && !room.isAvailable()) continue;
            model.addRow(new Object[]{
                    room.getRoomNumber(),
                    room.getRoomType(),
                    "Rs. " + room.getPrice(),
                    room.isAvailable() ? "Available" : "Booked",
                    room.isAvailable() ? "Book Now" : "—"
            });
        }

        JTable table = createTable(model);

        // Status renderer with colors
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                String val = v == null ? "" : v.toString();
                if (val.equals("Available")) setForeground(GREEN);
                else setForeground(RED);
                return comp;
            }
        });

        // Action button column
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground(BLUE);
                return comp;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) return;
                int roomNum = (int) model.getValueAt(row, 0);
                Room room = findRoom(roomNum);
                if (room != null) {
                    String status = (String) model.getValueAt(row, 3);
                    if (status.equals("Available")) {
                        setActive(findSidebarBtn("Book a Room"));
                        showBookingForm(roomNum);
                    } else {
                        JOptionPane.showMessageDialog(HotelGUI.this,
                                "Room " + roomNum + " is currently booked.",
                                "Room Booked", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        });

        JLabel countLabel = new JLabel("Rooms displayed: " + model.getRowCount());
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));
        countLabel.setForeground(BLUE);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(countLabel);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        contentPanel.add(bottom, BorderLayout.SOUTH);

        refreshPage();
        setStatus("Showing " + model.getRowCount() + " room(s)");
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setGridColor(new Color(225, 230, 240));
        table.setSelectionBackground(new Color(220, 235, 255));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        return table;
    }

    // ================= BOOKING FORM =================
    private void showBookingForm() { showBookingForm(null); }

    private void showBookingForm(Integer preselectRoom) {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(15, 15));

        JLabel heading = createHeading("Book a Hotel Room");

        JPanel form = new JPanel(new GridLayout(7, 2, 12, 15));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
        JComboBox<String> roomBox = new JComboBox<>();

        for (Room room : rooms) {
            if (room.isAvailable()) {
                roomBox.addItem(room.getRoomNumber() + " - " + room.getRoomType() + " - Rs. " + room.getPrice());
            }
        }

        if (preselectRoom != null) {
            for (int i = 0; i < roomBox.getItemCount(); i++) {
                if (roomBox.getItemAt(i).startsWith(preselectRoom + " ")) {
                    roomBox.setSelectedIndex(i);
                    break;
                }
            }
        }

        JLabel amountLabel = new JLabel("Select a room");
        amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        amountLabel.setForeground(GREEN);

        Runnable updateAmount = () -> {
            String selected = (String) roomBox.getSelectedItem();
            if (selected == null) { amountLabel.setText("No rooms available"); amountLabel.setForeground(RED); return; }
            int roomNumber = Integer.parseInt(selected.split(" - ")[0]);
            Room room = findRoom(roomNumber);
            if (room != null) {
                double total = room.getPrice() * (int) nightsSpinner.getValue();
                amountLabel.setText("Rs. " + total);
                amountLabel.setForeground(GREEN);
            }
        };

        roomBox.addActionListener(e -> updateAmount.run());
        nightsSpinner.addChangeListener(e -> updateAmount.run());

        addFormRow(form, "Customer Name:", nameField);
        addFormRow(form, "Phone Number (10 digits):", phoneField);
        addFormRow(form, "Select Room:", roomBox);
        addFormRow(form, "Check-in Date (YYYY-MM-DD):", dateField);
        addFormRow(form, "Number of Nights:", nightsSpinner);
        addFormRow(form, "Total Amount:", amountLabel);

        JButton confirmButton = new JButton("CONFIRM BOOKING");
        confirmButton.setBackground(GREEN);
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFont(new Font("Arial", Font.BOLD, 14));
        confirmButton.setFocusPainted(false);
        confirmButton.setBorderPainted(false);
        confirmButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        confirmButton.setPreferredSize(new Dimension(200, 42));

        confirmButton.addActionListener(e -> {
            try {
                String customerName = nameField.getText().trim();
                String phone = phoneField.getText().trim();

                if (customerName.isEmpty()) throw new IllegalArgumentException("Enter customer name.");
                if (!phone.matches("\\d{10}")) throw new IllegalArgumentException("Enter a valid 10-digit phone number.");
                if (roomBox.getSelectedItem() == null) throw new IllegalArgumentException("No rooms available.");

                LocalDate date = LocalDate.parse(dateField.getText().trim());
                if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Check-in date cannot be in the past.");

                int roomNumber = Integer.parseInt(roomBox.getSelectedItem().toString().split(" - ")[0]);
                Room room = findRoom(roomNumber);
                if (room == null || !room.isAvailable()) throw new IllegalArgumentException("Room is not available.");

                int nights = (int) nightsSpinner.getValue();
                Reservation reservation = new Reservation(customerName, phone, room, date, nights);

                int payment = JOptionPane.showConfirmDialog(this,
                        "Customer: " + customerName + "\nRoom: " + roomNumber +
                                "\nNights: " + nights + "\nTotal: Rs. " + reservation.getTotalAmount() +
                                "\n\nConfirm payment?",
                        "Payment Confirmation", JOptionPane.YES_NO_OPTION);

                if (payment != JOptionPane.YES_OPTION) {
                    setStatus("Booking cancelled by user");
                    return;
                }

                reservation.confirmBooking();
                room.setAvailable(false);
                bookings.add(reservation);
                saveData();

                JOptionPane.showMessageDialog(this,
                        "BOOKING SUCCESSFUL!\n\nBooking ID: " + reservation.getBookingId() +
                                "\nCustomer: " + customerName + "\nRoom: " + roomNumber +
                                "\nTotal Amount: Rs. " + reservation.getTotalAmount(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                setStatus("Booking " + reservation.getBookingId() + " confirmed");
                showDashboard();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(150, 150, 160));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.addActionListener(e -> showBookingForm(preselectRoom));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setOpaque(false);
        buttonPanel.add(confirmButton);
        buttonPanel.add(clearBtn);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(form, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        updateAmount.run();
        refreshPage();
        setStatus("Booking form ready");
    }

    private void addFormRow(JPanel panel, String label, Component field) {
        JLabel text = new JLabel(label);
        text.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(text);
        panel.add(field);
    }

    private Room findRoom(int roomNumber) {
        for (Room room : rooms) if (room.getRoomNumber() == roomNumber) return room;
        return null;
    }

    // ================= BOOKINGS VIEW =================
    private void showBookings() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(15, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(createHeading("Booking Records"), BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        JTextField search = new JTextField(18);
        search.putClientProperty("JTextField.placeholderText", "Search by ID or name...");
        JButton clearSearch = new JButton("Clear");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(search);
        searchPanel.add(clearSearch);
        top.add(searchPanel, BorderLayout.EAST);

        String[] columns = {"Booking ID", "Customer", "Room", "Check-in", "Nights", "Amount", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        Runnable refill = () -> {
            model.setRowCount(0);
            String q = search.getText().trim().toLowerCase();
            for (Reservation b : bookings) {
                if (!q.isEmpty() &&
                        !b.getBookingId().toLowerCase().contains(q) &&
                        !b.getCustomerName().toLowerCase().contains(q)) continue;
                model.addRow(new Object[]{
                        b.getBookingId(), b.getCustomerName(), b.getRoom().getRoomNumber(),
                        b.getCheckInDate(), b.getNumberOfNights(),
                        "Rs. " + b.getTotalAmount(),
                        b.isConfirmed() ? "Confirmed" : "Cancelled"
                });
            }
        };
        refill.run();

        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refill.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refill.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refill.run(); }
        });
        clearSearch.addActionListener(e -> { search.setText(""); refill.run(); });

        JTable table = createTable(model);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                setForeground("Confirmed".equals(String.valueOf(v)) ? GREEN : RED);
                return comp;
            }
        });

        // Double-click for details
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String id = (String) model.getValueAt(row, 0);
                        for (Reservation b : bookings) {
                            if (b.getBookingId().equals(id)) { showBookingDetails(b); break; }
                        }
                    }
                }
            }
        });

        JLabel count = new JLabel("Total records: " + bookings.size());
        count.setFont(new Font("Arial", Font.BOLD, 14));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(count);

        contentPanel.add(top, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        contentPanel.add(bottom, BorderLayout.SOUTH);

        refreshPage();
        setStatus("Double-click any row for full details");
    }

    private void showBookingDetails(Reservation b) {
        String details =
                "Booking ID:   " + b.getBookingId() + "\n" +
                        "Customer:     " + b.getCustomerName() + "\n" +
                        "Phone:        " + b.getPhoneNumber() + "\n" +
                        "Room:         " + b.getRoom().getRoomNumber() + " (" + b.getRoom().getRoomType() + ")\n" +
                        "Check-in:     " + b.getCheckInDate() + "\n" +
                        "Nights:       " + b.getNumberOfNights() + "\n" +
                        "Total Amount: Rs. " + b.getTotalAmount() + "\n" +
                        "Status:       " + (b.isConfirmed() ? "Confirmed" : "Cancelled");
        JOptionPane.showMessageDialog(this, details, "Booking Details", JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= CANCEL =================
    private void cancelBooking() {
        String id = JOptionPane.showInputDialog(this, "Enter Booking ID to cancel:");
        if (id == null || id.trim().isEmpty()) return;

        for (Reservation booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(id.trim()) && booking.isConfirmed()) {
                int choice = JOptionPane.showConfirmDialog(this,
                        "Customer: " + booking.getCustomerName() +
                                "\nRoom: " + booking.getRoom().getRoomNumber() +
                                "\n\nCancel this booking?",
                        "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    booking.cancelBooking();
                    saveData();
                    JOptionPane.showMessageDialog(this, "Booking Cancelled Successfully!");
                    setStatus("Booking " + booking.getBookingId() + " cancelled");
                    showDashboard();
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Booking ID not found or already cancelled.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= SAVED =================
    private void showSavedBookings() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(15, 15));
        JLabel heading = createHeading("Saved Booking Details");

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setMargin(new Insets(15, 15, 15, 15));

        File file = new File("bookings.txt");
        if (!file.exists()) {
            area.setText("No saved bookings found.");
        } else {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) area.append(line + "\n");
            } catch (IOException e) {
                area.setText("Error reading: " + e.getMessage());
            }
        }

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> showSavedBookings());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        bottom.add(refresh);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(area), BorderLayout.CENTER);
        contentPanel.add(bottom, BorderLayout.SOUTH);

        refreshPage();
        setStatus("Saved data loaded from bookings.txt");
    }

    private void saveData() {
        FileManager.saveBookings(bookings);
        setStatus("Data saved at " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void refreshPage() {
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(HotelGUI::new);
    }
}