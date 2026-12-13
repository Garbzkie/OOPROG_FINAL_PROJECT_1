import javax.swing.*;
import java.awt.*;

public class ClinicHeader extends JPanel {
    public ClinicHeader() {
        setLayout(new GridLayout(2, 1, 0, 2));
        setBackground(new Color(22, 36, 61));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel title = new JLabel("Meridian Integrated Care Center");
        title.setFont(new Font("Arial Black", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel details = new JLabel(
            "Lapu-Lapu  |  Mandaue  |  S.B. Cabahug  |  Basak   \u2022   Mon-Sat  10:00 AM  -  6:00 PM");
        details.setFont(new Font("Helvetica", Font.PLAIN, 13));
        details.setForeground(new Color(170, 184, 204));

        add(title);
        add(details);
    }
}
