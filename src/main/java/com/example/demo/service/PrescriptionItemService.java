
package com.example.demo.service;

import com.example.demo.models.PrescriptionItem;
import com.example.demo.repository.PrescriptionItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PrescriptionItemService {

    private final PrescriptionItemRepository repository;

    public PrescriptionItemService(PrescriptionItemRepository repository) {
        this.repository = repository;
    }

    public List<PrescriptionItem> getAllItems() {
        return repository.findAll();
    }

    public List<PrescriptionItem> getItemsByPrescriptionId(Long prescriptionId) {
        return repository.findByPrescriptionId(prescriptionId);
    }

    public PrescriptionItem getItemById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Prescription item not found: " + id));
    }

    public PrescriptionItem createItem(PrescriptionItem item) {
        return repository.save(item);
    }

    public PrescriptionItem updateItem(Long id, PrescriptionItem updatedItem) {
        PrescriptionItem item = getItemById(id);

        item.setPrescriptionId(updatedItem.getPrescriptionId());
        item.setMedication(updatedItem.getMedication());
        item.setDosage(updatedItem.getDosage());
        item.setInstructions(updatedItem.getInstructions());

        return repository.save(item);
    }

    public void deleteItem(Long id) {
        PrescriptionItem item = getItemById(id);
        repository.delete(item);
    }
}
