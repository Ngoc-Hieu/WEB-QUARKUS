package quarkus.haui.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.PharmacistAlertItem;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.repository.InvoiceItemRepository;
import quarkus.haui.repository.InvoiceRepository;
import quarkus.haui.service.InventoryService;
import quarkus.haui.service.MedicineService;
import quarkus.haui.service.PharmacistSaleService;
import quarkus.haui.service.PharmacistService;

@RolesAllowed({ "Storekeeper" })
@Path("/storekeeper")
public class StorekeeperController extends BaseController {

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
    @Location("pharmacist/alerts.html")
    private Template alertsView;

    @GET
    @Path("/alerts")
    @Produces(MediaType.TEXT_HTML)
    public Response alertsPage(@QueryParam("days") Integer days) {
        int alertDays = (days != null && days > 0) ? days : 30;
        LocalDate today = LocalDate.now();
        LocalDate alertDate = today.plusDays(alertDays);

        List<Medicine> expiringMedicines = pharmacistService.getExpiringMedicines(alertDate);
        List<Medicine> expiredMedicines = pharmacistService.getExpiredMedicines(today);
        List<Inventory> lowStockInventory = pharmacistService.getLowStockInventory();

        List<PharmacistAlertItem> expiringItems = expiringMedicines.stream().map(m -> {
            Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
            long daysLeft = ChronoUnit.DAYS.between(today, m.getExpiryDate());
            return new PharmacistAlertItem(m, inv, daysLeft, 0);
        }).collect(Collectors.toList());

        List<PharmacistAlertItem> expiredItems = expiredMedicines.stream().map(m -> {
            Inventory inv = inventoryService.findByMedicineId(m.getMedicineId());
            long daysExpired = ChronoUnit.DAYS.between(m.getExpiryDate(), today);
            return new PharmacistAlertItem(m, inv, 0, daysExpired);
        }).collect(Collectors.toList());

        return Response.ok(alertsView.data("security", security())
                .data("today", today)
                .data("alertDays", alertDays)
                .data("expiringItems", expiringItems)
                .data("expiredItems", expiredItems)
                .data("lowStockInventory", lowStockInventory)
                .data("expiringCount", expiringItems.size())
                .data("expiredCount", expiredItems.size())
                .data("lowStockCount", lowStockInventory.size())).build();
    }
}
