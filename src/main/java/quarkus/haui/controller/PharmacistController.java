package quarkus.haui.controller;

import java.net.URI;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.PharmacistAlertItem;
import quarkus.haui.dto.PharmacistMedicineItem;
import quarkus.haui.model.Relationship.Employee;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.model.master_data.User;
import quarkus.haui.model.transaction.Invoice;
import quarkus.haui.model.transaction.InvoiceItem;
import quarkus.haui.model.transaction.Sale;
import quarkus.haui.model.transaction.SaleDetail;
import quarkus.haui.repository.InvoiceItemRepository;
import quarkus.haui.repository.InvoiceRepository;
import quarkus.haui.service.EmployeeService;
import quarkus.haui.service.InventoryService;
import quarkus.haui.service.MedicineService;
import quarkus.haui.service.PharmacistSaleService;
import quarkus.haui.service.PharmacistService;
import quarkus.haui.service.UserService;

@RolesAllowed({ "Pharmacist", "admin" })
@Path("/pharmacist")
public class PharmacistController extends BaseController {

    @Inject
    private UserService userService;

    @Inject
    private MedicineService medicineService;

    @Inject
    private InventoryService inventoryService;

    @Inject
    private PharmacistService pharmacistService;

    @Inject
    private PharmacistSaleService pharmacistSaleService;

    @Inject
    private InvoiceRepository invoiceRepository;

    @Inject
    private InvoiceItemRepository invoiceItemRepository;

    @Inject
    private EmployeeService employeeService;

    @Inject
    @Location("pharmacist/dashboard.html")
    private Template dashboard;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response dashboardPage() {
        LocalDate today = LocalDate.now();
        LocalDate alertDate = today.plusDays(30);

        List<Inventory> lowStock = pharmacistService.getLowStockInventory();
        List<Medicine> expiringMedicines = pharmacistService.getExpiringMedicines(alertDate);
        List<Inventory> allInventory = inventoryService.listAll();

        long totalMedicines = medicineService.listAll().stream()
                .filter(m -> Boolean.TRUE.equals(m.getStatus())).count();
        long lowStockCount = lowStock.size();
        long expiringCount = expiringMedicines.size();
        long expiredCount = pharmacistService.getExpiredMedicines(today).size();

        TemplateInstance page = dashboard.data("security", security())
                .data("today", today)
                .data("totalMedicines", totalMedicines)
                .data("lowStockCount", lowStockCount)
                .data("expiringCount", expiringCount)
                .data("expiredCount", expiredCount)
                .data("lowStockList", lowStock)
                .data("expiringList", expiringMedicines)
                .data("recentInventory", allInventory.stream().limit(5).collect(Collectors.toList()));

        return Response.ok(page).build();
    }

    @Inject
    @Location("pharmacist/medicines.html")
    private Template medicinesView;

    @GET
    @Path("/medicines")
    @Produces(MediaType.TEXT_HTML)
    public Response medicinesPage(@QueryParam("keyword") String keyword) {
        List<Medicine> medicines;
        if (keyword != null && !keyword.trim().isEmpty()) {
            medicines = medicineService.searchMedicine(keyword);
        } else {
            medicines = medicineService.listAllWithCategory();
        }

        LocalDate today = LocalDate.now();
        LocalDate alertDate = today.plusDays(30);

        List<PharmacistMedicineItem> items = medicines.stream().map(m -> {
            Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());

            boolean isExpired = m.getExpiryDate() != null && m.getExpiryDate().isBefore(today);
            boolean isExpiring = m.getExpiryDate() != null
                    && !isExpired
                    && m.getExpiryDate().isBefore(alertDate);
            boolean isLowStock = inv != null
                    && inv.getMinThreshold() != null
                    && inv.getQuantity() < inv.getMinThreshold();

            return new PharmacistMedicineItem(m, inv, isExpired, isExpiring, isLowStock);
        }).collect(Collectors.toList());

        return Response.ok(medicinesView.data("security", security())
                .data("items", items)
                .data("keyword", keyword)
                .data("today", today)
                .data("alertDate", alertDate)).build();
    }

    @Inject
    @Location("pharmacist/inventory.html")
    private Template inventoryView;

    @GET
    @Path("/inventory")
    @Produces(MediaType.TEXT_HTML)
    public Response inventoryPage(
            @QueryParam("keyword") String keyword,
            @QueryParam("minQty") Integer minQty,
            @QueryParam("maxQty") Integer maxQty) {

        List<Inventory> inventoryList;
        if ((keyword != null && !keyword.trim().isEmpty()) || minQty != null || maxQty != null) {
            inventoryList = inventoryService.searchInventory(keyword, minQty, maxQty);
        } else {
            inventoryList = inventoryService.listAll();
        }

        return Response.ok(inventoryView.data("security", security())
                .data("inventoryList", inventoryList)
                .data("keyword", keyword)
                .data("minQty", minQty)
                .data("maxQty", maxQty)
                .data("today", LocalDate.now())).build();
    }

    @Inject
    @Location("pharmacist/inventory_edit.html")
    private Template inventoryEditView;

    @GET
    @Path("/inventory/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response inventoryEditPage(@QueryParam("inventoryId") Integer inventoryId) {
        Inventory inventory = inventoryService.findById(inventoryId);
        if (inventory == null) {
            return Response.seeOther(URI.create("/pharmacist/inventory")).build();
        }

        return Response.ok(inventoryEditView.data("security", security())
                .data("inventory", inventory)
                .data("errors", new HashMap<String, String>())
                .data("today", LocalDate.now())).build();
    }

    @POST
    @Path("/inventory/edit/save")
    @Produces(MediaType.TEXT_HTML)
    public Response inventoryEditSave(
            @FormParam("inventoryId") Integer inventoryId,
            @FormParam("quantity") Integer quantity,
            @FormParam("minThreshold") Integer minThreshold,
            @FormParam("maxThreshold") Integer maxThreshold,
            @FormParam("remark") String remark) {

        Map<String, String> errors = new HashMap<>();

        if (quantity == null || quantity < 0) {
            errors.put("quantity", "Số lượng không được âm");
        }
        if (minThreshold != null && maxThreshold != null && minThreshold > maxThreshold) {
            errors.put("threshold", "Ngưỡng tối thiểu không được lớn hơn ngưỡng tối đa");
        }

        Inventory inventory = inventoryService.findById(inventoryId);
        if (inventory == null) {
            return Response.seeOther(URI.create("/pharmacist/inventory")).build();
        }

        if (!errors.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(inventoryEditView
                            .data("security", security())
                            .data("inventory", inventory)
                            .data("errors", errors)
                            .data("today", LocalDate.now()))
                    .build();
        }

        try {
            pharmacistService.updateInventoryByPharmacist(inventoryId, quantity, minThreshold, maxThreshold, remark);
            return Response.seeOther(URI.create("/pharmacist/inventory?success=1")).build();
        } catch (Exception e) {
            errors.put("global", "Lỗi hệ thống: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(inventoryEditView
                            .data("security", security())
                            .data("inventory", inventory)
                            .data("errors", errors)
                            .data("today", LocalDate.now()))
                    .build();
        }
    }

    // @Inject
    // @Location("pharmacist/alerts.html")
    // private Template alertsView;

    // @GET
    // @Path("/alerts")
    // @Produces(MediaType.TEXT_HTML)
    // public Response alertsPage(@QueryParam("days") Integer days) {
    // int alertDays = (days != null && days > 0) ? days : 30;
    // LocalDate today = LocalDate.now();
    // LocalDate alertDate = today.plusDays(alertDays);

    // List<Medicine> expiringMedicines =
    // pharmacistService.getExpiringMedicines(alertDate);
    // List<Medicine> expiredMedicines =
    // pharmacistService.getExpiredMedicines(today);
    // List<Inventory> lowStockInventory = pharmacistService.getLowStockInventory();

    // List<PharmacistAlertItem> expiringItems = expiringMedicines.stream().map(m ->
    // {
    // Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
    // long daysLeft = ChronoUnit.DAYS.between(today, m.getExpiryDate());
    // return new PharmacistAlertItem(m, inv, daysLeft, 0);
    // }).collect(Collectors.toList());

    // List<PharmacistAlertItem> expiredItems = expiredMedicines.stream().map(m -> {
    // Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
    // long daysExpired = ChronoUnit.DAYS.between(m.getExpiryDate(), today);
    // return new PharmacistAlertItem(m, inv, 0, daysExpired);
    // }).collect(Collectors.toList());

    // return Response.ok(alertsView.data("security", security())
    // .data("today", today)
    // .data("alertDays", alertDays)
    // .data("expiringItems", expiringItems)
    // .data("expiredItems", expiredItems)
    // .data("lowStockInventory", lowStockInventory)
    // .data("expiringCount", expiringItems.size())
    // .data("expiredCount", expiredItems.size())
    // .data("lowStockCount", lowStockInventory.size())).build();
    // }

    @Inject
    @Location("pharmacist/sales.html")
    private Template salesView;

    @GET
    @Path("/sales")
    @Produces(MediaType.TEXT_HTML)
    public Response salesPage(
            @QueryParam("keyword") String keyword,
            @QueryParam("from") String fromStr,
            @QueryParam("to") String toStr) {

        LocalDate from = null;
        LocalDate to = null;
        try {
            if (fromStr != null && !fromStr.isEmpty())
                from = LocalDate.parse(fromStr);
            if (toStr != null && !toStr.isEmpty())
                to = LocalDate.parse(toStr);
        } catch (Exception ignored) {
        }

        List<Sale> sales = pharmacistSaleService.searchSales(keyword, from, to);

        return Response.ok(salesView.data("security", security())
                .data("sales", sales)
                .data("keyword", keyword)
                .data("from", fromStr)
                .data("to", toStr)
                .data("today", LocalDate.now())).build();
    }

    @Inject
    @Location("pharmacist/sale_detail.html")
    private Template saleDetailView;

    @GET
    @Path("/sales/detail")
    @Produces(MediaType.TEXT_HTML)
    public Response saleDetailPage(@QueryParam("saleId") Integer saleId) {
        if (saleId == null) {
            return Response.seeOther(URI.create("/pharmacist/sales")).build();
        }
        Sale sale = pharmacistSaleService.findSaleById(saleId);
        if (sale == null) {
            return Response.seeOther(URI.create("/pharmacist/sales")).build();
        }
        List<SaleDetail> details = pharmacistSaleService.getSaleDetails(saleId);

        return Response.ok(saleDetailView.data("security", security())
                .data("sale", sale)
                .data("details", details)
                .data("today", LocalDate.now())).build();
    }

    @Inject
    @Location("pharmacist/sales_create.html")
    private Template salesCreateView;

    @GET
    @Path("/sales/create")
    @Produces(MediaType.TEXT_HTML)
    public Response salesCreatePage(@QueryParam("keyword") String keyword) {
        List<Medicine> medicines;
        if (keyword != null && !keyword.trim().isEmpty()) {
            medicines = medicineService.searchMedicine(keyword);
        } else {
            medicines = medicineService.listAllWithCategory();
        }

        // Chỉ hiển thị thuốc còn hàng
        List<PharmacistMedicineItem> items = medicines.stream().map(m -> {
            Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
            boolean isExpired = m.getExpiryDate() != null && m.getExpiryDate().isBefore(LocalDate.now());
            return new PharmacistMedicineItem(m, inv, isExpired, false,
                    inv != null && inv.getMinThreshold() != null && inv.getQuantity() < inv.getMinThreshold());
        }).filter(item -> !item.isExpired()
                && item.getInventory() != null
                && item.getInventory().getQuantity() != null
                && item.getInventory().getQuantity() > 0)
                .collect(Collectors.toList());

        User user = userService.findByEmail(security().getUsername());
        return Response.ok(salesCreateView.data("security", security())
                .data("employeeId", user.getUserId())
                .data("employeeName", user.getFullName())
                .data("medicines", items)
                .data("keyword", keyword)
                .data("errors", new HashMap<String, String>())
                .data("today", LocalDate.now())).build();
    }

    @POST
    @Path("/sales/create/save")
    @Transactional
    @Produces(MediaType.TEXT_HTML)
    public Response salesCreateSave(
            @FormParam("employeeId") Integer employeeId,
            @FormParam("customerName") String customerName,
            @FormParam("paymentMethod") String paymentMethod,
            @FormParam("medicineIds") List<Integer> medicineIds,
            @FormParam("quantities") List<Integer> quantities,
            @FormParam("unitPrices") List<Double> unitPrices,
            @FormParam("discounts") List<Integer> discounts) {

        Map<String, String> errors = new HashMap<>();

        if (customerName == null || customerName.trim().isEmpty()) {
            errors.put("customerName", "Tên khách hàng không được để trống");
        }
        if (medicineIds == null || medicineIds.isEmpty()) {
            errors.put("medicines", "Phải chọn ít nhất một sản phẩm");
        }

        if (!errors.isEmpty()) {
            List<Medicine> allMeds = medicineService.listAllWithCategory();
            List<PharmacistMedicineItem> items = allMeds.stream().map(m -> {
                Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
                return new PharmacistMedicineItem(m, inv, false, false, false);
            }).collect(Collectors.toList());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(salesCreateView
                            .data("security", security())
                            .data("medicines", items)
                            .data("keyword", "")
                            .data("errors", errors)
                            .data("today", LocalDate.now()))
                    .build();
        }

        try {
            User user = userService.findByEmail(security().getUsername());
            Employee employee = employeeService.findByUserId(user.getUserId());
            Sale sale = pharmacistSaleService.createSale(employee.getEmployeeId(), customerName,
                    paymentMethod, medicineIds, quantities, unitPrices, discounts);
            return Response.seeOther(URI.create("/pharmacist/sales/detail?saleId=" + sale.getSaleId() + "&success=1"))
                    .build();
        } catch (Exception e) {
            errors.put("global", "Lỗi hệ thống: " + e.getMessage());
            List<Medicine> allMeds = medicineService.listAllWithCategory();
            List<PharmacistMedicineItem> items = allMeds.stream().map(m -> {
                Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
                return new PharmacistMedicineItem(m, inv, false, false, false);
            }).collect(Collectors.toList());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(salesCreateView
                            .data("security", security())
                            .data("medicines", items)
                            .data("keyword", "")
                            .data("errors", errors)
                            .data("today", LocalDate.now()))
                    .build();
        }
    }
}
