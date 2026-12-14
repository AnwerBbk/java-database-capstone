
package com.example.demo.controller;

import com.example.demo.models.PrescriptionItem;
import com.example.demo.service.PrescriptionItemService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescription-items")
public class PrescriptionItemController {

    private final PrescriptionItemService service;

    public PrescriptionItemController(PrescriptionItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<PrescriptionItem> getAllItems() {
        return service.getAllItems();
    }

    @GetMapping("/{id}")
    public PrescriptionItem getItemById(@PathVariable Long id) {
        return service.getItemById(id);
    }

    @GetMapping("/prescription/{prescriptionId}")
    public List<PrescriptionItem> getItemsByPrescriptionId(
            @PathVariable Long prescriptionId) {
        return service.getItemsByPrescriptionId(prescriptionId);
    }

    @PostMapping
    public PrescriptionItem createItem(@RequestBody PrescriptionItem item) {
        return service.createItem(item);
    }

    @PutMapping("/{id}")
    public PrescriptionItem updateItem(
            @PathVariable Long id,
            @RequestBody PrescriptionItem item) {
        return service.updateItem(id, item);
    }

    @DeleteMapping("/{id}")
    public void deleteItem(@PathVariable Long id) {
        service.deleteItem(id);
    }
}
