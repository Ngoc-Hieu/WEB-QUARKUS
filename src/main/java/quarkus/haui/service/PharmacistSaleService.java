package quarkus.haui.service;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import quarkus.haui.model.Relationship.Employee;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.model.transaction.Sale;
import quarkus.haui.model.transaction.SaleDetail;
import quarkus.haui.repository.InvoiceRepository;
import quarkus.haui.repository.InventoryRepository;
import quarkus.haui.repository.MedicineRepository;
import quarkus.haui.repository.SaleDetailRepository;
import quarkus.haui.repository.SaleRepository;

@ApplicationScoped
public class PharmacistSaleService {

    private final SaleRepository saleRepository;
    private final SaleDetailRepository saleDetailRepository;
    private final InvoiceRepository invoiceRepository;
    private final MedicineRepository medicineRepository;
    private final InventoryRepository inventoryRepository;

    public PharmacistSaleService(SaleRepository saleRepository,
            SaleDetailRepository saleDetailRepository,
            InvoiceRepository invoiceRepository,
            MedicineRepository medicineRepository,
            InventoryRepository inventoryRepository) {
        this.saleRepository = saleRepository;
        this.saleDetailRepository = saleDetailRepository;
        this.invoiceRepository = invoiceRepository;
        this.medicineRepository = medicineRepository;
        this.inventoryRepository = inventoryRepository;
    }

    
    public List<Sale> getAllSales() {
        return saleRepository.listAll();
    }

    public List<Sale> searchSales(String keyword, LocalDate from, LocalDate to) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return saleRepository.searchByKeyword(keyword.trim());
        }
        if (from != null && to != null) {
            return saleRepository.searchByDateRange(from, to);
        }
        return saleRepository.listAll();
    }

    public Sale findSaleById(Integer saleId) {
        return saleRepository.findById(saleId);
    }

    public List<SaleDetail> getSaleDetails(Integer saleId) {
        return saleDetailRepository.findBySaleId(saleId);
    }


    @Transactional
    public Sale createSale(Integer employeeId, String customerName, String paymentMethod,
            List<Integer> medicineIds, List<Integer> quantities, List<Double> unitPrices,
            List<Integer> discounts) {

        Sale sale = new Sale();
        sale.setCustomerName(customerName);
        sale.setSaleDate(LocalDate.now());
        sale.setPaymentMethod(paymentMethod);
        sale.setStatus(true);
        sale.setDiscount(0);

        if (employeeId != null) {
            Employee emp = Employee.findById(employeeId);
            sale.setEmployee(emp);
        }

        double totalAmount = 0;
        saleRepository.persist(sale);

        for (int i = 0; i < medicineIds.size(); i++) {
            Integer medId = medicineIds.get(i);
            Integer qty = quantities.get(i);
            Double unitPrice = unitPrices.get(i);
            Integer disc = discounts != null && i < discounts.size() ? discounts.get(i) : 0;
 
            Medicine medicine = medicineRepository.findById(medId);
            if (medicine == null || qty == null || qty <= 0) continue;

            double discAmt = unitPrice * qty * (disc / 100.0);
            double subtotal = unitPrice * qty - discAmt;

            SaleDetail detail = new SaleDetail();
            detail.setSale(sale);
            detail.setMedicine(medicine);
            detail.setQuantity(qty);
            detail.setUnitPrice(unitPrice);
            detail.setSubtotal(subtotal);
            detail.setDiscount(disc);
            saleDetailRepository.persist(detail);


            // Trừ tồn kho
            Inventory inv = inventoryRepository.findByMedicineId(medId);
            if (inv != null && inv.getQuantity() != null) {
                int newQty = Math.max(0, inv.getQuantity() - qty);
                inv.setQuantity(newQty);
                inv.setLastUpdated(LocalDate.now());
                inventoryRepository.getEntityManager().merge(inv);
            }

            totalAmount += subtotal;
        }

        sale.setTotalAmount(totalAmount);
        saleRepository.getEntityManager().merge(sale);
        return sale;
    }
}
