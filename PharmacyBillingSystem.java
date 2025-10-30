// PharmacyBillingSystem.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

public class PharmacyBillingSystem extends JFrame implements ActionListener {
    // UI components
    private JComboBox<String> medComboBox;
    private JTextField qtyField, priceField;
    private JTextField customerNameField, customerPhoneField, gstField, discountField;
    private JTextArea billArea;
    private JButton addButton, totalButton, clearButton, saveButton, exitButton;
    private JButton reportButton, weeklyChartButton;
    private JTextField reportDateField, weekStartField;

    // logic
    private final MedicineDatabase medDB;
    private final String billNo;
    private final String billsDir = "bills";
    private final String salesDir = "sales";
    private double subtotal = 0.0;
    private final StringBuilder billItems = new StringBuilder();
    private double dayTotalSales = 0.0;

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DecimalFormat df = new DecimalFormat("0.00");

    public PharmacyBillingSystem() {
        medDB = new MedicineDatabase();
        billNo = "BILL-" + (1000 + new Random().nextInt(9000));
        setupUI();
        ensureFolders();
        loadTodaySales();
    }

    private void ensureFolders() {
        try {
            Files.createDirectories(Paths.get(billsDir));
            Files.createDirectories(Paths.get(salesDir));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error creating folders: " + e.getMessage());
        }
    }

    private void loadTodaySales() {
        LocalDate today = LocalDate.now();
        double total = 0.0;
        Path salesFile = Paths.get(salesDir, "sales_" + dtf.format(today) + ".txt");
        if (Files.exists(salesFile)) {
            try (BufferedReader br = Files.newBufferedReader(salesFile)) {
                String line;
                while ((line = br.readLine()) != null) {
                    // expected line format: billNo|date|amount
                    String[] parts = line.split("\\|");
                    if (parts.length >= 3) {
                        try {
                            double amt = Double.parseDouble(parts[2]);
                            total += amt;
                        } catch (NumberFormatException ignore) {}
                    }
                }
            } catch (IOException ex) {
                // ignore
            }
        }
        dayTotalSales = total;
    }

    private void setupUI() {
        setTitle("Pharmacy Billing System (Full)");
        setSize(920, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel title = new JLabel("Pharmacy Billing System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setBounds(220, 10, 480, 40);
        add(title);

        // Customer panel
        JPanel custPanel = new JPanel(null);
        custPanel.setBorder(BorderFactory.createTitledBorder("Customer Details"));
        custPanel.setBounds(20, 60, 860, 80);
        add(custPanel);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(10, 20, 60, 25);
        custPanel.add(nameLabel);

        customerNameField = new JTextField();
        customerNameField.setBounds(70, 20, 200, 25);
        custPanel.add(customerNameField);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(290, 20, 50, 25);
        custPanel.add(phoneLabel);

        customerPhoneField = new JTextField();
        customerPhoneField.setBounds(340, 20, 160, 25);
        custPanel.add(customerPhoneField);

        JLabel billLabel = new JLabel("Bill No:");
        billLabel.setBounds(520, 20, 60, 25);
        custPanel.add(billLabel);

        JLabel billValue = new JLabel(billNo);
        billValue.setBounds(580, 20, 160, 25);
        billValue.setFont(new Font("Monospaced", Font.BOLD, 14));
        custPanel.add(billValue);

        JLabel daySalesLabel = new JLabel("Today's Sales:");
        daySalesLabel.setBounds(520, 45, 100, 25);
        custPanel.add(daySalesLabel);

        JLabel daySalesVal = new JLabel("₹ " + df.format(dayTotalSales));
        daySalesVal.setBounds(630, 45, 120, 25);
        daySalesVal.setFont(new Font("Monospaced", Font.BOLD, 14));
        custPanel.add(daySalesVal);

        // Medicine panel
        JPanel medPanel = new JPanel(null);
        medPanel.setBorder(BorderFactory.createTitledBorder("Medicine (select or type)"));
        medPanel.setBounds(20, 150, 860, 120);
        add(medPanel);

        medComboBox = new JComboBox<>(medDB.getAllMedicineNames().toArray(new String[0]));
        medComboBox.setEditable(true);
        medComboBox.setBounds(20, 30, 260, 30);
        medPanel.add(medComboBox);

        JLabel qtyLabel = new JLabel("Qty:");
        qtyLabel.setBounds(300, 30, 40, 25);
        medPanel.add(qtyLabel);

        qtyField = new JTextField();
        qtyField.setBounds(340, 30, 80, 25);
        medPanel.add(qtyField);

        JLabel priceLabel = new JLabel("Price/unit:");
        priceLabel.setBounds(440, 30, 70, 25);
        medPanel.add(priceLabel);

        priceField = new JTextField();
        priceField.setBounds(510, 30, 100, 25);
        medPanel.add(priceField);

        // Auto-fill price on selection
        medComboBox.addActionListener(ev -> {
            String med = (String) medComboBox.getSelectedItem();
            Medicine m = medDB.getMedicine(med);
            if (m != null) priceField.setText(df.format(m.getPrice()));
            else priceField.setText("");
        });

        JLabel gstLabel = new JLabel("GST %:");
        gstLabel.setBounds(20, 70, 50, 25);
        medPanel.add(gstLabel);

        gstField = new JTextField("5");
        gstField.setBounds(70, 70, 60, 25);
        medPanel.add(gstField);

        JLabel discLabel = new JLabel("Discount %:");
        discLabel.setBounds(150, 70, 80, 25);
        medPanel.add(discLabel);

        discountField = new JTextField("0");
        discountField.setBounds(235, 70, 60, 25);
        medPanel.add(discountField);

        addButton = new JButton("Add Item");
        addButton.setBounds(320, 70, 110, 25);
        addButton.addActionListener(this);
        medPanel.add(addButton);

        totalButton = new JButton("Calculate Total");
        totalButton.setBounds(440, 70, 150, 25);
        totalButton.addActionListener(this);
        medPanel.add(totalButton);

        clearButton = new JButton("New Bill (Clear)");
        clearButton.setBounds(610, 70, 150, 25);
        clearButton.addActionListener(this);
        medPanel.add(clearButton);

        saveButton = new JButton("Save & Finalize Bill");
        saveButton.setBounds(770, 70, 170, 25);
        saveButton.addActionListener(this);
        medPanel.add(saveButton);

        // Bill area
        billArea = new JTextArea();
        billArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane sp = new JScrollPane(billArea);
        sp.setBounds(20, 280, 860, 240);
        add(sp);

        // Reports panel
        JPanel repPanel = new JPanel(null);
        repPanel.setBorder(BorderFactory.createTitledBorder("Reports & Charts"));
        repPanel.setBounds(20, 530, 860, 120);
        add(repPanel);

        JLabel repDateLabel = new JLabel("Enter date (yyyy-MM-dd):");
        repDateLabel.setBounds(10, 25, 160, 25);
        repPanel.add(repDateLabel);

        reportDateField = new JTextField(LocalDate.now().toString());
        reportDateField.setBounds(170, 25, 130, 25);
        repPanel.add(reportDateField);

        reportButton = new JButton("Generate Daily Report");
        reportButton.setBounds(320, 25, 200, 25);
        reportButton.addActionListener(this);
        repPanel.add(reportButton);

        JLabel weekLabel = new JLabel("Week start date (yyyy-MM-dd):");
        weekLabel.setBounds(10, 60, 180, 25);
        repPanel.add(weekLabel);

        weekStartField = new JTextField(LocalDate.now().toString());
        weekStartField.setBounds(200, 60, 100, 25);
        repPanel.add(weekStartField);

        weeklyChartButton = new JButton("Generate Weekly Sales Chart");
        weeklyChartButton.setBounds(320, 60, 240, 25);
        weeklyChartButton.addActionListener(this);
        repPanel.add(weeklyChartButton);

        exitButton = new JButton("Exit");
        exitButton.setBounds(780, 20, 70, 30);
        exitButton.addActionListener(e -> {
            int opt = JOptionPane.showConfirmDialog(this, "Exit application?", "Exit", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) System.exit(0);
        });
        repPanel.add(exitButton);

        printHeader();
    }

    private void printHeader() {
        billArea.setText("");
        billArea.append("=========== Pharmacy Bill ===========\n");
        billArea.append("Bill No: " + billNo + "\n");
        billArea.append("Date: " + LocalDate.now().format(dtf) + "\n");
        billArea.append("Customer: " + (customerNameField.getText().isEmpty() ? "-" : customerNameField.getText()) + "\n");
        billArea.append("Phone: " + (customerPhoneField.getText().isEmpty() ? "-" : customerPhoneField.getText()) + "\n");
        billArea.append("-------------------------------------\n");
        billArea.append(String.format("%-25s %5s %10s %10s\n", "Medicine", "Qty", "Price", "Amount"));
        billArea.append("-------------------------------------\n");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == addButton) handleAddItem();
        else if (src == totalButton) handleCalculateTotal();
        else if (src == clearButton) handleClearAll();
        else if (src == saveButton) handleSaveBill();
        else if (src == reportButton) handleDailyReport();
        else if (src == weeklyChartButton) handleWeeklyChart();
    }

    private void handleAddItem() {
        try {
            String medName = ((String) medComboBox.getSelectedItem()).trim();
            if (medName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter/select medicine name.");
                return;
            }
            int qty = Integer.parseInt(qtyField.getText().trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be > 0");
                return;
            }
            double price = Double.parseDouble(priceField.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Invalid price");
                return;
            }

            // Check stock if medicine exists in DB
            Medicine m = medDB.getMedicine(medName);
            if (m != null) {
                if (m.getQuantity() < qty) {
                    JOptionPane.showMessageDialog(this, "Insufficient stock for " + medName + ". Available: " + m.getQuantity());
                    return;
                }
            } else {
                // new medicine typed by user => add to DB with 0 existing stock (or you can decide initial qty)
                int option = JOptionPane.showConfirmDialog(this, medName + " not found in DB. Add it to DB with unlimited stock?", "New Medicine", JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    medDB.addMedicine(new Medicine(medName, price, Integer.MAX_VALUE)); // treat as unlimited stock
                } else {
                    return;
                }
            }

            double amount = qty * price;
            billItems.append(String.format("%-25s %5d %10.2f %10.2f\n", medName, qty, price, amount));
            subtotal += amount;

            printHeader();
            billArea.append(billItems.toString());

            // reduce stock if medicine present and not unlimited sentinel
            Medicine present = medDB.getMedicine(medName);
            if (present != null && present.getQuantity() != Integer.MAX_VALUE) {
                present.reduceStock(qty);
            }

            // clear inputs
            qtyField.setText("");
            priceField.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numeric quantity and price.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding item: " + ex.getMessage());
        }
    }

    private void handleCalculateTotal() {
        try {
            double gst = Double.parseDouble(gstField.getText().trim());
            double discount = Double.parseDouble(discountField.getText().trim());

            double gstAmt = subtotal * gst / 100.0;
            double discAmt = subtotal * discount / 100.0;
            double grandTotal = subtotal + gstAmt - discAmt;

            billArea.append("-------------------------------------\n");
            billArea.append(String.format("%-25s %26s %10.2f\n", "Subtotal:", "", subtotal));
            billArea.append(String.format("%-25s %26s %10.2f\n", "GST (" + gst + "%):", "", gstAmt));
            billArea.append(String.format("%-25s %26s %10.2f\n", "Discount (" + discount + "%):", "", discAmt));
            billArea.append("-------------------------------------\n");
            billArea.append(String.format("%-25s %26s %10.2f\n", "Grand Total:", "", grandTotal));
            billArea.append("=====================================\n");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid GST and Discount values.");
        }
    }

    private void handleClearAll() {
        subtotal = 0.0;
        billItems.setLength(0);
        printHeader();
        qtyField.setText("");
        priceField.setText("");
        gstField.setText("5");
        discountField.setText("0");
        customerNameField.setText("");
        customerPhoneField.setText("");
    }

    private void handleSaveBill() {
        try {
            // Ensure totals are included
            handleCalculateTotal();

            String billText = billArea.getText();
            if (billText == null || billText.trim().length() == 0) {
                JOptionPane.showMessageDialog(this, "Nothing to save.");
                return;
            }

            // get grand total from last lines
            double grandTotal = extractGrandTotalFromBill(billText);

            // save bill file
            Path billFile = Paths.get(billsDir, billNo + ".txt");
            try (BufferedWriter bw = Files.newBufferedWriter(billFile)) {
                bw.write(billText);
            }

            // append to today's sales file
            String today = LocalDate.now().format(dtf);
            Path salesFile = Paths.get(salesDir, "sales_" + today + ".txt");
            String salesLine = billNo + "|" + today + "|" + df.format(grandTotal);
            try (BufferedWriter bw = Files.newBufferedWriter(salesFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                bw.write(salesLine);
                bw.newLine();
            }

            dayTotalSales += grandTotal; // update in-memory today's sales
            JOptionPane.showMessageDialog(this, "Bill saved: " + billFile.toString() + "\nGrand Total: ₹ " + df.format(grandTotal));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving bill: " + ex.getMessage());
        }
    }

    private double extractGrandTotalFromBill(String billText) {
        // try to parse last occurrence of "Grand Total" line
        String[] lines = billText.split("\\r?\\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String ln = lines[i].toLowerCase();
            if (ln.contains("grand total") || ln.contains("grand total:")) {
                // extract numeric part
                String[] parts = lines[i].replaceAll("[^0-9.\\-]", " ").trim().split("\\s+");
                for (int j = parts.length - 1; j >= 0; j--) {
                    try {
                        return Double.parseDouble(parts[j]);
                    } catch (NumberFormatException ignore) {}
                }
            }
        }
        // fallback: return subtotal
        return subtotal;
    }

    private void handleDailyReport() {
        String dateText = reportDateField.getText().trim();
        try {
            LocalDate.parse(dateText, dtf);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid date in yyyy-MM-dd format.");
            return;
        }

        Path salesFile = Paths.get(salesDir, "sales_" + dateText + ".txt");
        if (!Files.exists(salesFile)) {
            JOptionPane.showMessageDialog(this, "No sales recorded for " + dateText);
            return;
        }

        StringBuilder report = new StringBuilder();
        report.append("Daily Sales Report for ").append(dateText).append("\n");
        report.append("----------------------------------------\n");
        double dayTotal = 0.0;
        try (BufferedReader br = Files.newBufferedReader(salesFile)) {
            String line;
            while ((line = br.readLine()) != null) {
                // billNo|date|amount
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    report.append(String.format("Bill: %-12s Amount: ₹ %8s\n", parts[0], parts[2]));
                    try { dayTotal += Double.parseDouble(parts[2]); } catch (NumberFormatException ignore) {}
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading sales file: " + ex.getMessage());
            return;
        }
        report.append("----------------------------------------\n");
        report.append("Total Sales: ₹ " + df.format(dayTotal) + "\n");

        // show in dialog with option to export
        JTextArea ta = new JTextArea(report.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        int opt = JOptionPane.showOptionDialog(this, new JScrollPane(ta), "Daily Report",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new String[]{"OK", "Export as .txt"}, "OK");
        if (opt == 1) {
            // export
            Path out = Paths.get("reports", "report_" + dateText + ".txt");
            try {
                Files.createDirectories(out.getParent());
                Files.write(out, report.toString().getBytes());
                JOptionPane.showMessageDialog(this, "Report exported to " + out.toString());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error exporting report: " + ex.getMessage());
            }
        }
    }

    private void handleWeeklyChart() {
        String startText = weekStartField.getText().trim();
        LocalDate start;
        try {
            start = LocalDate.parse(startText, dtf);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter valid start date (yyyy-MM-dd).");
            return;
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < 7; i++) {
            LocalDate d = start.plusDays(i);
            double dayTotal = 0.0;
            Path salesFile = Paths.get(salesDir, "sales_" + d.format(dtf) + ".txt");
            if (Files.exists(salesFile)) {
                try (BufferedReader br = Files.newBufferedReader(salesFile)) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split("\\|");
                        if (parts.length >= 3) {
                            try { dayTotal += Double.parseDouble(parts[2]); } catch (NumberFormatException ignore) {}
                        }
                    }
                } catch (IOException ex) {
                    // ignore and treat as zero
                }
            }
            dataset.addValue(dayTotal, "Sales", d.format(dtf));
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Weekly Sales",
                "Date",
                "Sales (₹)",
                dataset
        );

        // small style tweaks
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setDrawBarOutline(false);

        ChartPanel chartPanel = new ChartPanel(chart);
        JFrame chartFrame = new JFrame("Weekly Sales Chart");
        chartFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        chartFrame.setSize(900, 450);
        chartFrame.add(chartPanel);
        chartFrame.setVisible(true);
    }

    public static void main(String[] args) {
        // Ensure JFreeChart classes available
        SwingUtilities.invokeLater(() -> {
            try {
                PharmacyBillingSystem app = new PharmacyBillingSystem();
                app.setVisible(true);
            } catch (NoClassDefFoundError nosuch) {
                JOptionPane.showMessageDialog(null, "JFreeChart library not found on classpath.\nPlease add jfreechart jar to run chart features.");
                System.exit(1);
            }
        });
    }
}
