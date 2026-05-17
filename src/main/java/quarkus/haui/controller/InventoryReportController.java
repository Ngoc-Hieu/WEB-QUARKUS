package quarkus.haui.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.InventoryReportSummaryDto;
import quarkus.haui.dto.StockCheckItemDto;
import quarkus.haui.service.InventoryReportService;


@RolesAllowed({ "Storekeeper", "admin" })
@Path("/storekeeper")
public class InventoryReportController extends BaseController {

    @Inject
    InventoryReportService reportService;

    @Inject
    @Location("storekeeper/inventory_report.html")
    Template inventoryReportTemplate;

    @Inject
    @Location("storekeeper/stock_check.html")
    Template stockCheckTemplate;

   
    @GET
    @Path("/report")
    @Produces(MediaType.TEXT_HTML)
    public Response inventoryReport(
            @QueryParam("keyword") String keyword,
            @QueryParam("stockFilter") String stockFilter,
            @QueryParam("expiryFilter") String expiryFilter,
            @QueryParam("alertDays") Integer alertDays) {

        InventoryReportSummaryDto summary = reportService.buildReport(keyword, stockFilter, expiryFilter, alertDays);
       
        TemplateInstance page = inventoryReportTemplate
                .data("security", security())
                .data("summary", summary)
                .data("items", summary.getItems());

        return Response.ok(page).build();
    }

   
    @GET
    @Path("/stock-check")
    @Produces(MediaType.TEXT_HTML)
    public Response stockCheckPage() {
        TemplateInstance page = stockCheckTemplate
                .data("security", security())
                .data("checkList", reportService.getStockCheckList())
                .data("success", false)
                .data("updatedCount", 0);

        return Response.ok(page).build();
    }

    
    @POST
    @Path("/stock-check/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response saveStockCheck(
            @FormParam("inventoryIds") List<Integer> inventoryIds,
            @FormParam("medicineIds") List<Integer> medicineIds,
            @FormParam("systemQtys") List<Integer> systemQtys,
            @FormParam("actualQtys") List<Integer> actualQtys,
            @FormParam("notes") List<String> notes) {

        // Ghép thành List<StockCheckItemDto>
        List<StockCheckItemDto> items = new ArrayList<>();
        int size = inventoryIds != null ? inventoryIds.size() : 0;

        for (int i = 0; i < size; i++) {
            StockCheckItemDto dto = new StockCheckItemDto();
            dto.setInventoryId(inventoryIds.get(i));
            dto.setMedicineId(safeGet(medicineIds, i));
            dto.setSystemQty(safeGet(systemQtys, i));
            dto.setActualQty(safeGet(actualQtys, i));
            dto.setNote(safeGetStr(notes, i));
            items.add(dto);
        }

        // Validate: tất cả actualQty phải hợp lệ
        boolean hasInvalid = items.stream().anyMatch(
                it -> it.getActualQty() == null || it.getActualQty() < 0);

        if (hasInvalid) {
            TemplateInstance page = stockCheckTemplate
                    .data("security", security())
                    .data("checkList", reportService.getStockCheckList())
                    .data("success", false)
                    .data("updatedCount", 0)
                    .data("error", "Vui lòng nhập đầy đủ số lượng thực tế (≥ 0) cho tất cả mặt hàng!");
            return Response.ok(page).build();
        }

        int updatedCount = reportService.saveStockCheck(items);

        TemplateInstance page = stockCheckTemplate
                .data("security", security())
                .data("checkList", reportService.getStockCheckList())
                .data("success", true)
                .data("updatedCount", updatedCount);

        return Response.ok(page).build();
    }

   

    private <T> T safeGet(List<T> list, int index) {
        if (list == null || index >= list.size())
            return null;
        return list.get(index);
    }

    private String safeGetStr(List<String> list, int index) {
        if (list == null || index >= list.size())
            return "";
        String v = list.get(index);
        return v != null ? v : "";
    }
}