package com.ips2026.pl11.view.ticket;

import static com.ips2026.pl11.service.email.EmailController.generateTicketCode;
import static com.ips2026.pl11.service.pdf.InvoiceGenerator.buildInvoiceHtml;
import static com.ips2026.pl11.service.pdf.InvoiceGenerator.generateInvoiceWithName;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Window;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

import com.ips2026.pl11.controller.employee.EmployeeController;
import com.ips2026.pl11.controller.ticket.MatchTicketController;
import com.ips2026.pl11.controller.ticket.SpecialMatchTicketController;
import com.ips2026.pl11.data.employee.EmployeeDAO;
import com.ips2026.pl11.data.matches.MatchPriceDAO;
import com.ips2026.pl11.data.ticket.MatchDAO;
import com.ips2026.pl11.model.employee.Employee;
import com.ips2026.pl11.model.ticket.HomeMatch;
import com.ips2026.pl11.model.ticket.SeatStatus;
import com.ips2026.pl11.service.email.EmailController;
import com.ips2026.pl11.service.pdf.InvoiceGenerator.InvoiceData;
import com.ips2026.pl11.service.pdf.InvoiceGenerator.InvoiceLine;
import com.ips2026.pl11.view.common.Branding;

import jakarta.mail.MessagingException;

/**
 * Dialog for purchasing match tickets, supporting standard seat sales as well
 * as US 35777 / US 36757 Special Match season pass member seat verification and
 * payment check-in.
 */
public class SellMatchTicketDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private EmployeeController employeeController = new EmployeeController(new EmployeeDAO());
    private EmailController emailController = new EmailController("smtp.gmail.com", 587, "ipswichmgmt@gmail.com",
        "lndqblaxqraeetjw");
    private String matchDisplayName;

    private final MatchTicketController controller;
    private final SpecialMatchTicketController specialController;
    private final MatchPriceDAO matchPriceDAO;
    private final int matchId;
    private HomeMatch currentMatch;

    // Standard Ticket Purchase UI Controls
    private JComboBox<String> cbGrandstand;
    private JComboBox<String> cbSection;
    private JSpinner spinnerQuantity;
    private StandBoardPanel boardPanel;

    // US 35777 / US 36757 Special Match Check-in Controls
    private JPanel pnlSpecialMemberCheckIn;
    private JTextField txtMemberDni;
    private JButton btnVerifyMember;
    private JButton btnPayMemberSeat;
    private String[] claimedMemberSeat = null;

    private int employeeId;
    private String userEmail = "";

    public SellMatchTicketDialog(Window parent, int matchId, String matchDisplayName, int employeeId) {
        super(parent, "Ticket Sales - " + matchDisplayName, ModalityType.APPLICATION_MODAL);
        this.employeeId = employeeId;
        this.matchId = matchId;
        this.controller = new MatchTicketController();
        this.specialController = new SpecialMatchTicketController();
        this.matchPriceDAO = new MatchPriceDAO();

        this.matchDisplayName = matchDisplayName;

        try {
            MatchDAO matchDAO = new MatchDAO();
            this.currentMatch = matchDAO.getMatchById(matchId);
        } catch (Exception ex) {
            this.currentMatch = null;
        }

        Branding.applyTo(this);
        initUI();
        refreshBoard();
    }

    private void initUI() {
        getContentPane().setLayout(new BorderLayout(15, 15));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // Left Control Panel Container
        JPanel leftFormPanel = new JPanel();
        leftFormPanel.setOpaque(false);
        leftFormPanel.setLayout(new BoxLayout(leftFormPanel, BoxLayout.Y_AXIS));

        // General Ticket Details Card Panel
        JPanel pnlDetails = new JPanel();
        pnlDetails.setOpaque(false);
        pnlDetails.setLayout(new BoxLayout(pnlDetails, BoxLayout.Y_AXIS));
        pnlDetails.setBorder(new RoundedTitledBorder("Ticket Details", 16));

        // Grandstand Selector
        JPanel pnlGrandstand = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlGrandstand.setOpaque(false);
        pnlGrandstand.add(new JLabel("Grandstand:"));
        cbGrandstand = new JComboBox<>(new String[] { "A", "B", "C", "D" });
        cbGrandstand.addActionListener(e -> refreshBoard());
        pnlGrandstand.add(cbGrandstand);
        pnlDetails.add(pnlGrandstand);

        // Section Selector
        JPanel pnlSection = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlSection.setOpaque(false);
        pnlSection.add(new JLabel("Section:       "));
        cbSection = new JComboBox<>(new String[] { "A", "B", "C", "D", "E", "F" });
        cbSection.addActionListener(e -> refreshBoard());
        pnlSection.add(cbSection);
        pnlDetails.add(pnlSection);

        // Quantity Selector
        JPanel pnlQuantity = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlQuantity.setOpaque(false);
        pnlQuantity.add(new JLabel("Quantity:      "));
        spinnerQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 15, 1));
        pnlQuantity.add(spinnerQuantity);
        pnlDetails.add(pnlQuantity);

        leftFormPanel.add(pnlDetails);

        // US 35777 / US 36757: Season Pass Member Check-in Panel (Rendered dynamically
        // for Special Matches only)
        if (currentMatch != null && currentMatch.isSpecialMatch()) {
            pnlSpecialMemberCheckIn = createSpecialMatchMemberPanel();
            leftFormPanel.add(pnlSpecialMemberCheckIn);
        }

        getContentPane().add(leftFormPanel, BorderLayout.WEST);

        // Center Panel: Visual Stadium Board
        boardPanel = new StandBoardPanel();
        getContentPane().add(boardPanel, BorderLayout.CENTER);

        // Footer Actions Bar
        JPanel bottomActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottomActionPanel.setOpaque(false);

        JButton btnBuy = new JButton("Buy General Tickets");
        btnBuy.setBackground(Branding.NAVY);
        btnBuy.setForeground(Branding.WHITE);
        btnBuy.addActionListener(e -> processGeneralPurchase());
        bottomActionPanel.add(btnBuy);

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());
        bottomActionPanel.add(btnClose);

        getContentPane().add(bottomActionPanel, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(1000, 560));
        pack();
        setLocationRelativeTo(getParent());
    }

    private JPanel createSpecialMatchMemberPanel() {
        JPanel pn = new JPanel();
        pn.setOpaque(false);
        pn.setLayout(new BoxLayout(pn, BoxLayout.Y_AXIS));
        pn.setBorder(new RoundedTitledBorder("US 35777: Season Pass Member Check-in", 16));

        JPanel pnlDni = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlDni.setOpaque(false);
        pnlDni.add(new JLabel("Member DNI:"));
        txtMemberDni = new JTextField(10);
        pnlDni.add(txtMemberDni);
        pn.add(pnlDni);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlBtns.setOpaque(false);

        btnVerifyMember = new JButton("Verify Seat");
        btnPayMemberSeat = new JButton("Pay & Lock Seat (€30)");
        btnPayMemberSeat.setEnabled(false);

        btnVerifyMember.addActionListener(e -> handleVerifyMemberSeat());
        btnPayMemberSeat.addActionListener(e -> handlePayMemberSeat());

        pnlBtns.add(btnVerifyMember);
        pnlBtns.add(btnPayMemberSeat);
        pn.add(pnlBtns);

        return pn;
    }

    private void handleVerifyMemberSeat() {
        String dni = txtMemberDni.getText().trim();
        if (dni.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Season Pass Member DNI.", "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            claimedMemberSeat = specialController.verifyAndClaimMemberSeat(matchId, dni);
            cbGrandstand.setSelectedItem(claimedMemberSeat[0]);
            cbSection.setSelectedItem(claimedMemberSeat[1]);

            JOptionPane.showMessageDialog(this,
                "Regular seat identified!\n" + "Grandstand: " + claimedMemberSeat[0] + ", Section: "
                    + claimedMemberSeat[1] + "\nRow: " + claimedMemberSeat[2] + ", Seat: " + claimedMemberSeat[3]
                    + "\n\nClick 'Pay & Lock Seat' before the cutoff date to confirm your reservation.",
                "Member Verified", JOptionPane.INFORMATION_MESSAGE);

            btnPayMemberSeat.setEnabled(true);
            refreshBoard();

        } catch (Exception ex) {
            btnPayMemberSeat.setEnabled(false);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Special Match Verification Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePayMemberSeat() {
        if (claimedMemberSeat == null) {
            return;
        }

        try {
            String grandstand = claimedMemberSeat[0];
            String section = claimedMemberSeat[1];
            int row = Integer.parseInt(claimedMemberSeat[2]);
            int seat = Integer.parseInt(claimedMemberSeat[3]);

            double currentPrice = matchPriceDAO.getPriceForMatch(matchId, grandstand, section);
            boolean success = specialController.confirmMemberSpecialTicket(matchId, grandstand, section, row, seat,
                currentPrice);
            if (success) {
                JOptionPane.showMessageDialog(this, "Payment successful! Your regular seat (Row " + row + ", Seat "
                    + seat + ") is secured for this special match.", "Ticket Secured", JOptionPane.INFORMATION_MESSAGE);

                btnPayMemberSeat.setEnabled(false);
                txtMemberDni.setText("");
                claimedMemberSeat = null;
                refreshBoard();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Payment failed: " + ex.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Refreshes the visual seating board by fetching the SeatStatus matrix (US
     * 36757). Differentiates between Green (Available), Yellow/Orange (Member
     * Reserved in Special Match), and Red (Occupied).
     */
    private void refreshBoard() {
        String grandstand = (String) cbGrandstand.getSelectedItem();
        String section = (String) cbSection.getSelectedItem();

        if (grandstand == null || section == null) {
            return;
        }

        try {
            // Retrieves the 10x15 SeatStatus enum matrix from the controller
            SeatStatus[][] statusMatrix = controller.getSeatMatrix(matchId, grandstand, section);
            boardPanel.updateBoard(statusMatrix);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading seat map: " + e.getMessage(), "Database Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void processGeneralPurchase() {
        String grandstand = (String) cbGrandstand.getSelectedItem();
        String section = (String) cbSection.getSelectedItem();
        int quantity = (Integer) spinnerQuantity.getValue();

        try {
            double currentPrice = matchPriceDAO.getPriceForMatch(matchId, grandstand, section);
            var assignedSeats = controller.sellTickets(matchId, grandstand, section, quantity, currentPrice);

            StringBuilder seatsMsg = new StringBuilder("Tickets booked successfully in Grandstand ").append(grandstand)
                .append(", Section ").append(section).append(":\n");

            List<String> seatLines = new ArrayList<>();
            for (int[] seat : assignedSeats) {
                int row = seat[0];
                int col = seat[1];
                seatLines.add("Row " + row + ", Seat " + col);
                seatsMsg.append("• Row ").append(row).append(", Seat ").append(col).append("\n");
            }

            boolean wantsInvoice = askForInvoice();
            if (!wantsInvoice) {
                askForEmail();
                if (userEmail == null || userEmail.isEmpty()) {
                    return;
                }
                sendReceipt(seatsMsg, quantity, currentPrice, grandstand, section, seatLines);
            } else {
                String[] customerDetails = askForCustomerDetails();
                if (customerDetails == null) {
                    return;
                }
                sendReceipt(seatsMsg, quantity, currentPrice, grandstand, section, seatLines);
                sendInvoice(seatLines, quantity, currentPrice, grandstand, section, customerDetails);
            }

            refreshBoard();

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No Contiguous Seats", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendInvoice(List<String> seatLines, int quantity, double currentPrice, String grandstand,
        String section, String[] customerDetails) {
        try {
            String[] employeeData = getEmployeeDetails();
            BigDecimal ticketPrice = BigDecimal.valueOf(currentPrice).setScale(2, RoundingMode.HALF_UP);

            List<InvoiceLine> lines = new ArrayList<>();
            for (String seat : seatLines) {
                lines.add(new InvoiceLine(1,
                    matchDisplayName + "\n G.S " + grandstand + ", Sec. " + section + ", " + seat, ticketPrice));
            }

            InvoiceData data = new InvoiceData(customerDetails[0], customerDetails[1], userEmail, employeeData[0],
                employeeData[1], "Ticket sale", "ipswichmgmt@gmail.com", LocalDateTime.now(), generateTicketCode("TCK"),
                lines);

            String html = buildInvoiceHtml(data);
            String fileName = "invoice_" + data.code() + ".pdf";
            

            generateInvoiceWithName("invoices_log", html, fileName);
            emailController.sendInvoiceByEmail(data.customerEmail(), html, fileName);

            
            JOptionPane.showMessageDialog(this, "Invoice sent to " + data.customerEmail(), "Invoice sent",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Invoice generation failed: " + e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Employee data retrieval failed: " + e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (MessagingException e) {
            JOptionPane.showMessageDialog(this, "Invoice email sending failed: " + e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
        }

    }

    private String[] getEmployeeDetails() throws SQLException {
        Optional<Employee> employeeOpt = employeeController.getEmployeeById(employeeId);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            return new String[] { employee.getFirstName() + " " + employee.getLastName(), employee.getNationalId() };
        } else {
            throw new SQLException("Employee not found for ID: " + employeeId);
        }
    }

    private String[] askForCustomerDetails() {
        while (true) {
            JTextField txtName = new JTextField(25);
            JTextField txtDni = new JTextField(25);
            JTextField txtEmail = new JTextField(25);

            int result = JOptionPane.showConfirmDialog(this,
                new Object[] { "Customer full name:", txtName, "Customer DNI:", txtDni, "Customer e-mail:", txtEmail },
                "Invoice details", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            String name = txtName.getText().trim();
            String dni = txtDni.getText().trim();
            userEmail = txtEmail.getText().trim();
            if (!name.isEmpty() && !dni.isEmpty()) {
                return new String[] { name, dni };
            }

            JOptionPane.showMessageDialog(this, "Name and DNI are required for an invoice.", "Missing data",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sendReceipt(StringBuilder seatsMsg, int quantity, double currentPrice, String grandstand,
        String section, List<String> seatLines) {
        try {
            BigDecimal totalPrice = BigDecimal.valueOf(quantity * currentPrice);
            emailController.sendTicketReceipt(userEmail, matchDisplayName, grandstand, section, seatLines, totalPrice);
            JOptionPane.showMessageDialog(this, seatsMsg.toString() + "\nReceipt sent to " + userEmail, "Success",
                JOptionPane.INFORMATION_MESSAGE);
        } catch (MessagingException | IllegalStateException exception) {
            JOptionPane.showMessageDialog(this, "The receipt could not be sent:\n" + exception.getMessage(),
                "Email error", JOptionPane.ERROR_MESSAGE);
        }

    }

    private boolean askForInvoice() {
        int result = JOptionPane.showConfirmDialog(this, "Would you like an invoice for this purchase?",
            "Invoice Request", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        return result == JOptionPane.YES_OPTION;
    }

    private String askForEmail() {
        while (true) {
            JTextField txtEmail = new JTextField(25);

            int result = JOptionPane.showConfirmDialog(this,
                new Object[] { "Enter the customer's email address:", txtEmail }, "Send purchase receipt",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            userEmail = txtEmail.getText().trim();

            if (userEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return userEmail;
            }

            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Invalid email",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class RoundedTitledBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final String title;
        private final int cornerRadius;

        public RoundedTitledBorder(String title, int cornerRadius) {
            this.title = title;
            this.cornerRadius = cornerRadius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Font titleFont = Branding.DEFAULT_FONT.deriveFont(Font.BOLD, 12f);
            g2.setFont(titleFont);

            int titleHeight = g2.getFontMetrics().getAscent();
            int titleWidth = g2.getFontMetrics().stringWidth(title);

            int lineY = y + titleHeight / 2 + 2;
            int rectHeight = height - (lineY - y) - 2;

            g2.setColor(new Color(203, 213, 225));
            g2.drawRoundRect(x + 1, lineY, width - 3, rectHeight - 1, cornerRadius, cornerRadius);

            g2.setColor(c.getBackground());
            g2.fillRect(x + 12, y, titleWidth + 6, titleHeight + 2);

            g2.setColor(Branding.NAVY);
            g2.drawString(title, x + 15, y + titleHeight);

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(20, 12, 12, 12);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(20, 12, 12, 12);
            return insets;
        }
    }
}