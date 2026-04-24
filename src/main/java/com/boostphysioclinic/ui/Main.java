package com.boostphysioclinic.ui;

import com.boostphysioclinic.application.BookingSystem;
import com.boostphysioclinic.domain.Patient;
import com.boostphysioclinic.domain.Physiotherapist;
import com.boostphysioclinic.infrastructure.audit.FileAuditLogger;
import java.nio.file.Paths;
import com.boostphysioclinic.application.persistence.PatientRepository;
import com.boostphysioclinic.infrastructure.persistence.FlywayMigrations;
import com.boostphysioclinic.infrastructure.persistence.JdbcPatientRepository;

import java.util.List;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;
public class Main {
    public static void main(String[] args) {
        String dbUrl = "jdbc:h2:file:./data/clinic;MODE=PostgreSQL;AUTO_SERVER=TRUE";
        String dbUser = "sa";
        String dbPass = "";

        FlywayMigrations.migrate(dbUrl, dbUser, dbPass);
        PatientRepository patientRepo = new JdbcPatientRepository(dbUrl, dbUser, dbPass);
        String fileName = "audit-" + System.currentTimeMillis() + ".log";
        var logPath = Paths.get(fileName).toAbsolutePath();
        FileAuditLogger auditLogger = new FileAuditLogger(Paths.get(fileName), true);
        System.out.println("Audit log file: " + logPath);
        BookingSystem system = new BookingSystem(auditLogger);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try { auditLogger.close(); } catch (Exception ignored) {}
        }));
        // Pre-registered patients
        system.addPatient(new Patient("P1", "John Doe", "123 Main St", "555-1234"));
        system.addPatient(new Patient("P2", "Jane Smith", "456 Elm St", "555-5678"));

        // Pre-registered physiotherapists
        system.addPhysiotherapist(new Physiotherapist("T1", "Helen Smith", "789 Oak St", "555-9101", List.of("Rehabilitation", "Physiotherapy")));
        system.addPhysiotherapist(new Physiotherapist("T2", "Mike Johnson", "123 Maple St", "555-1122", List.of("Osteopathy", "Massage")));
        system.addPhysiotherapist(new Physiotherapist("T3", "Rabeya Bosri", "654 Pine St", "555-2233", List.of("Sports Therapy", "Acupuncture")));
        system.addPhysiotherapist(new Physiotherapist("T4", "Aiaj Uddin Bhuiyan", "987 Birch St", "555-3344", List.of("Manual Therapy", "Chiropractic")));
        system.addPhysiotherapist(new Physiotherapist("T5", "Galib Hasan", "321 Willow St", "555-4455", List.of("Hydrotherapy", "Massage")));

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        while (true) {
            // Display the main menu
            System.out.println("\n=== Boost Physio Clinic ===");
            System.out.println("1. Add/remove a patient");
            System.out.println("2. Book a treatment appointment");
            System.out.println("3. Change a booking (including cancel only)");
            System.out.println("4. Attend a treatment appointment");
            System.out.println("5. Print the report");
            System.out.println("6. List all patients"); // New menu option
            System.out.println("7. List all physiotherapists"); // New menu option
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline character

            switch (choice) {
                case 1 -> handleAddRemovePatient(system, scanner);
                case 2 -> handleBookAppointment(system, scanner);
                case 3 -> handleChangeBooking(system, scanner);
                case 4 -> handleAttendAppointment(system, scanner);
                case 5 -> system.printReport();
                case 6 -> system.listPatients(); // Call the new method
                case 7 -> system.listPhysiotherapists(); // Call the new method
                case 8 -> {
                    System.out.println("Exiting... Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void handleAddRemovePatient(BookingSystem system, Scanner scanner) {
        System.out.println("\n1. Add a patient");
        System.out.println("2. Remove a patient");
        System.out.print("Enter your choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine(); // Consume newline character

        if (choice == 1) {
            System.out.print("Enter patient ID: ");
            String id = scanner.nextLine();
            System.out.print("Enter patient name: ");
            String name = scanner.nextLine();
            System.out.print("Enter patient address: ");
            String address = scanner.nextLine();
            System.out.print("Enter patient phone: ");
            String phone = scanner.nextLine();
            system.addPatient(new Patient(id, name, address, phone));
        } else if (choice == 2) {
            System.out.print("Enter patient ID to remove: ");
            String id = scanner.nextLine();
            system.removePatient(id);
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void handleBookAppointment(BookingSystem system, Scanner scanner) {
        System.out.print("Enter patient ID: ");
        String patientId = scanner.nextLine();
        System.out.print("Enter physiotherapist name: ");
        String physioName = scanner.nextLine();
        System.out.print("Enter treatment name: ");
        String treatmentName = scanner.nextLine();
        System.out.print("Enter date and time (e.g., 2025-05-01 10:00): ");
        String dateTime = scanner.nextLine();

        system.bookAppointment(patientId, physioName, treatmentName, dateTime);
    }

    private static void handleChangeBooking(BookingSystem system, Scanner scanner) {
        System.out.print("Enter appointment ID to cancel or change: ");
        String appointmentId = scanner.nextLine();
        system.cancelAppointment(appointmentId);

        System.out.println("Do you want to rebook a new appointment? (yes/no): ");
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            handleBookAppointment(system, scanner);
        } else {
            System.out.println("Appointment cancelled.");
        }
    }

    private static void handleAttendAppointment(BookingSystem system, Scanner scanner) {
        System.out.print("Enter appointment ID to mark as attended: ");
        String appointmentId = scanner.nextLine();
        system.attendAppointment(appointmentId);
    }
}