import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.*;

public class MovieBookingApp extends JFrame {

    JComboBox<String> movieBox;
    JButton[] seats = new JButton[30];
    JLabel totalLabel, seatsLabel;
    JTextField nameField;

    int total = 0;
    int price = 180;

    ArrayList<String> selectedSeats = new ArrayList<>();

    // Colors
    Color AVAILABLE = new Color(0, 180, 0);
    Color HOVER = new Color(0, 220, 0);
    Color SELECTED = new Color(200, 0, 0);

    File folder = new File("data");
    File file = new File("data/bookings.txt");

    public MovieBookingApp() {

        try {
            if (!folder.exists()) folder.mkdir();
            if (!file.exists()) file.createNewFile();
        } catch (Exception e) {}

        setTitle("🎬 Cinema App - Movie Booking");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 15, 15));

        // ================= HEADER (ALL IN ONE) =================
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(10, 10, 10));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        // 🔥 Heading
        JLabel heading = new JLabel();
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);

        // 🔥 Logo
        JLabel logoLabel = new JLabel();
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        File imgFile = new File("logo.png");
        if (imgFile.exists()) {
            ImageIcon icon = new ImageIcon("logo.png");
            Image img = icon.getImage().getScaledInstance(100, 80, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(img));
        } else {
            logoLabel.setText("MOVIE BOOKING");
            logoLabel.setFont(new Font("Arial Black", Font.BOLD, 32));
            logoLabel.setForeground(new Color(229, 9, 20));
        }

        JLabel subLabel = new JLabel("Book Tickets Instantly");
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subLabel.setForeground(Color.GRAY);

        // 🔥 INPUT PANEL (INSIDE HEADER)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        topPanel.setBackground(new Color(20, 20, 20));

        nameField = new JTextField(12);

        String[] movies = {"Avengers","Inception","Interstellar","Joker","RRR","KGF","Pathaan","PK","Kantara"};
        movieBox = new JComboBox<>(movies);

        topPanel.add(label("Name:"));
        topPanel.add(nameField);
        topPanel.add(label("Movie:"));
        topPanel.add(movieBox);

        // ADD ALL TO HEADER
        headerPanel.add(heading);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(logoLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(subLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(topPanel);

        add(headerPanel, BorderLayout.NORTH);

        // ================= SEATS =================
        JPanel grid = new JPanel(new GridLayout(5, 6, 10, 10));
        grid.setBackground(new Color(15, 15, 15));
        grid.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        for (int i = 0; i < 30; i++) {
            seats[i] = new JButton("S" + (i + 1));
            seats[i].setBackground(AVAILABLE);
            seats[i].setForeground(Color.WHITE);
            seats[i].setFocusPainted(false);

            int index = i;

            seats[i].addActionListener(e -> toggleSeat(index));

            seats[i].addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    if (seats[index].getBackground().equals(AVAILABLE))
                        seats[index].setBackground(HOVER);
                }
                public void mouseExited(MouseEvent e) {
                    if (seats[index].getBackground().equals(HOVER))
                        seats[index].setBackground(AVAILABLE);
                }
            });

            grid.add(seats[i]);
        }

        add(grid, BorderLayout.CENTER);

        // ================= RIGHT PANEL =================
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(new Color(25, 25, 25));
        right.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        seatsLabel = new JLabel("Seats: None");
        seatsLabel.setForeground(Color.WHITE);

        totalLabel = new JLabel("Total: ₹0");
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JButton confirm = new JButton("Confirm Booking");
        JButton view = new JButton("View Bookings");

        confirm.setBackground(new Color(0, 150, 136));
        view.setBackground(new Color(63, 81, 181));

        confirm.setForeground(Color.WHITE);
        view.setForeground(Color.WHITE);

        right.add(seatsLabel);
        right.add(Box.createRigidArea(new Dimension(0, 10)));
        right.add(totalLabel);
        right.add(Box.createRigidArea(new Dimension(0, 20)));
        right.add(confirm);
        right.add(Box.createRigidArea(new Dimension(0, 10)));
        right.add(view);

        add(right, BorderLayout.EAST);

        confirm.addActionListener(e -> saveBooking());
        view.addActionListener(e -> viewBookings());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setForeground(Color.WHITE);
        return l;
    }

    void toggleSeat(int i) {
        String seat = "S" + (i + 1);

        if (seats[i].getBackground().equals(SELECTED)) {
            seats[i].setBackground(AVAILABLE);
            selectedSeats.remove(seat);
            total -= price;
        } else {
            seats[i].setBackground(SELECTED);
            selectedSeats.add(seat);
            total += price;
        }

        totalLabel.setText("Total: ₹" + total);
        seatsLabel.setText("Seats: " + selectedSeats);
    }

    void saveBooking() {
        String name = nameField.getText();

        if (name.isEmpty() || selectedSeats.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter name & select seats!");
            return;
        }

        String movie = movieBox.getSelectedItem().toString();
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());

        try (FileWriter fw = new FileWriter(file, true)) {
            fw.write(name + " | " + movie + " | " + selectedSeats + " | ₹" + total + " | " + date + "\n");
        } catch (Exception e) {}

        JOptionPane.showMessageDialog(this, "🎉 Booking Confirmed!");
        reset();
    }

    void viewBookings() {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line, data = "";
            while ((line = br.readLine()) != null) data += line + "\n";

            JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(data)));
        } catch (Exception e) {}
    }

    void reset() {
        for (JButton b : seats) b.setBackground(AVAILABLE);
        selectedSeats.clear();
        total = 0;
        nameField.setText("");
        totalLabel.setText("Total: ₹0");
        seatsLabel.setText("Seats: None");
    }

    public static void main(String[] args) {
        new MovieBookingApp();
    }
}