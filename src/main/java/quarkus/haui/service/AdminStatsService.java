package quarkus.haui.service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import quarkus.haui.dto.AccountStatsDto;
import quarkus.haui.dto.ProductStatsDto;
import quarkus.haui.model.Relationship.Employee;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.model.master_data.User;
import quarkus.haui.model.transaction.Invoice;
import quarkus.haui.model.transaction.InvoiceItem;
import quarkus.haui.model.transaction.Sale;
import quarkus.haui.model.transaction.SaleDetail;
import quarkus.haui.repository.InvoiceItemRepository;
import quarkus.haui.repository.InvoiceRepository;
import quarkus.haui.repository.MedicineRepository;
import quarkus.haui.repository.SaleDetailRepository;
import quarkus.haui.repository.SaleRepository;

@ApplicationScoped
public class AdminStatsService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final SaleRepository saleRepository;
    private final SaleDetailRepository saleDetailRepository;
    private final MedicineRepository medicineRepository;

    public AdminStatsService(InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            SaleRepository saleRepository,
            SaleDetailRepository saleDetailRepository,
            MedicineRepository medicineRepository) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.saleRepository = saleRepository;
        this.saleDetailRepository = saleDetailRepository;
        this.medicineRepository = medicineRepository;
    }


    public double getMonthlyRevenue(int year, int month) {
        List<Invoice> invoices = invoiceRepository.findByMonth(year, month);
        double invoiceRevenue = invoices.stream()
                .mapToDouble(i -> i.subTotal != null ? i.subTotal : 0.0)
                .sum();

        List<Sale> sales = saleRepository.findByMonth(year, month);
        double saleRevenue = sales.stream()
                .mapToDouble(s -> s.getTotalAmount() != null ? s.getTotalAmount() : 0.0)
                .sum();

        return invoiceRevenue + saleRevenue;
    }


    public List<Double> getYearlyRevenueByMonth(int year) {
        List<Double> result = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            result.add(getMonthlyRevenue(year, m));
        }
        return result;
    }

    public List<ProductStatsDto> getProductStatsByMonth(int year, int month) {
        // Lấy doanh thu từ Sales
        List<Sale> sales = saleRepository.findByMonth(year, month);
        Map<Integer, long[]> productMap = new LinkedHashMap<>(); // [qty, revenue]

        for (Sale sale : sales) {
            List<SaleDetail> details = saleDetailRepository.findBySaleId(sale.getSaleId());
            for (SaleDetail d : details) {
                if (d.getMedicine() == null) continue;
                int medId = d.getMedicine().getMedicineId();
                long qty = d.getQuantity() != null ? d.getQuantity() : 0;
                double rev = d.getSubtotal() != null ? d.getSubtotal() : 0.0;
                productMap.compute(medId, (k, v) -> {
                    if (v == null) return new long[]{qty, (long) rev};
                    v[0] += qty;
                    v[1] += (long) rev;
                    return v;
                });
            }
        }

        // Lấy doanh thu từ Invoices
        List<Invoice> invoices = invoiceRepository.findByMonth(year, month);
        for (Invoice inv : invoices) {
            List<InvoiceItem> items = invoiceItemRepository.findByInvoiceId(inv.invoiceId);
            for (InvoiceItem item : items) {
                if (item.getMedicine() == null) continue;
                int medId = item.getMedicine().getMedicineId();
                long qty = item.getQuantity() != null ? item.getQuantity() : 0;
                double rev = item.getLineTotal() != null ? item.getLineTotal() : 0.0;
                productMap.compute(medId, (k, v) -> {
                    if (v == null) return new long[]{qty, (long) rev};
                    v[0] += qty;
                    v[1] += (long) rev;
                    return v;
                });
            }
        }

        List<ProductStatsDto> result = new ArrayList<>();
        for (Map.Entry<Integer, long[]> entry : productMap.entrySet()) {
            Medicine m = medicineRepository.findById(entry.getKey());
            if (m == null) continue;
            result.add(new ProductStatsDto(
                    m.getMedicineId(),
                    m.getName(),
                    m.getCode(),
                    entry.getValue()[0],
                    (double) entry.getValue()[1]));
        }

        // Sắp xếp giảm dần theo doanh thu
        result.sort((a, b) -> Double.compare(b.getTotalRevenue(), a.getTotalRevenue()));
        return result;
    }

   
    public List<AccountStatsDto> getAccountStatsByMonth(int year, int month) {
        Map<Integer, AccountStatsDto> employeeMap = new LinkedHashMap<>();

        // Từ Invoices
        List<Invoice> invoices = invoiceRepository.findByMonth(year, month);
        for (Invoice inv : invoices) {
            if (inv.employee == null) continue;
            int empId = inv.employee.getEmployeeId();
            double rev = inv.subTotal != null ? inv.subTotal : 0.0;
            employeeMap.compute(empId, (k, v) -> {
                if (v == null) {
                    return new AccountStatsDto(empId,
                            inv.employee.getFullName(),
                            inv.employee.getPosition(),
                            1L, 0L, rev);
                }
                return new AccountStatsDto(empId, v.getEmployeeName(), v.getPosition(),
                        v.getTotalInvoices() + 1, v.getTotalSales(), v.getTotalRevenue() + rev);
            });
        }

        // Từ Sales
        List<Sale> sales = saleRepository.findByMonth(year, month);
        for (Sale sale : sales) {
            if (sale.getEmployee() == null) continue;
            int empId = sale.getEmployee().getEmployeeId();
            double rev = sale.getTotalAmount() != null ? sale.getTotalAmount() : 0.0;
            employeeMap.compute(empId, (k, v) -> {
                if (v == null) {
                    return new AccountStatsDto(empId,
                            sale.getEmployee().getFullName(),
                            sale.getEmployee().getPosition(),
                            0L, 1L, rev);
                }
                return new AccountStatsDto(empId, v.getEmployeeName(), v.getPosition(),
                        v.getTotalInvoices(), v.getTotalSales() + 1, v.getTotalRevenue() + rev);
            });
        }

        List<AccountStatsDto> result = new ArrayList<>(employeeMap.values());
        result.sort((a, b) -> Double.compare(b.getTotalRevenue(), a.getTotalRevenue()));
        return result;
    }

    public long countInvoicesByMonth(int year, int month) {
        return invoiceRepository.findByMonth(year, month).size();
    }

    public long countSalesByMonth(int year, int month) {
        return saleRepository.findByMonth(year, month).size();
    }

    public long countUsersByMonth(int year, int month) {
        return User.count("MONTH(createdAt) = ?1 AND YEAR(createdAt) = ?2", month, year);
    }
}
