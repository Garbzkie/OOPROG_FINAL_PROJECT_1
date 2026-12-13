import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Theme {
    static final Color NAVY = new Color(22, 36, 61);
    static final Color BACKGROUND = new Color(238, 244, 251);
    static final Color BLUE = new Color(37, 99, 235);
    static final Color GREEN = new Color(21, 128, 61);
    static final Color ORANGE = new Color(180, 83, 9);
    static final Color RED = new Color(185, 28, 28);
    static final Color GRAY = new Color(75, 85, 99);

    public static void apply(Component c) {
        // The banner keeps its own colors; arrow buttons stay as they are
        if (c instanceof ClinicHeader || c instanceof JSpinner || c instanceof JScrollBar) return;

        if (c instanceof JPanel) {
            JPanel panel = (JPanel) c;
            panel.setBackground("card".equals(panel.getName()) ? Color.WHITE : BACKGROUND);
            if (panel.getBorder() instanceof TitledBorder) {
                TitledBorder border = (TitledBorder) panel.getBorder();
                border.setTitleColor(NAVY);
                border.setTitleFont(new Font("Arial", Font.BOLD, 13));
            }
        } else if (c instanceof JButton) {
            styleButton((JButton) c);
            return;
        } else if (c instanceof JComboBox) {
            c.setBackground(Color.WHITE);
            return;
        } else if (c instanceof JTable) {
            JTable table = (JTable) c;
            table.getTableHeader().setBackground(NAVY);
            table.getTableHeader().setForeground(Color.WHITE);
            table.setSelectionBackground(new Color(191, 219, 254));
            table.setSelectionForeground(Color.BLACK);
            table.setRowHeight(22);
            return;
        } else if (c instanceof JScrollPane) {
            ((JScrollPane) c).getViewport().setBackground(Color.WHITE);
        }

        if (c instanceof Container)
            for (Component child : ((Container) c).getComponents()) apply(child);
    }

    private static void styleButton(JButton button) {
        String text = button.getText();
        Color color = BLUE;
        if (text.startsWith("Delete") || text.startsWith("Cancel") || text.startsWith("Reset")) color = RED;
        else if (text.startsWith("Deactivate")) color = ORANGE;
        else if (text.equals("Clear")) color = GRAY;
        else if (text.startsWith("Register") || text.startsWith("Schedule")) color = GREEN;
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
    }
}
