package hospital;

import hospital.exceptions.BedNotAvailableException;
import hospital.exceptions.DuplicatePatientIdException;
import hospital.exceptions.InvalidPatientCategoryException;
import hospital.exceptions.PatientNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HospitalSystem {

    private final ArrayList<Patient> patients;
    private final Ward ward;

    public HospitalSystem() {
        this.patients = new ArrayList<>();
        this.ward = new Ward();
    }

    public void registerPatient(Patient patient) throws DuplicatePatientIdException {
        if (findPatientById(patient.getPatientId()) != null) {
            throw new DuplicatePatientIdException(
                    "A patient with ID '" + patient.getPatientId() + "' is already registered.");
        }
        patients.add(patient);
    }

    public Patient searchPatient(String patientId) throws PatientNotFoundException {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            throw new PatientNotFoundException("No patient found with ID '" + patientId + "'.");
        }
        return patient;
    }

    private Patient findPatientById(String patientId) {
        if (patientId == null) {
            return null;
        }
        for (Patient p : patients) {
            if (p.getPatientId().equalsIgnoreCase(patientId.trim())) {
                return p;
            }
        }
        return null;
    }


    public void updatePatient(String patientId, String firstName, String lastName, int age,
            String gender, String medicalCondition) throws PatientNotFoundException {
        Patient patient = searchPatient(patientId);
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setMedicalCondition(medicalCondition);
    }


    public void deletePatient(String patientId) throws PatientNotFoundException {
        Patient patient = searchPatient(patientId);
        if (patient instanceof Inpatient) {
            Inpatient inpatient = (Inpatient) patient;
            if (inpatient.hasBedAllocated()) {
                try {
                    ward.releaseBed(inpatient.getBedNumber());
                } catch (BedNotAvailableException e) {
                    // Bed state and patient state disagree; ignore and continue removal.
                }
            }
        }
        patients.remove(patient);
    }

    public void displayAllPatients() {
        System.out.println("=================== ALL PATIENTS ===================");
        if (patients.isEmpty()) {
            System.out.println("No patients are currently registered.");
            return;
        }
        for (Patient p : patients) {
            p.displayDetails();
        }
        System.out.println("=====================================================");
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public int getPatientCount() {
        return patients.size();
    }

    // ----------------- Feature 2: Bed Management -----------------

    /**
     * Allocates a bed to an inpatient. If bedNumber is null/blank, the
     * next available bed is used automatically.
     */
    public String allocateBed(String patientId, String bedNumber)
            throws PatientNotFoundException, InvalidPatientCategoryException, BedNotAvailableException {
        Patient patient = searchPatient(patientId);
        if (!(patient instanceof Inpatient)) {
            throw new InvalidPatientCategoryException(
                    "Only Inpatients may be allocated a bed. Patient '" + patientId
                    + "' is registered as " + patient.getCategory().getDisplayName() + ".");
        }
        Inpatient inpatient = (Inpatient) patient;
        if (inpatient.hasBedAllocated()) {
            throw new BedNotAvailableException(
                    "Patient '" + patientId + "' already occupies bed " + inpatient.getBedNumber() + ".");
        }
        if (bedNumber == null || bedNumber.trim().isEmpty()) {
            return ward.allocateNextAvailableBed(inpatient);
        } else {
            ward.allocateBed(bedNumber, inpatient);
            return bedNumber;
        }
    }

    public void releaseBed(String bedNumber) throws BedNotAvailableException {
        ward.releaseBed(bedNumber);
    }

    public Ward getWard() {
        return ward;
    }

    // ----------------- Feature 3: Reports -----------------

    public void displayPatientReport() {
        displayAllPatients();
    }

    public void displayBedOccupancyReport() {
        System.out.println("=================== BED OCCUPANCY REPORT ===================");
        System.out.println("Total registered patients : " + patients.size());
        System.out.println("Total occupied beds        : " + ward.getOccupiedBedCount());
        System.out.println("Total available beds       : " + ward.getAvailableBedCount());
        System.out.printf("Ward occupancy percentage   : %.2f%%%n", ward.getOccupancyPercentage());
        System.out.println("==============================================================");
    }

    /**
     * Sorts registered patients by surname (last name) alphabetically.
     */
    public void sortPatientsBySurname() {
        Collections.sort(patients, Comparator.comparing(Patient::getLastName, String.CASE_INSENSITIVE_ORDER));
    }

    /**
     * Sorts registered patients by Patient ID alphabetically.
     */
    public void sortPatientsById() {
        Collections.sort(patients, Comparator.comparing(Patient::getPatientId, String.CASE_INSENSITIVE_ORDER));
    }
}