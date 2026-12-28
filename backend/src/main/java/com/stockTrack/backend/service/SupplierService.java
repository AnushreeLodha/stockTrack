package com.stockTrack.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.stockTrack.backend.entity.Supplier;
import com.stockTrack.backend.repository.SupplierRepository;

import java.util.List;

@Service
public class SupplierService {

    @Autowired
    SupplierRepository repository;

    public Supplier addSupplier(Supplier supplier) {
        return repository.save(supplier);
    }

    public List<Supplier> getAllSuppliers() {
        return repository.findAll();
    }

    public Supplier getSupplierById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setName(supplier.getName());
            existing.setContactPerson(supplier.getContactPerson());
            existing.setEmail(supplier.getEmail());
            existing.setPhone(supplier.getPhone());
            existing.setAddress(supplier.getAddress());

            return repository.save(existing);
        }

        return null;
    }

    public void deleteSupplier(Long id) {
        repository.deleteById(id);
    }
}