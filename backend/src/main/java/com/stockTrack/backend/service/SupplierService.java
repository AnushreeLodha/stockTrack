package com.stockTrack.backend.service;

// supplier logic

import com.stockTrack.backend.entity.Supplier;
import com.stockTrack.backend.exception.ResourceNotFoundException;
import com.stockTrack.backend.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository repository;

    public Supplier addSupplier(Supplier supplier) {
        return repository.save(supplier);
    }

    public Page<Supplier> getSuppliers(String search, Pageable pageable) {
        return repository.search(search, pageable);
    }

    public Supplier getSupplierById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
    }

    public Supplier updateSupplier(Long id, Supplier supplier) {
        Supplier existing = getSupplierById(id);
        existing.setName(supplier.getName());
        existing.setContactPerson(supplier.getContactPerson());
        existing.setEmail(supplier.getEmail());
        existing.setPhone(supplier.getPhone());
        existing.setAddress(supplier.getAddress());
        return repository.save(existing);
    }

    public void deleteSupplier(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier not found: " + id);
        }
        repository.deleteById(id);
    }
}
