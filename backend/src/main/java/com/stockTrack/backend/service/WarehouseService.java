package com.stockTrack.backend.service;

// warehouse logic

import com.stockTrack.backend.entity.Warehouse;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository repository;

    public Warehouse addWarehouse(Warehouse warehouse) {
        return repository.save(warehouse);
    }

    public Page<Warehouse> getWarehouses(String search, Pageable pageable) {
        return repository.search(search, pageable);
    }

    public Warehouse getWarehouseById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: " + id));
    }

    public Warehouse updateWarehouse(Long id, Warehouse warehouse) {
        Warehouse existing = getWarehouseById(id);
        existing.setName(warehouse.getName());
        existing.setLocation(warehouse.getLocation());
        existing.setAddress(warehouse.getAddress());
        existing.setContactPerson(warehouse.getContactPerson());
        existing.setPhone(warehouse.getPhone());
        return repository.save(existing);
    }

    public void deleteWarehouse(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Warehouse not found: " + id);
        }
        repository.deleteById(id);
    }
}
