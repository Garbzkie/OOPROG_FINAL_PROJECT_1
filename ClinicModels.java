import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

enum AppointmentStatus { PENDING, CONFIRMED, COMPLETED, CANCELLED }
enum ConsultationStatus { WAITING, IN_CONSULTATION, FINISHED }

abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String fullName;
    protected String contactNumber;

    public Person(String fullName, String contactNumber) {
        this.fullName = fullName;
        this.contactNumber = contactNumber;
    }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}

class Patient extends Person {
    private static final long serialVersionUID = 1L;
    private String patientId;
    private int age;
    private String sex;
    private Boolean active;

    public Patient(String id, String name, int age, String sex, String contact) {
        super(name, contact);
        this.patientId = id;
        this.age = age;
        this.sex = sex;
        this.active = true;
    }
    public String getPatientId() { return patientId; }
    public int getAge() { return age; }
    public String getSex() { return sex; }
    public boolean isActive() { return active == null || active; }
    public void setAge(int age) { this.age = age; }
    public void setSex(String sex) { this.sex = sex; }
    public void setActive(boolean active) { this.active = active; }
}

class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    private String appointmentId, patientId, patientName, doctor, reason;
    private LocalDate date;
    private LocalTime time;
    private int queueNumber;
    private AppointmentStatus appointmentStatus = AppointmentStatus.PENDING;
    private ConsultationStatus consultationStatus = ConsultationStatus.WAITING;

    public Appointment(String id, Patient patient, String doctor, LocalDate date,
                       LocalTime time, String reason, int queueNumber) {
        this.appointmentId = id;
        this.patientId = patient.getPatientId();
        this.patientName = patient.getFullName();
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.queueNumber = queueNumber;
    }
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDoctor() { return doctor; }
    public String getReason() { return reason; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public int getQueueNumber() { return queueNumber; }
    public AppointmentStatus getAppointmentStatus() { return appointmentStatus; }
    public ConsultationStatus getConsultationStatus() { return consultationStatus; }
    public void setAppointmentStatus(AppointmentStatus s) { appointmentStatus = s; }
    public void setConsultationStatus(ConsultationStatus s) { consultationStatus = s; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
}

class ClinicData implements Serializable {
    private static final long serialVersionUID = 1L;
    ArrayList<Patient> patients = new ArrayList<Patient>();
    ArrayList<Appointment> appointments = new ArrayList<Appointment>();
}
