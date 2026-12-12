import javax.swing.*;
import java.awt.*;
import java.io.*;

public class ClinicAppointmentSystem extends JFrame {
    private static final String DATA_FILE = "clinic-data.ser";
    private ClinicData data = new ClinicData();

    public ClinicAppointmentSystem() {
        loadData();
        setTitle("Clinic Appointment and Patient Queue Management System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        DashboardPanel dashboard = new DashboardPanel(data, () -> {
            data.patients.clear();
            data.appointments.clear();
            saveData();
        });
        AppointmentsQueuePanel appointments = new AppointmentsQueuePanel(data, () -> {
            saveData();
            dashboard.refresh();
        });
        PatientRegistrationPanel patients = new PatientRegistrationPanel(data, () -> {
            saveData();
            dashboard.refresh();
            appointments.refresh();
        });
        tabs.addTab("Dashboard", dashboard);
        tabs.addTab("Patient Registration", patients);
        tabs.addTab("Appointments & Queue", appointments);
        tabs.addTab("Daily Reports", new DailyReportsPanel(data));
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == dashboard) dashboard.refresh();
            if (tabs.getSelectedComponent() == patients) patients.refresh();
            if (tabs.getSelectedComponent() == appointments) appointments.refresh();
        });

        add(tabs, BorderLayout.CENTER);
    }

    public void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(data);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save data: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object saved = in.readObject();
            if (saved instanceof ClinicData) data = (ClinicData) saved;
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(null, "Could not load saved records: " + ex.getMessage(),
                    "Data Load Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClinicAppointmentSystem().setVisible(true));
    }
}

