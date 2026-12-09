import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

enum Status {
    BOOKED, CANCELLED
}

record Appointment(
        int id,
        String patientName,
        String doctorName,
        LocalDate date,
        LocalTime time,
        int fee,
        Status status) {}

sealed interface BookResult permits BookOk, BookFail {}

record BookOk(Appointment appt) implements BookResult {}

record BookFail(String msg) implements BookResult {}

class AppointmentModule {

    private final List<Appointment> list = new ArrayList<>();
    private int nextId = 5001;

    public BookResult book(
            int patientId,
            int doctorId,
            String dateStr,
            String timeStr,
            Map<Integer, Patient> patients,
            Map<Integer, Doctor> doctors) {

        if (dateStr == null || dateStr.isBlank() || timeStr == null || timeStr.isBlank()) {
            return new BookFail("Date or time is blank");
        }

        Optional<Patient> p = Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> d = Optional.ofNullable(doctors.get(doctorId));
        if (p.isEmpty() || d.isEmpty()) {
            return new BookFail("Invalid patient or doctor ID");
        }

        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(dateStr.strip());
            time = LocalTime.parse(timeStr.strip());
        } catch (Exception ex) {
            return new BookFail("Invalid date or time format");
        }

        Doctor doc = d.get();

        boolean taken = list.stream().anyMatch(a ->
                a.doctorName().equals(doc.name()) &&
                        a.date().equals(date) &&
                        a.time().equals(time) &&
                        a.status() == Status.BOOKED);
        if (taken) {
            return new BookFail("Slot already booked");
        }

        Appointment appt = new Appointment(
                nextId++, p.get().name(), doc.name(), date, time, doc.fee(), Status.BOOKED);
        list.add(appt);
        return new BookOk(appt);
    }

    public String handleResult(BookResult res) {
        return switch (res) {
            case BookOk(var a) -> "Booked #" + a.id() + " for " + a.patientName() + " with " + a.doctorName() + " (Rs." + a.fee() + ")";
            case BookFail(var m) -> "Failed: " + m;
        };
    }

    public Optional<Appointment> findById(int id) {
        return list.stream().filter(a -> a.id() == id).findFirst();
    }

    public List<Appointment> all() {
        return list;
    }

    public List<Appointment> today() {
        LocalDate now = LocalDate.now();
        return list.stream().filter(a -> a.date().equals(now)).toList();
    }

    public boolean cancel(int id) {
        for (int i = 0; i < list.size(); i++) {
            Appointment a = list.get(i);
            if (a.id() == id && a.status() == Status.BOOKED) {
                list.set(i, new Appointment(
                        a.id(), a.patientName(), a.doctorName(), a.date(), a.time(), a.fee(), Status.CANCELLED));
                return true;
            }
        }
        return false;
    }
}