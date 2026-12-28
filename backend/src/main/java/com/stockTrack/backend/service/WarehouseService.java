package com.stockTrack.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.stockTrack.backend.entity.Warehouse;
import com.stockTrack.backend.repository.WarehouseRepository;

import java.util.List;

@Service
public class WarehouseService {

    @Autowired
    WarehouseRepository repository;

    public Warehouse addWarehouse(Warehouse warehouse) {
        return repository.save(warehouse);
    }

    public List<Warehouse> getAllWarehouses() {
        return repository.findAll();
    }

    public Warehouse getWarehouseById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Warehouse updateWarehouse(Long id, Warehouse warehouse) {
        Warehouse existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setName(warehouse.getName());
            existing.setLocation(warehouse.getLocation());
            existing.setAddress(warehouse.getAddress());
            existing.setContactPerson(warehouse.getContactPerson());
            existing.setPhone(warehouse.getPhone());

            return repository.save(existing);
        }

        return null;
    }

    public void deleteWarehouse(Long id) {
        repository.deleteById(id);
    }
}