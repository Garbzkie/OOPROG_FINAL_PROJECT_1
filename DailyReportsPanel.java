import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;

public class DailyReportsPanel extends JPanel {
    private ClinicData data;
    private JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private JTextArea reportArea = new JTextArea();
    private boolean reportGenerated;

    public DailyReportsPanel(ClinicData data) {
        this.data = data;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Report Date (YYYY-MM-DD):"));
        controls.add(dateField);
        JButton generate = new JButton("Generate Daily Report");
        generate.addActionListener(e -> generateReport());
        controls.add(generate);

        JButton save = new JButton("Save Report to TXT");
        save.addActionListener(e -> saveReport());
        controls.add(save);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        reportArea.setMargin(new Insets(15, 15, 15, 15));
        reportArea.setText("Select a date and click Generate Daily Report.");

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(reportArea), BorderLayout.CENTER);
    }

    private void generateReport() {
        try {
            String dateText = dateField.getText().trim();
            if (dateText.isEmpty())
                throw new IllegalArgumentException("Enter a report date.");
            LocalDate date = LocalDate.parse(dateText);
            ArrayList<Appointment> daily = new ArrayList<>();
            for (Appointment a : data.appointments)
                if (a.getDate().equals(date)) daily.add(a);

            daily.sort(Comparator.comparingInt(Appointment::getQueueNumber));
            StringBuilder out = new StringBuilder();
            out.append("CLINIC DAILY APPOINTMENT AND QUEUE REPORT\n");
            out.append("Report date: ").append(date).append("\n\n");
            out.append(String.format("%-18s %-16s %-12s %-20s %-20s %-22s %-20s%n",
                "Appointment ID", "Queue Number", "Time", "Patient", "Doctor", "Appointment Status", "Consultation Status"));
            for (int i = 0; i < 134; i++) out.append('-');
            out.append('\n');

            int waiting = 0, inConsultation = 0, completed = 0, cancelled = 0;
            for (Appointment a : daily) {
                out.append(String.format("%-18s %-16s %-12s %-20s %-20s %-22s %-20s%n",
                    a.getAppointmentId(), a.getQueueNumber(), a.getTime(),
                    shorten(a.getPatientName()), shorten(a.getDoctor()),
                    a.getAppointmentStatus(), a.getConsultationStatus()));
                if (a.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
                    cancelled++;
                } else if (a.getAppointmentStatus() == AppointmentStatus.COMPLETED ||
                           a.getConsultationStatus() == ConsultationStatus.FINISHED) {
                    completed++;
                } else if (a.getConsultationStatus() == ConsultationStatus.IN_CONSULTATION) {
                    inConsultation++;
                } else if (a.getConsultationStatus() == ConsultationStatus.WAITING) {
                    waiting++;
                }
            }
            out.append("\nSUMMARY\n");
            out.append("Total appointments: ").append(daily.size()).append('\n');
            out.append("Waiting: ").append(waiting).append('\n');
            out.append("In consultation: ").append(inConsultation).append('\n');
            out.append("Completed: ").append(completed).append('\n');
            out.append("Cancelled: ").append(cancelled).append('\n');
            if (daily.isEmpty()) out.append("No appointments found for this date.\n");
            reportArea.setText(out.toString());
            reportGenerated = true;
        } catch (IllegalArgumentException ex) {
            reportGenerated = false;
            JOptionPane.showMessageDialog(this,
                ex.getMessage().isEmpty() ? "Enter a valid report date." : ex.getMessage(),
                "Invalid Report Date", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            reportGenerated = false;
            JOptionPane.showMessageDialog(this, "Enter the date as YYYY-MM-DD.",
                "Invalid Date", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String shorten(String value) {
        return value.length() > 20 ? value.substring(0, 17) + "..." : value;
    }

    private void saveReport() {
        if (!reportGenerated) {
            JOptionPane.showMessageDialog(this,
                "Generate a valid report before saving.",
                "Report Not Generated", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("clinic-daily-report.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                writer.print(reportArea.getText());
                JOptionPane.showMessageDialog(this, "Report saved successfully.");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save report: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
