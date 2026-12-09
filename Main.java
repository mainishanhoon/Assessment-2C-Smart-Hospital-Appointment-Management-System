import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        DoctorPatientModule docPatientModule = new DoctorPatientModule();
        AppointmentModule appointmentModule = new AppointmentModule();
        AnalyticsModule analyticsModule = new AnalyticsModule(appointmentModule);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Display All Doctors");
            System.out.println("2. Search Doctor By Specialization");
            System.out.println("3. Search Patient By ID");
            System.out.println("4. Book Appointment");
            System.out.println("5. Display All Appointments");
            System.out.println("6. Search Appointment By ID");
            System.out.println("7. Cancel Appointment");
            System.out.println("8. Display Today's Appointments");
            System.out.println("9. Generate Hospital Report");
            System.out.println("10. Generate Async Report");
            System.out.println("11. Exit");
            System.out.print("Enter Your Choice: ");

            String raw = scanner.nextLine();
            if (raw == null || raw.isBlank()) {
                continue;
            }

            int choice = Integer.parseInt(raw.strip());
            switch (choice) {
                case 1 -> docPatientModule.displayAllDoctors();
                case 2 -> {
                    System.out.print("Enter Specialization: ");
                    docPatientModule.searchBySpecialization(scanner.nextLine()).forEach(System.out::println);
                }
                case 3 -> {
                    System.out.print("Enter Patient ID: ");
                    int pid = Integer.parseInt(scanner.nextLine().strip());
                    docPatientModule.searchPatientById(pid)
                            .ifPresentOrElse(System.out::println, () -> System.out.println("Patient not found"));
                }
                case 4 -> {
                    System.out.print("Enter Patient ID: ");
                    int pid = Integer.parseInt(scanner.nextLine().strip());
                    System.out.print("Enter Doctor ID: ");
                    int did = Integer.parseInt(scanner.nextLine().strip());
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String date = scanner.nextLine();
                    System.out.print("Enter Time (HH:mm): ");
                    String time = scanner.nextLine();
                    BookResult res = appointmentModule.book(
                            pid, did, date, time,
                            docPatientModule.getPatientMap(),
                            docPatientModule.getDoctorMap());
                    System.out.println(appointmentModule.handleResult(res));
                }
                case 5 -> appointmentModule.all().forEach(System.out::println);
                case 6 -> {
                    System.out.print("Enter Appointment ID: ");
                    int aid = Integer.parseInt(scanner.nextLine().strip());
                    appointmentModule.findById(aid)
                            .ifPresentOrElse(System.out::println, () -> System.out.println("Appointment not found"));
                }
                case 7 -> {
                    System.out.print("Enter Appointment ID to cancel: ");
                    int aid = Integer.parseInt(scanner.nextLine().strip());
                    System.out.println(appointmentModule.cancel(aid) ? "Cancelled" : "Could not cancel");
                }
                case 8 -> appointmentModule.today().forEach(System.out::println);
                case 9 -> analyticsModule.generateReportWithExecutor();
                case 10 -> analyticsModule.generateAsyncReport();
                case 11 -> {
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }
}