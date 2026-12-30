package com.stockTrack.backend.service;

// low stock and expiry alerts

import com.stockTrack.backend.dto.LowStockAlertDto;
import com.stockTrack.backend.dto.NearExpiryAlertDto;
import com.stockTrack.backend.entity.Product;
import com.stockTrack.backend.entity.WarehouseStock;
import com.stockTrack.backend.exception.BadRequestException;
import com.stockTrack.backend.repository.WarehouseStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final WarehouseStockRepository stockRepository;

    public List<LowStockAlertDto> getLowStockAlerts() {
        LocalDate today = LocalDate.now();
        List<Object[]> rows = stockRepository.findLowStockProducts(today);
        List<LowStockAlertDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            Product product = (Product) row[0];
            long totalStock = ((Number) row[1]).longValue();
            result.add(new LowStockAlertDto(product, totalStock));
        }
        return result;
    }

    public List<NearExpiryAlertDto> getNearExpiryAlerts(int days) {
        if (days < 1 || days > 365) {
            throw new BadRequestException("Days window must be between 1 and 365");
        }
        LocalDate today = LocalDate.now();
        LocalDate cutoff = today.plusDays(days);
        return stockRepository.findNearExpiry(today, cutoff).stream()
                .map(stock -> toExpiryDto(stock, today))
                .toList();
    }

    public List<NearExpiryAlertDto> getExpiredAlerts() {
        LocalDate today = LocalDate.now();
        return stockRepository.findExpired(today).stream()
                .map(stock -> toExpiryDto(stock, today))
                .toList();
    }

    private NearExpiryAlertDto toExpiryDto(WarehouseStock stock, LocalDate today) {
        long daysUntil = ChronoUnit.DAYS.between(today, stock.getBatch().getExpiryDate());
        return new NearExpiryAlertDto(
                stock.getId(),
                stock.getBatch().getBatchNumber(),
                stock.getBatch().getExpiryDate(),
                stock.getQuantity(),
                stock.getBatch().getProduct().getId(),
                stock.getBatch().getProduct().getName(),
                stock.getBatch().getProduct().getSku(),
                stock.getWarehouse().getId(),
                stock.getWarehouse().getName(),
                daysUntil
        );
    }
}
