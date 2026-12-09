import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

record Doctor(int id, String name, String specialization, int fee) {}

record Patient(int id, String name, int age, String phone) {}

class DoctorPatientModule {

    private static final List<Doctor> DOCTORS = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700));

    private static final Map<Integer, Doctor> DOCTOR_MAP = Map.of(
            101, DOCTORS.getFirst(),
            102, DOCTORS.get(1),
            103, DOCTORS.get(2),
            104, DOCTORS.get(3),
            105, DOCTORS.get(4));

    private static final List<Patient> PATIENTS = List.of(
            new Patient(201, "Rahul", 28, "9876543210"),
            new Patient(202, "Ananya", 34, "9876543211"),
            new Patient(203, "Vikram", 45, "9876543212"),
            new Patient(204, "Sneha", 24, "9876543213"));

    private static final Map<Integer, Patient> PATIENT_MAP = Map.of(
            201, PATIENTS.getFirst(),
            202, PATIENTS.get(1),
            203, PATIENTS.get(2),
            204, PATIENTS.get(3));

    private final Consumer<Doctor> displayDoctor = doc ->
            System.out.printf("ID: %d | Name: %-10s | Specialization: %-15s | Fee: Rs.%d%n",
                    doc.id(), doc.name(), doc.specialization(), doc.fee());

    private final Function<Doctor, String> formatDoctor = doc ->
            doc.name() + " - " + doc.specialization() + " (Rs." + doc.fee() + ")";

    private final Predicate<Doctor> feeAbove600 = doc -> doc.fee() > 600;

    private final Supplier<List<Doctor>> allDoctorsSupplier = () -> DOCTORS;

    public Map<Integer, Doctor> getDoctorMap() {
        return DOCTOR_MAP;
    }

    public Map<Integer, Patient> getPatientMap() {
        return PATIENT_MAP;
    }

    public void displayAllDoctors() {
        allDoctorsSupplier.get().forEach(displayDoctor);
    }

    public List<Doctor> searchBySpecialization(String specialization) {
        String query = specialization.strip().toLowerCase();
        return DOCTORS.stream()
                .filter(doc -> doc.specialization().toLowerCase().contains(query))
                .toList();
    }

    public Optional<Patient> searchPatientById(int patientId) {
        return Optional.ofNullable(PATIENT_MAP.get(patientId));
    }

    public List<String> doctorsWithFeeAbove600() {
        return DOCTORS.stream()
                .filter(feeAbove600)
                .map(formatDoctor)
                .toList();
    }

    public List<Doctor> doctorsSortedByFee() {
        return DOCTORS.stream()
                .sorted(Comparator.comparingInt(Doctor::fee))
                .toList();
    }
}