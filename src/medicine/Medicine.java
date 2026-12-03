package medicine;

import java.util.ArrayList;
import java.util.List;

public class Medicine {

    private String medicineId;
    private String medicineName;
    private String category;
    private String person;
    private int quantity;
    private String expiryDate;
    private String storageLocation;
    private int remainingQuantity;
    private String purchaseDate;
    private String prescriptionType;
    private String notes;
    private String refillDate;

    public Medicine(String medicineId, String medicineName,
                    String category, String person,
                    int quantity, String expiryDate,
                    String storageLocation) {

        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.category = category;
        this.person = person;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.expiryDate = expiryDate;
        this.storageLocation = storageLocation;
    }

    public Medicine(String medicineId, String medicineName,
                    String category, String person,
                    int quantity, int remainingQuantity,
                    String purchaseDate, String expiryDate,
                    String storageLocation, String prescriptionType,
                    String notes, String refillDate) {
        this(medicineId, medicineName, category, person, quantity,
                expiryDate, storageLocation);
        this.remainingQuantity = remainingQuantity;
        this.purchaseDate = purchaseDate;
        this.prescriptionType = prescriptionType;
        this.notes = notes;
        this.refillDate = refillDate;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getCategory() {
        return category;
    }

    public String getPerson() {
        return person;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public String getPrescriptionType() {
        return prescriptionType;
    }

    public String getNotes() {
        return notes;
    }

    public String getRefillDate() {
        return refillDate;
    }

    @Override
    public String toString() {
        return "Medicine ID: " + medicineId +
                "\nMedicine Name: " + medicineName +
                "\nCategory: " + category +
                "\nPerson: " + person +
                "\nQuantity: " + quantity +
                "\nRemaining Quantity: " + remainingQuantity +
                "\nPurchase Date: " + purchaseDate +
                "\nExpiry Date: " + expiryDate +
                "\nStorage Location: " + storageLocation +
                "\nPrescription: " + prescriptionType +
                "\nNotes: " + notes +
                "\nRefill Date: " + refillDate;
    }
}