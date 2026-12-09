import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private JLabel patientsValue, appointmentsValue, waitingValue;

    public DashboardPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Clinic Management Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 15, 15));
        patientsValue = addCard(cards, "Registered Patients");
        appointmentsValue = addCard(cards, "Today's Appointments");
        waitingValue = addCard(cards, "Waiting Queue");
        add(cards, BorderLayout.CENTER);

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
        patientsValue.setText("0");
        appointmentsValue.setText("0");
        waitingValue.setText("0");
    }
}

