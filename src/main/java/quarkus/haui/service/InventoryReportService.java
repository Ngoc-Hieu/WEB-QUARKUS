package quarkus.haui.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.dto.InventoryReportDto;
import quarkus.haui.dto.InventoryReportSummaryDto;
import quarkus.haui.dto.StockCheckItemDto;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.repository.InventoryReportRepository;
import quarkus.haui.repository.InventoryRepository;

@ApplicationScoped
public class InventoryReportService {

    private static final int DEFAULT_ALERT_DAYS = 30;

    private final InventoryReportRepository reportRepo;
    private final InventoryRepository inventoryRepo;

    public InventoryReportService(InventoryReportRepository reportRepo,
            InventoryRepository inventoryRepo) {
        this.reportRepo = reportRepo;
        this.inventoryRepo = inventoryRepo;
    }

    public InventoryReportSummaryDto buildReport(String keyword,
            String stockFilter,
            String expiryFilter,
            Integer alertDays) {
        LocalDate today = LocalDate.now();
        int days = (alertDays != null && alertDays > 0) ? alertDays : DEFAULT_ALERT_DAYS;
        LocalDate alertDate = today.plusDays(days);

        // Lấy danh sách lọc
        List<Inventory> filtered = reportRepo.search(
                normalize(keyword),
                normalize(stockFilter),
                normalize(expiryFilter),
                today, alertDate);

        List<InventoryReportDto> items = filtered.stream()
                .map(inv -> toReportDto(inv, today, alertDate))
                .collect(Collectors.toList());

        List<Inventory> all = reportRepo.findAllWithMedicine();
        long lowStockCount = all.stream().filter(i -> isLow(i)).count();
        long excessStockCount = all.stream().filter(i -> isExcess(i)).count();
        long expiredCount = all.stream().filter(i -> isExpired(i, today)).count();
        long expiringCount = all.stream().filter(i -> isExpiring(i, today, alertDate)).count();

        BigDecimal totalValue = all.stream()
                .map(i -> {
                    BigDecimal price = i.getMedicine() != null ? i.getMedicine().getSellPrice() : BigDecimal.ZERO;
                    if (price == null)
                        price = BigDecimal.ZERO;
                    int qty = i.getQuantity() != null ? i.getQuantity() : 0;
                    return price.multiply(BigDecimal.valueOf(qty));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        InventoryReportSummaryDto summary = new InventoryReportSummaryDto();
        summary.setItems(items);
        summary.setTotalItems(all.size());
        summary.setLowStockCount(lowStockCount);
        summary.setExcessStockCount(excessStockCount);
        summary.setExpiredCount(expiredCount);
        summary.setExpiringCount(expiringCount);
        summary.setTotalExpiryWarning(expiredCount + expiringCount);
        summary.setTotalInventoryValue(totalValue);
        summary.setKeyword(keyword);
        summary.setStockFilter(stockFilter != null ? stockFilter : "all");
        summary.setExpiryFilter(expiryFilter != null ? expiryFilter : "all");
        summary.setAlertDays(days);
        summary.setReportDate(today);

        return summary;
    }

    public List<InventoryReportDto> getStockCheckList() {
        LocalDate today = LocalDate.now();
        LocalDate alertDate = today.plusDays(DEFAULT_ALERT_DAYS);
        return reportRepo.findAllWithMedicine().stream()
                .map(inv -> toReportDto(inv, today, alertDate))
                .collect(Collectors.toList());
    }

    @Transactional
    public int saveStockCheck(List<StockCheckItemDto> items) {
        if (items == null || items.isEmpty())
            return 0;
        LocalDate today = LocalDate.now();
        int updated = 0;

        for (StockCheckItemDto item : items) {
            Inventory inv = inventoryRepo.findById(item.getInventoryId());
            if (inv == null)
                continue;

            int diff = item.getDiff();
            // Luôn cập nhật quantity theo số thực đếm
            inv.setQuantity(item.getActualQty());
            inv.setLastUpdated(today);

            // Ghi chú chênh lệch
            String remarkPrefix = "";
            if (diff != 0) {
                remarkPrefix = String.format("[Kiểm kê %s] Chênh lệch: %+d (HT: %d → Thực: %d). ",
                        today, diff, item.getSystemQty(), item.getActualQty());
            } else {
                remarkPrefix = String.format("[Kiểm kê %s] Khớp số lượng. ", today);
            }

            String userNote = (item.getNote() != null && !item.getNote().isBlank())
                    ? item.getNote()
                    : "";
            inv.setRemark(remarkPrefix + userNote);

            inventoryRepo.persistOrUpdate(inv);
            updated++;
        }
        return updated;
    }

    private InventoryReportDto toReportDto(Inventory inv, LocalDate today, LocalDate alertDate) {
        InventoryReportDto dto = new InventoryReportDto();
        dto.setInventoryId(inv.getInventoryId());
        dto.setQuantity(inv.getQuantity());
        dto.setMinThreshold(inv.getMinThreshold());
        dto.setMaxThreshold(inv.getMaxThreshold());
        dto.setLastUpdated(inv.getLastUpdated());
        dto.setRemark(inv.getRemark());

        if (inv.getMedicine() != null) {
            var m = inv.getMedicine();
            dto.setMedicineId(m.getMedicineId());
            dto.setMedicineCode(m.getCode());
            dto.setMedicineName(m.getName());
            dto.setMedicineForm(m.getForm());
            dto.setProducer(m.getProducer());
            dto.setSellPrice(m.getSellPrice());
            dto.setExpiryDate(m.getExpiryDate());

            if (m.getCategory() != null) {
                dto.setCategoryName(m.getCategory().getName());
            }

            if (m.getExpiryDate() != null) {
                dto.setDaysUntilExpiry(ChronoUnit.DAYS.between(today, m.getExpiryDate()));
            }

            // Tổng giá trị
            BigDecimal price = m.getSellPrice() != null ? m.getSellPrice() : BigDecimal.ZERO;
            int qty = inv.getQuantity() != null ? inv.getQuantity() : 0;
            dto.setTotalValue(price.multiply(BigDecimal.valueOf(qty)));
        }

        dto.setStockStatus(calcStockStatus(inv));

        dto.setExpiryStatus(calcExpiryStatus(inv, today, alertDate));

        if (dto.getMinThreshold() != null && dto.getMinThreshold() > 0
                && dto.getQuantity() != null) {
            dto.setStockPercent(dto.getQuantity() * 100 / dto.getMinThreshold());
        } else {
            dto.setStockPercent(0);
        }

        if (dto.getDaysUntilExpiry() != null) {
            dto.setExpiredDays(dto.getDaysUntilExpiry() * -1);
        } else {
            dto.setExpiredDays(0L);
        }

        if (dto.getRemark() != null && dto.getRemark().length() > 60) {
            dto.setShortRemark(dto.getRemark().substring(0, 60) + "…");
        } else if (dto.getRemark() != null && !dto.getRemark().isBlank()) {
            dto.setShortRemark(dto.getRemark());
        } else {
            dto.setShortRemark("—");
        }
        return dto;
    }

    private String calcStockStatus(Inventory inv) {
        if (inv.getQuantity() == null)
            return "OK";
        if (isLow(inv))
            return "LOW";
        if (isExcess(inv))
            return "EXCESS";
        return "OK";
    }

    private String calcExpiryStatus(Inventory inv, LocalDate today, LocalDate alertDate) {
        if (inv.getMedicine() == null || inv.getMedicine().getExpiryDate() == null)
            return "OK";
        LocalDate exp = inv.getMedicine().getExpiryDate();
        if (exp.isBefore(today))
            return "EXPIRED";
        if (!exp.isAfter(alertDate))
            return "EXPIRING_SOON";
        return "OK";
    }

    private boolean isLow(Inventory i) {
        return i.getMinThreshold() != null && i.getQuantity() != null
                && i.getQuantity() < i.getMinThreshold();
    }

    private boolean isExcess(Inventory i) {
        return i.getMaxThreshold() != null && i.getQuantity() != null
                && i.getQuantity() > i.getMaxThreshold();
    }

    private boolean isExpired(Inventory i, LocalDate today) {
        return i.getMedicine() != null && i.getMedicine().getExpiryDate() != null
                && i.getMedicine().getExpiryDate().isBefore(today);
    }

    private boolean isExpiring(Inventory i, LocalDate today, LocalDate alertDate) {
        if (i.getMedicine() == null || i.getMedicine().getExpiryDate() == null)
            return false;
        LocalDate exp = i.getMedicine().getExpiryDate();
        return !exp.isBefore(today) && !exp.isAfter(alertDate);
    }

    private String normalize(String s) {
        return (s == null || s.isBlank() || "all".equalsIgnoreCase(s)) ? null : s.trim();
    }
}