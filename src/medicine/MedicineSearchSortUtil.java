package medicine;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MedicineSearchSortUtil {

    private static final DateTimeFormatter EXPIRY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private MedicineSearchSortUtil() {
    }

    public static void insertionSortByName(List<Medicine> medicines) {
        for (int i = 1; i < medicines.size(); i++) {
            Medicine current = medicines.get(i);
            int position = i - 1;
            while (position >= 0
                    && compareNames(medicines.get(position), current) > 0) {
                medicines.set(position + 1, medicines.get(position));
                position--;
            }
            medicines.set(position + 1, current);
        }
    }

    public static void insertionSortByExpiry(List<Medicine> medicines) {
        for (int i = 1; i < medicines.size(); i++) {
            Medicine current = medicines.get(i);
            LocalDate currentExpiry = parseExpiryDate(current);
            int position = i - 1;
            while (position >= 0
                    && parseExpiryDate(medicines.get(position)).isAfter(currentExpiry)) {
                medicines.set(position + 1, medicines.get(position));
                position--;
            }
            medicines.set(position + 1, current);
        }
    }

    public static int binarySearchByName(List<Medicine> medicines, String targetName) {
        int low = 0;
        int high = medicines.size() - 1;

        while (low <= high) {
            int middle = low + (high - low) / 2;
            int comparison = medicines.get(middle).getMedicineName()
                    .compareToIgnoreCase(targetName);
            if (comparison == 0) {
                return middle;
            }
            if (comparison < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return -1;
    }

    public static List<Medicine> searchContainsIgnoreCase(
            List<Medicine> medicines, String searchText) {
        String query = searchText.toLowerCase(Locale.ROOT);
        List<Medicine> matches = new ArrayList<>();

        for (Medicine medicine : medicines) {
            if (containsIgnoreCase(medicine.getMedicineName(), query)
                    || containsIgnoreCase(medicine.getCategory(), query)
                    || containsIgnoreCase(medicine.getPerson(), query)
                    || containsIgnoreCase(medicine.getStorageLocation(), query)) {
                matches.add(medicine);
            }
        }
        return matches;
    }

    private static int compareNames(Medicine first, Medicine second) {
        return first.getMedicineName().compareToIgnoreCase(second.getMedicineName());
    }

    private static boolean containsIgnoreCase(String value, String lowerCaseQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerCaseQuery);
    }

    private static LocalDate parseExpiryDate(Medicine medicine) {
        String expiryDate = medicine.getExpiryDate();
        if (expiryDate == null) {
            throw new IllegalArgumentException(
                    "Invalid expiry date for " + medicine.getMedicineName()
                            + ". Expected format: dd-MM-yyyy.");
        }
        try {
            return LocalDate.parse(expiryDate, EXPIRY_DATE_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Invalid expiry date for " + medicine.getMedicineName()
                            + ". Expected format: dd-MM-yyyy.",
                    exception);
        }
    }
}