import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PatientRegistrationPanel extends JPanel {
    private ClinicData data;
    private Runnable saveAction;
    private JTextField nameField = new JTextField(18);
    private JSpinner ageSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));
    private PhoneField contactField = new PhoneField();
    private JComboBox<String> sexBox = new JComboBox<>(new String[]{"Female", "Male", "Prefer not to say"});
    private JTextField searchField = new JTextField(18);
    private JTable table;
    private DefaultTableModel model;

    public PatientRegistrationPanel(ClinicData data, Runnable saveAction) {
        this.data = data;
        this.saveAction = saveAction;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        ((JSpinner.DefaultEditor) ageSpinner.getEditor()).getTextField()
            .setHorizontalAlignment(JTextField.LEFT);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Register New Patient"));
        form.add(new JLabel("Full Name:")); form.add(nameField);
        form.add(new JLabel("Age:")); form.add(ageSpinner);
        form.add(new JLabel("Sex:")); form.add(sexBox);
        form.add(new JLabel("Contact Number:")); form.add(contactField);

        JButton register = new JButton("Register Patient");
        register.addActionListener(e -> registerPatient());

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(register, BorderLayout.SOUTH);

        model = new DefaultTableModel(new Object[]{"Patient ID", "Full Name", "Age", "Sex", "Contact", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setBorder(BorderFactory.createTitledBorder("View / Update / Deactivate"));
        controls.add(new JLabel("Search:"));
        controls.add(searchField);
        JButton search = new JButton("Search");
        search.addActionListener(e -> refresh());
        controls.add(search);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        controls.add(clear);
        JButton update = new JButton("Update Selected");
        update.addActionListener(e -> updatePatient());
        controls.add(update);
        JButton deactivate = new JButton("Deactivate Selected");
        deactivate.addActionListener(e -> deactivatePatient());
        controls.add(deactivate);
        JButton delete = new JButton("Delete (No Appointments)");
        delete.addActionListener(e -> deletePatient());
        controls.add(delete);

        JPanel north = new JPanel(new BorderLayout());
        north.add(new ClinicHeader(), BorderLayout.NORTH);
        north.add(top, BorderLayout.CENTER);
        north.add(controls, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        Theme.apply(this);
        refresh();
    }

    private void registerPatient() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty())
                throw new IllegalArgumentException("Please complete all fields.");

            ageSpinner.commitEdit();
            int age = (Integer) ageSpinner.getValue();
            if (!contactField.isValidNumber())
                throw new IllegalArgumentException("Enter 10 digits after +63, starting with 9.");
            String contact = contactField.getNumber();

            int nextNumber = 1;
            for (Patient p : data.patients) {
                try {
                    int number = Integer.parseInt(p.getPatientId().substring(1));
                    nextNumber = Math.max(nextNumber, number + 1);
                } catch (NumberFormatException | StringIndexOutOfBoundsException ignored) {
                    // Ignore malformed legacy IDs; normal persisted records use P####.
                }
            }
            String id = "P" + String.format("%04d", nextNumber);
            for (Patient p : data.patients)
                if (p.getPatientId().equals(id))
                    throw new IllegalArgumentException("Duplicate patient identifier: " + id);
            data.patients.add(new Patient(id, name, age, (String) sexBox.getSelectedItem(), contact));
            saveAction.run();
            nameField.setText(""); ageSpinner.setValue(0); contactField.clear();
            refresh();
            JOptionPane.showMessageDialog(this, "Patient registered. Patient ID: " + id);
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this, "Enter an age from 0 to 120.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Patient selectedPatient() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient from the table first.");
            return null;
        }
        String id = model.getValueAt(row, 0).toString();
        for (Patient p : data.patients)
            if (p.getPatientId().equals(id)) return p;
        return null;
    }

    private void updatePatient() {
        Patient p = selectedPatient();
        if (p == null) return;
        if (!p.isActive()) {
            JOptionPane.showMessageDialog(this,
                "Inactive patient records cannot be modified.",
                "Invalid Update", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = JOptionPane.showInputDialog(this, "Full name:", p.getFullName());
        if (name == null) return;
        name = name.trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Patient name cannot be empty.");
            return;
        }

        JSpinner ageInput = new JSpinner(new SpinnerNumberModel(p.getAge(), 0, 120, 1));
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Age:", ageInput},
                "Update Patient", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        int age = (Integer) ageInput.getValue();

        PhoneField contactInput = new PhoneField();
        contactInput.setText(p.getContactNumber());
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Contact number:", contactInput},
                "Update Patient", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (!contactInput.isValidNumber()) {
            JOptionPane.showMessageDialog(this, "Enter 10 digits after +63, starting with 9.");
            return;
        }
        String contact = contactInput.getNumber();

        String[] sexOptions = {"Female", "Male", "Prefer not to say"};
        String sex = (String) JOptionPane.showInputDialog(this, "Sex:",
            "Update Patient", JOptionPane.PLAIN_MESSAGE, null,
            sexOptions, p.getSex());
        if (sex == null) return;

        p.setFullName(name);
        p.setAge(age);
        p.setSex(sex);
        p.setContactNumber(contact);
        for (Appointment a : data.appointments)
            if (a.getPatientId().equals(p.getPatientId()))
                a.setPatientName(name);
        saveAction.run();
        refresh();
    }

    private void deactivatePatient() {
        Patient p = selectedPatient();
        if (p == null) return;
        if (!p.isActive()) {
            JOptionPane.showMessageDialog(this, "This patient is already inactive.");
            return;
        }

        boolean hasAppointments = false;
        for (Appointment a : data.appointments)
            if (a.getPatientId().equals(p.getPatientId()))
                hasAppointments = true;

        int choice = JOptionPane.showConfirmDialog(this,
            hasAppointments
                ? "Deactivate " + p.getFullName() + "? Appointment history will be retained."
                : "Deactivate " + p.getFullName() + "?",
            "Confirm Deactivation", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        p.setActive(false);
        saveAction.run();
        refresh();
    }

    private void deletePatient() {
        Patient p = selectedPatient();
        if (p == null) return;

        for (Appointment a : data.appointments)
            if (a.getPatientId().equals(p.getPatientId())) {
                JOptionPane.showMessageDialog(this,
                    "This patient has appointment history and cannot be deleted.",
                    "Delete Not Allowed", JOptionPane.ERROR_MESSAGE);
                return;
            }

        int choice = JOptionPane.showConfirmDialog(this,
            "Permanently delete " + p.getFullName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        data.patients.remove(p);
        saveAction.run();
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        String query = searchField.getText().trim().toLowerCase();
        for (Patient p : data.patients) {
            String searchable = (p.getPatientId() + " " + p.getFullName() + " " +
                p.getAge() + " " + p.getSex() + " " + p.getContactNumber() + " " +
                p.getContactNumber().replace("+63", "0")).toLowerCase();
            if (!query.isEmpty() && !searchable.contains(query)) continue;
            model.addRow(new Object[]{p.getPatientId(), p.getFullName(), p.getAge(),
                p.getSex(), p.getContactNumber(), p.isActive() ? "Active" : "Inactive"});
        }
    }
}
