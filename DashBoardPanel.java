import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class DashboardPanel extends JPanel {
    private ClinicData data;
    private Runnable resetAction;
    private JLabel patientsValue, appointmentsValue, waitingValue;

    public DashboardPanel(ClinicData data, Runnable resetAction) {
        this.data = data;
        this.resetAction = resetAction;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Clinic Management Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        patientsValue = addCard(cards, "Registered Patients");
        appointmentsValue = addCard(cards, "Today's Appointments");
        waitingValue = addCard(cards, "Waiting Queue");
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(cards, BorderLayout.CENTER);
        JButton reset = new JButton("Reset System Data");
        reset.addActionListener(e -> resetData());
        JPanel resetRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        resetRow.add(reset);
        center.add(resetRow, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JTextArea guide = new JTextArea(
            "HOW TO USE" + "\n" +
            "1. Register a patient in Patient Registration." + "\n" +
            "2. Schedule an appointment and select a doctor, date, and time." + "\n" +
            "3. The system automatically assigns a queue number." + "\n" +
            "4. Update appointment and consultation statuses." + "\n" +
            "5. Generate a daily appointment and queue report." + "\n"
        );
        guide.setEditable(false);
        guide.setFont(new Font("Arial", Font.PLAIN, 14));
        guide.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(guide, BorderLayout.SOUTH);
        refresh();
    }

    private void resetData() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Clear all patients and appointments? This cannot be undone.",
            "Confirm System Reset",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        resetAction.run();
        refresh();
    }

    private JLabel addCard(JPanel parent, String title) {
        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(18, 12, 18, 12)));
        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 15));
        JLabel value = new JLabel("0", SwingConstants.CENTER);
        value.setFont(new Font("Arial", Font.BOLD, 30));
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        parent.add(card);
        return value;
    }

    public void refresh() {
        int today = 0, waiting = 0;
        for (Appointment a : data.appointments) {
            if (!a.getDate().equals(LocalDate.now()) ||
                a.getAppointmentStatus() == AppointmentStatus.CANCELLED ||
                a.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
                continue;
            }
            today++;
            if (a.getConsultationStatus() == ConsultationStatus.WAITING) waiting++;
        }
        patientsValue.setText(String.valueOf(data.patients.size()));
        appointmentsValue.setText(String.valueOf(today));
        waitingValue.setText(String.valueOf(waiting));
    }
}


