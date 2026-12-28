package com.stockTrack.backend.service;

import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import com.stockTrack.backend.repository.WarehouseRepository;
import com.stockTrack.backend.repository.ProductBatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseStockService {

    @Autowired
    private WarehouseStockRepository stockRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private ProductBatchRepository batchRepository;

    public WarehouseStock addStock(WarehouseStock stock) {

        Long warehouseId = stock.getWarehouse().getId();
        Long batchId = stock.getBatch().getId();

        stock.setWarehouse(warehouseRepository.findById(warehouseId).orElse(null));
        stock.setBatch(batchRepository.findById(batchId).orElse(null));

        return stockRepository.save(stock);
    }

    public List<WarehouseStock> getAllStock() {
        return stockRepository.findAll();
    }

    public WarehouseStock getStockById(Long id) {
        return stockRepository.findById(id).orElse(null);
    }

    public WarehouseStock updateStock(Long id, WarehouseStock stock) {

        WarehouseStock existing = stockRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setQuantity(stock.getQuantity());

            return stockRepository.save(existing);
        }

        return null;
    }

    public void deleteStock(Long id) {
        stockRepository.deleteById(id);
    }
}