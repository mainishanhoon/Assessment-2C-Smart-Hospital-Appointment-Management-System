import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

record AppointmentReportData(
        long totalAppointments,
        long bookedCount,
        long cancelledCount,
        Map<String, Long> appointmentsByDoctor,
        String highestAppointmentsDoctor,
        int totalRevenue) {}

class AnalyticsModule {

    private final AppointmentModule appointmentModule;

    public AnalyticsModule(AppointmentModule appointmentModule) {
        this.appointmentModule = appointmentModule;
    }

    public long countTotalAppointments() {
        return appointmentModule.all().size();
    }

    public long countByStatus(Status targetStatus) {
        return appointmentModule.all().stream()
                .filter(a -> a.status() == targetStatus)
                .count();
    }

    public int calculateBookedRevenue() {
        return appointmentModule.all().stream()
                .filter(a -> a.status() == Status.BOOKED)
                .mapToInt(Appointment::fee)
                .sum();
    }

    public Map<String, Long> groupAppointmentsByDoctor() {
        return appointmentModule.all().stream()
                .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));
    }

    public String findHighestAppointmentsDoctor() {
        return groupAppointmentsByDoctor().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                .orElse("N/A");
    }

    public void generateReportWithExecutor() {
        List<Appointment> snapshot = List.copyOf(appointmentModule.all());
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<AppointmentReportData> statsTask = () -> {
                long total = snapshot.size();
                long booked = snapshot.stream().filter(a -> a.status() == Status.BOOKED).count();
                long cancelled = snapshot.stream().filter(a -> a.status() == Status.CANCELLED).count();
                Map<String, Long> grouped = snapshot.stream()
                        .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));
                String highest = grouped.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                        .orElse("N/A");
                return new AppointmentReportData(total, booked, cancelled, grouped, highest, 0);
            };

            Callable<Integer> revenueTask = () -> snapshot.stream()
                    .filter(a -> a.status() == Status.BOOKED)
                    .mapToInt(Appointment::fee)
                    .sum();

            Future<AppointmentReportData> statsFuture = executor.submit(statsTask);
            Future<Integer> revenueFuture = executor.submit(revenueTask);

            var stats = statsFuture.get();
            var revenue = revenueFuture.get();

            var fullData = new AppointmentReportData(
                    stats.totalAppointments(),
                    stats.bookedCount(),
                    stats.cancelledCount(),
                    stats.appointmentsByDoctor(),
                    stats.highestAppointmentsDoctor(),
                    revenue);

            System.out.println(formatReport(fullData));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Report interrupted.");
        } catch (ExecutionException ex) {
            System.out.println("Report failed: " + ex.getCause().getMessage());
        } finally {
            executor.shutdown();
        }
    }

    public void generateAsyncReport() {
        List<Appointment> snapshot = List.copyOf(appointmentModule.all());
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            var statsFuture = CompletableFuture.supplyAsync(() -> {
                long total = snapshot.size();
                long booked = snapshot.stream().filter(a -> a.status() == Status.BOOKED).count();
                long cancelled = snapshot.stream().filter(a -> a.status() == Status.CANCELLED).count();
                Map<String, Long> grouped = snapshot.stream()
                        .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));
                String highest = grouped.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(entry -> entry.getKey() + " (" + entry.getValue() + ")")
                        .orElse("N/A");
                return new AppointmentReportData(total, booked, cancelled, grouped, highest, 0);
            }, executor);

            var revenueFuture = CompletableFuture.supplyAsync(() -> snapshot.stream()
                    .filter(a -> a.status() == Status.BOOKED)
                    .mapToInt(Appointment::fee)
                    .sum(), executor);

            statsFuture.thenCombine(revenueFuture, (stats, revenue) -> new AppointmentReportData(
                            stats.totalAppointments(),
                            stats.bookedCount(),
                            stats.cancelledCount(),
                            stats.appointmentsByDoctor(),
                            stats.highestAppointmentsDoctor(),
                            revenue))
                    .thenApply(this::formatReport)
                    .thenAccept(System.out::println)
                    .join();
        } finally {
            executor.shutdown();
        }
    }

    private String formatReport(AppointmentReportData data) {
        var doctorLines = data.appointmentsByDoctor().entrySet().stream()
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .collect(Collectors.joining("\n"));

        var breakdownText = doctorLines.isBlank() ? "No appointments" : doctorLines;

        return """
                ========== HOSPITAL REPORT ==========
                Total Appointments : %d
                Booked Appointments : %d
                Cancelled        : %d
                Total Revenue    : Rs.%d
                Highest Appointments Doctor : %s
                Doctor Wise Appointments:
                %s
                Report Generated Successfully!""".formatted(
                data.totalAppointments(),
                data.bookedCount(),
                data.cancelledCount(),
                data.totalRevenue(),
                data.highestAppointmentsDoctor(),
                breakdownText);
    }
}