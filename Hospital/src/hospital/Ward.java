package hospital;

import hospital.exceptions.BedNotAvailableException;

public class Ward {

    public static final int ROWS = 4;
    public static final int COLS = 5;
    public static final int TOTAL_BEDS = ROWS * COLS;

    private final Bed[][] beds;

    public Ward() {
        beds = new Bed[ROWS][COLS];
        int bedCounter = 1;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                String bedNumber = String.format("B%02d", bedCounter);
                beds[row][col] = new Bed(bedNumber);
                bedCounter++;
            }
        }
    }

    private Bed findBed(String bedNumber) {
        if (bedNumber == null) {
            return null;
        }
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (beds[row][col].getBedNumber().equalsIgnoreCase(bedNumber.trim())) {
                    return beds[row][col];
                }
            }
        }
        return null;
    }

    public void allocateBed(String bedNumber, Inpatient patient) throws BedNotAvailableException {
        Bed bed = findBed(bedNumber);
        if (bed == null) {
            throw new BedNotAvailableException("Bed " + bedNumber + " does not exist in this ward.");
        }
        if (bed.isOccupied()) {
            throw new BedNotAvailableException("Bed " + bedNumber + " is already occupied.");
        }
        bed.occupy(patient);
    }

    public String allocateNextAvailableBed(Inpatient patient) throws BedNotAvailableException {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (!beds[row][col].isOccupied()) {
                    beds[row][col].occupy(patient);
                    return beds[row][col].getBedNumber();
                }
            }
        }
        throw new BedNotAvailableException("No beds are available in the ward. All " + TOTAL_BEDS + " beds are occupied.");
    }


    public void releaseBed(String bedNumber) throws BedNotAvailableException {
        Bed bed = findBed(bedNumber);
        if (bed == null) {
            throw new BedNotAvailableException("Bed " + bedNumber + " does not exist in this ward.");
        }
        if (!bed.isOccupied()) {
            throw new BedNotAvailableException("Bed " + bedNumber + " is already available.");
        }
        bed.release();
    }

    public void displayWardLayout() {
        System.out.println("=================== WARD LAYOUT ===================");
        for (int row = 0; row < ROWS; row++) {
            StringBuilder line = new StringBuilder();
            for (int col = 0; col < COLS; col++) {
                Bed bed = beds[row][col];
                String status = bed.isOccupied() ? "X" : "O";
                line.append(String.format("[%s:%s] ", bed.getBedNumber(), status));
            }
            System.out.println(line.toString());
        }
        System.out.println("Legend: O = Available, X = Occupied");
        System.out.println("====================================================");
    }

    /**
     * Displays all currently available beds.
     */
    public void displayAvailableBeds() {
        System.out.println("----- Available Beds -----");
        boolean any = false;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (!beds[row][col].isOccupied()) {
                    System.out.println(beds[row][col]);
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No beds are currently available.");
        }
    }

    public void displayOccupiedBeds() {
        System.out.println("----- Occupied Beds -----");
        boolean any = false;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (beds[row][col].isOccupied()) {
                    System.out.println(beds[row][col]);
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No beds are currently occupied.");
        }
    }

    public int getAvailableBedCount() {
        int count = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (!beds[row][col].isOccupied()) {
                    count++;
                }
            }
        }
        return count;
    }

    public int getOccupiedBedCount() {
        return TOTAL_BEDS - getAvailableBedCount();
    }

    public double getOccupancyPercentage() {
        return (getOccupiedBedCount() / (double) TOTAL_BEDS) * 100.0;
    }

    public Bed[][] getBeds() {
        return beds;
    }
}