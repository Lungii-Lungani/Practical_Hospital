package hospital;

import hospital.exceptions.BedNotAvailableException;
import hospital.exceptions.DuplicatePatientIdException;
import hospital.exceptions.InvalidPatientCategoryException;
import hospital.exceptions.PatientNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HospitalSystemTest {

    private HospitalSystem hospitalSystem;

    @BeforeEach
    public void setUp() {
        hospitalSystem = new HospitalSystem();
    }

    @Test
    public void testRegisterPatient() throws DuplicatePatientIdException {
        Patient patient = new Patient("P001", "John", "Smith", 45, "Male", "Flu", PatientCategory.OUTPATIENT);
        hospitalSystem.registerPatient(patient);

        assertEquals(1, hospitalSystem.getPatientCount());
        assertTrue(hospitalSystem.getPatients().contains(patient));
    }

    @Test
    public void testPreventDuplicatePatientIds() throws DuplicatePatientIdException {
        Patient patient1 = new Patient("P001", "John", "Smith", 45, "Male", "Flu", PatientCategory.OUTPATIENT);
        Patient patient2 = new Patient("P001", "Jane", "Doe", 30, "Female", "Cold", PatientCategory.EMERGENCY);

        hospitalSystem.registerPatient(patient1);

        assertThrows(
                DuplicatePatientIdException.class,
                () -> hospitalSystem.registerPatient(patient2)
        );
    }

    @Test
    public void testSearchPatient() throws DuplicatePatientIdException, PatientNotFoundException {
        Patient patient = new Patient("P002", "Alice", "Walker", 29, "Female", "Asthma", PatientCategory.OUTPATIENT);
        hospitalSystem.registerPatient(patient);

        Patient found = hospitalSystem.searchPatient("P002");
        assertNotNull(found);
        assertEquals("Alice", found.getFirstName());
        assertEquals("Walker", found.getLastName());
    }

    @Test
    public void testSearchPatientNotFound() {
        assertThrows(
                PatientNotFoundException.class,
                () -> hospitalSystem.searchPatient("DOES_NOT_EXIST")
        );
    }

    @Test
    public void testUpdatePatientDetails() throws DuplicatePatientIdException, PatientNotFoundException {
        Patient patient = new Patient("P003", "Bob", "Jones", 50, "Male", "Diabetes", PatientCategory.OUTPATIENT);
        hospitalSystem.registerPatient(patient);

        hospitalSystem.updatePatient("P003", "Robert", "Jones", 51, "Male", "Type 2 Diabetes");

        Patient updated = hospitalSystem.getPatients().get(0);
        assertEquals("Robert", updated.getFirstName());
        assertEquals(51, updated.getAge());
        assertEquals("Type 2 Diabetes", updated.getMedicalCondition());
    }

    @Test
    public void testDeletePatient() throws DuplicatePatientIdException, PatientNotFoundException {
        Patient patient = new Patient("P004", "Carla", "Nkosi", 34, "Female", "Migraine", PatientCategory.EMERGENCY);
        hospitalSystem.registerPatient(patient);

        hospitalSystem.deletePatient("P004");

        assertEquals(0, hospitalSystem.getPatientCount());
    }

    @Test
    public void testAllocateBed() throws DuplicatePatientIdException, PatientNotFoundException,
            InvalidPatientCategoryException, BedNotAvailableException {
        Inpatient inpatient = new Inpatient("P005", "David", "Brown", 60, "Male", "Surgery Recovery", 1);
        hospitalSystem.registerPatient(inpatient);

        String allocatedBed = hospitalSystem.allocateBed("P005", "B01");

        assertEquals("B01", allocatedBed);
        assertTrue(inpatient.hasBedAllocated());
        assertEquals(1, hospitalSystem.getWard().getOccupiedBedCount());
    }

    @Test
    public void testReleaseBed() throws DuplicatePatientIdException, PatientNotFoundException,
            InvalidPatientCategoryException, BedNotAvailableException {
        Inpatient inpatient = new Inpatient("P006", "Emma", "White", 40, "Female", "Pneumonia", 1);
        hospitalSystem.registerPatient(inpatient);
        hospitalSystem.allocateBed("P006", "B02");

        hospitalSystem.releaseBed("B02");

        assertFalse(inpatient.hasBedAllocated());
        assertEquals(0, hospitalSystem.getWard().getOccupiedBedCount());
    }

    @Test
    public void testPreventAllocatingOccupiedBed() throws DuplicatePatientIdException, PatientNotFoundException,
            InvalidPatientCategoryException, BedNotAvailableException {
        Inpatient inpatient1 = new Inpatient("P007", "Frank", "Green", 55, "Male", "Fracture", 1);
        Inpatient inpatient2 = new Inpatient("P008", "Grace", "Black", 62, "Female", "Fracture", 1);
        hospitalSystem.registerPatient(inpatient1);
        hospitalSystem.registerPatient(inpatient2);

        hospitalSystem.allocateBed("P007", "B03");

        assertThrows(
                BedNotAvailableException.class,
                () -> hospitalSystem.allocateBed("P008", "B03")
        );
    }

    @Test
    public void testPreventAllocationWhenWardFull() throws DuplicatePatientIdException, PatientNotFoundException,
            InvalidPatientCategoryException, BedNotAvailableException {

        for (int i = 1; i <= Ward.TOTAL_BEDS; i++) {
            Inpatient inpatient = new Inpatient("F" + i, "First" + i, "Last" + i, 30, "Male", "Condition", 1);
            hospitalSystem.registerPatient(inpatient);
            hospitalSystem.allocateBed("F" + i, null);
        }

        assertEquals(Ward.TOTAL_BEDS, hospitalSystem.getWard().getOccupiedBedCount());

        Inpatient overflow = new Inpatient("OVERFLOW", "Extra", "Patient", 30, "Male", "Condition", 1);
        hospitalSystem.registerPatient(overflow);

        assertThrows(
                BedNotAvailableException.class,
                () -> hospitalSystem.allocateBed("OVERFLOW", null)
        );
    }

    @Test
    public void testPreventBedAllocationForNonInpatient() throws DuplicatePatientIdException,
            PatientNotFoundException, InvalidPatientCategoryException, BedNotAvailableException {
        Patient outpatient = new Patient("P009", "Helen", "Moyo", 28, "Female", "Checkup", PatientCategory.OUTPATIENT);
        hospitalSystem.registerPatient(outpatient);

        assertThrows(
                InvalidPatientCategoryException.class,
                () -> hospitalSystem.allocateBed("P009", "B04")
        );
    }

    @Test
    public void testSortPatientsBySurname() throws DuplicatePatientIdException {
        hospitalSystem.registerPatient(new Patient("P010", "Zoe", "Adams", 25, "Female", "Flu", PatientCategory.OUTPATIENT));
        hospitalSystem.registerPatient(new Patient("P011", "Amy", "Zulu", 26, "Female", "Cold", PatientCategory.OUTPATIENT));
        hospitalSystem.registerPatient(new Patient("P012", "Ben", "Moyo", 27, "Male", "Cough", PatientCategory.OUTPATIENT));

        hospitalSystem.sortPatientsBySurname();

        assertEquals("Adams", hospitalSystem.getPatients().get(0).getLastName());
        assertEquals("Moyo", hospitalSystem.getPatients().get(1).getLastName());
        assertEquals("Zulu", hospitalSystem.getPatients().get(2).getLastName());
    }

    @Test
    public void testSortPatientsById() throws DuplicatePatientIdException {
        hospitalSystem.registerPatient(new Patient("P020", "Zoe", "Adams", 25, "Female", "Flu", PatientCategory.OUTPATIENT));
        hospitalSystem.registerPatient(new Patient("P002", "Amy", "Zulu", 26, "Female", "Cold", PatientCategory.OUTPATIENT));
        hospitalSystem.registerPatient(new Patient("P015", "Ben", "Moyo", 27, "Male", "Cough", PatientCategory.OUTPATIENT));

        hospitalSystem.sortPatientsById();

        assertEquals("P002", hospitalSystem.getPatients().get(0).getPatientId());
        assertEquals("P015", hospitalSystem.getPatients().get(1).getPatientId());
        assertEquals("P020", hospitalSystem.getPatients().get(2).getPatientId());
    }
}