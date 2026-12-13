import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class AppointmentsQueuePanel extends JPanel {
    private ClinicData data;
    private Runnable saveAction;
    private JComboBox<String> patientBox = new JComboBox<>();
    private JComboBox<String> doctorBox = new JComboBox<>(new String[]{
        "Dr. Clint", "Dr. Joshua", "Dr. Jhamayka"
    });
    private JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private JTextField timeField = new JTextField("09:00", 6);
    private JTextField reasonField = new JTextField(15);
    private JComboBox<AppointmentStatus> appointmentStatusBox = new JComboBox<>(AppointmentStatus.values());
    private JComboBox<ConsultationStatus> consultationStatusBox = new JComboBox<>(ConsultationStatus.values());
    private JTextField searchField = new JTextField(20);
    private DefaultTableModel model;
    private JTable table;
    private DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm");

    public AppointmentsQueuePanel(ClinicData data, Runnable saveAction) {
        this.data = data;
        this.saveAction = saveAction;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Schedule Appointment"));
        form.add(new JLabel("Patient:")); form.add(patientBox);
        form.add(new JLabel("Doctor:")); form.add(doctorBox);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateField);
        form.add(new JLabel("Time (HH:mm):")); form.add(timeField);
        form.add(new JLabel("Reason:")); form.add(reasonField);
        JButton schedule = new JButton("Schedule & Assign Queue Number");
        schedule.addActionListener(e -> scheduleAppointment());
        form.add(schedule);

        model = new DefaultTableModel(new Object[]{"Appointment ID", "Queue #", "Date", "Time",
            "Patient", "Doctor", "Reason", "Appointment Status", "Consultation Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JPanel update = new JPanel(new FlowLayout(FlowLayout.LEFT));
        update.setBorder(BorderFactory.createTitledBorder("Update Selected Appointment"));
        update.add(new JLabel("Appointment:")); update.add(appointmentStatusBox);
        JButton updateAppointment = new JButton("Update Appointment");
        updateAppointment.addActionListener(e -> updateAppointmentStatus());
        update.add(updateAppointment);
        update.add(new JLabel("Consultation:")); update.add(consultationStatusBox);
        JButton updateConsultation = new JButton("Update Consultation");
        updateConsultation.addActionListener(e -> updateConsultationStatus());
        update.add(updateConsultation);
        JButton cancel = new JButton("Cancel Appointment");
        cancel.addActionListener(e -> cancelAppointment());
        update.add(cancel);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.setBorder(BorderFactory.createTitledBorder("View / Search"));
        search.add(new JLabel("Search:"));
        search.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refresh());
        search.add(searchButton);
        JButton clearSearch = new JButton("Clear");
        clearSearch.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        search.add(clearSearch);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(search, BorderLayout.NORTH);
        bottom.add(update, BorderLayout.SOUTH);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.add(new ClinicHeader(), BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        Theme.apply(this);
        refresh();
    }

    private void scheduleAppointment() {
        try {
            if (patientBox.getSelectedItem() == null)
                throw new IllegalArgumentException("Register a patient first.");

            String selected = patientBox.getSelectedItem().toString();
            String patientId = selected.substring(0, selected.indexOf(" - "));
            Patient patient = null;
            for (Patient p : data.patients)
                if (p.getPatientId().equals(patientId)) patient = p;
            if (patient == null) throw new IllegalArgumentException("Patient record not found.");
            if (!patient.isActive())
                throw new IllegalArgumentException("Inactive patients cannot be booked.");

            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String timeText = timeField.getText().trim();
            if (!timeText.matches("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))
                throw new IllegalArgumentException("Enter time as HH:mm.");
            LocalTime time = LocalTime.parse(timeText, timeFormat);
            String doctor = (String) doctorBox.getSelectedItem();
            String reason = reasonField.getText().trim();

            if (date.isBefore(LocalDate.now())) throw new IllegalArgumentException("Date cannot be in the past.");
            if (reason.isEmpty()) throw new IllegalArgumentException("Enter the reason for consultation.");
            if (doctor == null || doctor.trim().isEmpty())
                throw new IllegalArgumentException("Select an available doctor.");

            for (Appointment a : data.appointments) {
                if (a.getAppointmentStatus() != AppointmentStatus.CANCELLED &&
                    a.getDoctor().equals(doctor) && a.getDate().equals(date) && a.getTime().equals(time))
                    throw new IllegalArgumentException("This doctor already has a booking in that time slot.");
            }

            int nextQueue = 1;
            for (Appointment a : data.appointments) {
                if (a.getDate().equals(date) && a.getAppointmentStatus() != AppointmentStatus.CANCELLED)
                    nextQueue = Math.max(nextQueue, a.getQueueNumber() + 1);
            }
            int queue = nextQueue;

            int nextNumber = 1;
            for (Appointment a : data.appointments) {
                try {
                    int number = Integer.parseInt(a.getAppointmentId().substring(1));
                    nextNumber = Math.max(nextNumber, number + 1);
                } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {
                    // Ignore malformed legacy IDs; normal persisted records use A#####.
                }
            }
            String id = "A" + String.format("%05d", nextNumber);
            for (Appointment a : data.appointments)
                if (a.getAppointmentId().equals(id))
                    throw new IllegalArgumentException("Duplicate appointment identifier: " + id);
            data.appointments.add(new Appointment(id, patient, doctor, date, time, reason, queue));
            saveAction.run();
            reasonField.setText("");
            refresh();
            JOptionPane.showMessageDialog(this, "Appointment created. Queue number: " + queue);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Use YYYY-MM-DD for date and HH:mm for time.",
                    "Invalid Date or Time", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Appointment selectedAppointment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return null;
        }
        String id = model.getValueAt(row, 0).toString();
        for (Appointment a : data.appointments)
            if (a.getAppointmentId().equals(id)) return a;
        return null;
    }

    private void updateAppointmentStatus() {
        Appointment a = selectedAppointment();
        if (a == null) return;

        AppointmentStatus selectedStatus =
            (AppointmentStatus) appointmentStatusBox.getSelectedItem();
        if (a.getAppointmentStatus() == AppointmentStatus.COMPLETED ||
            a.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this,
                "Completed or cancelled appointments cannot be modified.",
                "Invalid Update", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (selectedStatus == AppointmentStatus.COMPLETED &&
            a.getConsultationStatus() != ConsultationStatus.FINISHED) {
            JOptionPane.showMessageDialog(this,
                "An appointment can be completed only after the consultation is finished.",
                "Invalid Update", JOptionPane.ERROR_MESSAGE);
            return;
        }

        a.setAppointmentStatus(selectedStatus);
        if (selectedStatus == AppointmentStatus.CANCELLED)
            a.setConsultationStatus(ConsultationStatus.FINISHED);
        saveAction.run();
        refresh();
    }

    private void updateConsultationStatus() {
        Appointment a = selectedAppointment();
        if (a == null) return;

        if (a.getAppointmentStatus() == AppointmentStatus.COMPLETED ||
            a.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this,
                "A completed or cancelled appointment has no editable consultation.",
                "Invalid Update", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ConsultationStatus selectedStatus =
            (ConsultationStatus) consultationStatusBox.getSelectedItem();
        a.setConsultationStatus(selectedStatus);
        if (selectedStatus == ConsultationStatus.FINISHED)
            a.setAppointmentStatus(AppointmentStatus.COMPLETED);
        saveAction.run();
        refresh();
    }

    private void cancelAppointment() {
        Appointment a = selectedAppointment();
        if (a == null) return;

        if (a.getAppointmentStatus() == AppointmentStatus.COMPLETED) {
            JOptionPane.showMessageDialog(this,
                "A completed appointment cannot be cancelled.",
                "Cancellation Not Allowed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (a.getAppointmentStatus() == AppointmentStatus.CANCELLED) {
            JOptionPane.showMessageDialog(this,
                "This appointment is already cancelled.",
                "Already Cancelled", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Cancel appointment " + a.getAppointmentId() + "?",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        a.setAppointmentStatus(AppointmentStatus.CANCELLED);
        a.setConsultationStatus(ConsultationStatus.FINISHED);
        saveAction.run();
        refresh();
    }

    public void refresh() {
        patientBox.removeAllItems();
        for (Patient p : data.patients)
            if (p.isActive())
                patientBox.addItem(p.getPatientId() + " - " + p.getFullName());

        model.setRowCount(0);
        ArrayList<Appointment> sorted = new ArrayList<>(data.appointments);
        Collections.sort(sorted, Comparator.comparing(Appointment::getDate)
            .thenComparing(Appointment::getTime).thenComparingInt(Appointment::getQueueNumber));
        String query = searchField.getText().trim().toLowerCase();

        for (Appointment a : sorted) {
            String searchable = (a.getAppointmentId() + " " + a.getQueueNumber() + " " +
                a.getDate() + " " + a.getTime().format(timeFormat) + " " +
                a.getPatientName() + " " + a.getDoctor() + " " + a.getReason() + " " +
                a.getAppointmentStatus() + " " + a.getConsultationStatus()).toLowerCase();
            if (!query.isEmpty() && !searchable.contains(query)) continue;

            model.addRow(new Object[]{a.getAppointmentId(), a.getQueueNumber(), a.getDate(),
                a.getTime().format(timeFormat), a.getPatientName(), a.getDoctor(), a.getReason(),
                a.getAppointmentStatus(), a.getConsultationStatus()});
        }
    }
}
