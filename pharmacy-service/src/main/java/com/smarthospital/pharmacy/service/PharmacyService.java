package com.smarthospital.pharmacy.service;

import com.smarthospital.pharmacy.entity.Medicine;
import com.smarthospital.pharmacy.entity.Prescription;
import com.smarthospital.pharmacy.pattern.StockObserver;
import com.smarthospital.pharmacy.repository.MedicineRepository;
import com.smarthospital.pharmacy.repository.PrescriptionRepository;
import com.smarthospital.common.exception.BusinessException;
import com.smarthospital.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PharmacyService {

    private final MedicineRepository medicineRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final List<StockObserver> stockObservers;
    private final int lowStockThreshold;

    public PharmacyService(
            MedicineRepository medicineRepository,
            PrescriptionRepository prescriptionRepository,
            List<StockObserver> stockObservers,
            @Value("${pharmacy.low-stock-threshold:10}") int lowStockThreshold) {
        this.medicineRepository = medicineRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.stockObservers = stockObservers;
        this.lowStockThreshold = lowStockThreshold;
    }

    @Transactional
    public Medicine addMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    public List<Medicine> getInventory() {
        return medicineRepository.findAll();
    }

    public List<Medicine> getLowStock() {
        return medicineRepository.findByStockQuantityLessThanEqual(lowStockThreshold);
    }

    @Transactional
    public Prescription validatePrescription(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));

        Medicine medicine = medicineRepository.findBySku(prescription.getMedicineSku())
                .orElseThrow(() -> new BusinessException("Medicine not found: " + prescription.getMedicineSku()));

        if (medicine.isPrescriptionRequired() && prescription.getDoctorId() == null) {
            throw new BusinessException("Doctor authorization required");
        }
        if (medicine.getStockQuantity() < prescription.getQuantity()) {
            throw new BusinessException("Insufficient stock for " + medicine.getName());
        }

        prescription.setValidated(true);
        return prescriptionRepository.save(prescription);
    }

    @Transactional
    public Prescription dispense(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));

        if (!prescription.isValidated()) {
            throw new BusinessException("Prescription must be validated first");
        }

        Medicine medicine = medicineRepository.findBySku(prescription.getMedicineSku())
                .orElseThrow(() -> new BusinessException("Medicine not found"));

        medicine.setStockQuantity(medicine.getStockQuantity() - prescription.getQuantity());
        medicineRepository.save(medicine);

        if (medicine.getStockQuantity() <= medicine.getReorderLevel()) {
            notifyLowStock(medicine);
        }

        prescription.setDispensed(true);
        return prescriptionRepository.save(prescription);
    }

    @Transactional
    public Prescription createPrescription(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    @Scheduled(cron = "0 0 6 * * *")
    public void checkStockLevels() {
        medicineRepository.findByStockQuantityLessThanEqual(lowStockThreshold)
                .forEach(this::notifyLowStock);
    }

    private void notifyLowStock(Medicine medicine) {
        stockObservers.forEach(o -> o.onLowStock(
                medicine.getSku(),
                medicine.getName(),
                medicine.getStockQuantity(),
                medicine.getReorderLevel()));
    }
}
