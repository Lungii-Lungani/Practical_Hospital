package hospital;

import hospital.exceptions.BedNotAvailableException;
import hospital.exceptions.DuplicatePatientIdException;
import hospital.exceptions.InvalidPatientCategoryException;
import hospital.exceptions.PatientNotFoundException;

import java.util.Scanner;

public class Hospital {

    private static final Scanner scanner = new Scanner(System.in);
    private static final HospitalSystem hospitalSystem = new HospitalSystem();

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("=====================================================");
        System.out.println(" Welcome to the MediCare Hospital Admission System");
        System.out.println("=====================================================");

        while (running) {
            printMainMenu();
            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1:
                    patientManagementMenu();
                    break;
                case 2:
                    bedManagementMenu();
                    break;
                case 3:
                    reportsMenu();
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using the MediCare Hospital Admission System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 1 and 4.");
            }
        }
        scanner.close();
    }

    private static void printMainMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("4. Exit");
        System.out.println("----------------------------------------------");
    }

    private static void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------------- PATIENT MANAGEMENT -------------");
            System.out.println("1. Register New Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Back to Main Menu");
            System.out.println("-----------------------------------------------");
            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    searchPatient();
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    hospitalSystem.displayAllPatients();
                    break;
                case 6:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 1 and 6.");
            }
        }
    }

    private static void bedManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n-------------- BED MANAGEMENT --------------");
            System.out.println("1. Allocate Bed to Inpatient");
            System.out.println("2. Release Bed");
            System.out.println("3. Display Ward Layout");
            System.out.println("4. Display Available Beds");
            System.out.println("5. Display Occupied Beds");
            System.out.println("6. Back to Main Menu");
            System.out.println("---------------------------------------------");
            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1:
                    allocateBed();
                    break;
                case 2:
                    releaseBed();
                    break;
                case 3:
                    hospitalSystem.getWard().displayWardLayout();
                    break;
                case 4:
                    hospitalSystem.getWard().displayAvailableBeds();
                    break;
                case 5:
                    hospitalSystem.getWard().displayOccupiedBeds();
                    break;
                case 6:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 1 and 6.");
            }
        }
    }

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------------------ REPORTS ------------------");
            System.out.println("1. Patient Report (All Patients)");
            System.out.println("2. Bed Occupancy Report");
            System.out.println("3. Sort Patients by Surname");
            System.out.println("4. Sort Patients by Patient ID");
            System.out.println("5. Back to Main Menu");
            System.out.println("-----------------------------------------------");
            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1:
                    hospitalSystem.displayPatientReport();
                    break;
                case 2:
                    hospitalSystem.displayBedOccupancyReport();
                    break;
                case 3:
                    hospitalSystem.sortPatientsBySurname();
                    System.out.println("Patients sorted by surname:");
                    hospitalSystem.displayAllPatients();
                    break;
                case 4:
                    hospitalSystem.sortPatientsById();
                    System.out.println("Patients sorted by Patient ID:");
                    hospitalSystem.displayAllPatients();
                    break;
                case 5:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please select an option between 1 and 5.");
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n--- Register New Patient ---");
        String patientId = getStringInput("Enter Patient ID: ");
        String firstName = getStringInput("Enter First Name: ");
        String lastName = getStringInput("Enter Last Name: ");
        int age = getIntInput("Enter Age: ");
        String gender = getStringInput("Enter Gender: ");
        String medicalCondition = getStringInput("Enter Medical Condition: ");

        System.out.println("Select Patient Category:");
        System.out.println("1. Inpatient");
        System.out.println("2. Outpatient");
        System.out.println("3. Emergency");
        int categoryChoice = getIntInput("Enter choice: ");

        try {
            Patient patient;
            if (categoryChoice == 1) {
                int wardNumber = getIntInput("Enter Ward Number: ");
                patient = new Inpatient(patientId, firstName, lastName, age, gender, medicalCondition, wardNumber);
            } else if (categoryChoice == 2) {
                patient = new Patient(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.OUTPATIENT);
            } else if (categoryChoice == 3) {
                patient = new Patient(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.EMERGENCY);
            } else {
                System.out.println("Invalid category choice. Registration cancelled.");
                return;
            }
            hospitalSystem.registerPatient(patient);
            System.out.println("Patient registered successfully.");
        } catch (DuplicatePatientIdException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        String patientId = getStringInput("Enter Patient ID to search: ");
        try {
            Patient patient = hospitalSystem.searchPatient(patientId);
            System.out.println("Patient found:");
            patient.displayDetails();
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updatePatient() {
        String patientId = getStringInput("Enter Patient ID to update: ");
        try {
            Patient existing = hospitalSystem.searchPatient(patientId);
            System.out.println("Current details:");
            existing.displayDetails();

            String firstName = getStringInput("Enter new First Name: ");
            String lastName = getStringInput("Enter new Last Name: ");
            int age = getIntInput("Enter new Age: ");
            String gender = getStringInput("Enter new Gender: ");
            String medicalCondition = getStringInput("Enter new Medical Condition: ");

            hospitalSystem.updatePatient(patientId, firstName, lastName, age, gender, medicalCondition);
            System.out.println("Patient details updated successfully.");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deletePatient() {
        String patientId = getStringInput("Enter Patient ID to delete: ");
        try {
            hospitalSystem.deletePatient(patientId);
            System.out.println("Patient deleted successfully.");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void allocateBed() {
        String patientId = getStringInput("Enter Inpatient's Patient ID: ");
        String bedNumber = getStringInput("Enter Bed Number (e.g. B07), or leave blank for next available: ");
        try {
            String allocated = hospitalSystem.allocateBed(patientId, bedNumber);
            System.out.println("Bed " + allocated + " allocated to patient " + patientId + ".");
        } catch (PatientNotFoundException | InvalidPatientCategoryException | BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void releaseBed() {
        String bedNumber = getStringInput("Enter Bed Number to release (e.g. B07): ");
        try {
            hospitalSystem.releaseBed(bedNumber);
            System.out.println("Bed " + bedNumber + " released successfully.");
        } catch (BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }


    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static String getStringInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }
}