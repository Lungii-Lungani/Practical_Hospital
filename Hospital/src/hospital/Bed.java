package hospital;

public class Bed {

    private final String bedNumber;
    private boolean occupied;
    private Inpatient patient;

    public Bed(String bedNumber) {
        this.bedNumber = bedNumber;
        this.occupied = false;
        this.patient = null;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public Inpatient getPatient() {
        return patient;
    }

    public void occupy(Inpatient patient) {
        this.patient = patient;
        this.occupied = true;
        patient.setBedNumber(this.bedNumber);
    }

    public void release() {
        if (this.patient != null) {
            this.patient.setBedNumber(null);
        }
        this.patient = null;
        this.occupied = false;
    }

    @Override
    public String toString() {
        return bedNumber + (occupied ? " [Occupied - " + patient.getPatientId() + "]" : " [Available]");
    }
}