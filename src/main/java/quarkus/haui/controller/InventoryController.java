package quarkus.haui.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jboss.resteasy.reactive.RestForm;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.InventoryDto;
import quarkus.haui.model.Relationship.Inventory;
import quarkus.haui.service.InventoryService;
import quarkus.haui.service.MedicineService;

@RolesAllowed({ "Storekeeper", "admin" })
@Path("/storekeeper/inventory")
public class InventoryController extends BaseController {

    @Inject
    InventoryService inventoryService;

    @Inject
    MedicineService medicineService;

    @Inject
    Validator validator;

    @Inject
    @Location("inventory/inventory.html")
    Template inventoryTemplate;

    @Inject
    @Location("inventory/add.html")
    Template inventoryAddTemplate;

    @Inject
    @Location("inventory/edit.html")
    Template inventoryEditTemplate;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response home() {
        TemplateInstance page = inventoryTemplate
                .data("security", security())
                .data("inventories", inventoryService.listAll());

        return Response.ok(page).build();
    }

    @GET
    @Path("/search")
    @Produces(MediaType.TEXT_HTML)
    public Response search(@QueryParam("keyword") String keyword) {
        List<Inventory> results = inventoryService.search(keyword);

        TemplateInstance page = inventoryTemplate
                .data("security", security())
                .data("inventories", results)
                .data("keyword", keyword)
                .data("title", "Kết quả tìm kiếm");

        return Response.ok(page).build();
    }

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response showAddForm() {
        TemplateInstance page = inventoryAddTemplate
                .data("security", security())
                .data("inventoryDto", new InventoryDto())
                .data("errors", new HashMap<String, String>())
                .data("medicines", medicineService.listAll());

        return Response.ok(page).build();
    }

    @POST
    @Path("/add/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response save(@BeanParam InventoryDto inventoryDto) {
        Map<String, String> errors = validateInventory(inventoryDto);

        if (!errors.isEmpty()) {
            TemplateInstance page = inventoryAddTemplate
                    .data("security", security())
                    .data("inventoryDto", inventoryDto)
                    .data("errors", errors)
                    .data("medicines", medicineService.listAll());

            return Response.ok(page).build();
        }

        try {
            inventoryService.addInventory(inventoryDto);
            return Response.seeOther(URI.create("/storekeeper/inventory")).build();
        } catch (Exception e) {
            e.printStackTrace();

            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu!");

            TemplateInstance page = inventoryAddTemplate
                    .data("security", security())
                    .data("inventoryDto", inventoryDto)
                    .data("errors", catchErrors)
                    .data("medicines", medicineService.listAll());

            return Response.ok(page).build();
        }
    }

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response showEditForm(@QueryParam("inventoryId") Integer inventoryId) {
        Inventory inventory = inventoryService.findById(inventoryId);

        if (inventory == null) {
            return Response.seeOther(URI.create("/storekeeper/inventory")).build();
        }

        InventoryDto inventoryDto = toDto(inventory);

        TemplateInstance page = inventoryEditTemplate
                .data("security", security())
                .data("inventory", inventory)
                .data("inventoryDto", inventoryDto)
                .data("errors", new HashMap<String, String>());

        return Response.ok(page).build();
    }

    @POST
    @Path("/edit/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response editSave(
            @RestForm("inventoryId") Integer inventoryId,
            @BeanParam InventoryDto inventoryDto) {

        Inventory inventory = inventoryService.findById(inventoryId);

        if (inventory == null) {
            return Response.seeOther(URI.create("/storekeeper/inventory")).build();
        }

        Map<String, String> errors = validateInventory(inventoryDto);

        if (!errors.isEmpty()) {
            TemplateInstance page = inventoryEditTemplate
                    .data("security", security())
                    .data("inventory", inventory)
                    .data("inventoryDto", inventoryDto)
                    .data("errors", errors);

            return Response.status(Response.Status.BAD_REQUEST).entity(page).build();
        }

        try {
            inventoryService.updateInventory(inventoryId, inventoryDto);
            return Response.seeOther(URI.create("/storekeeper/inventory")).build();
        } catch (Exception e) {
            e.printStackTrace();

            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Lỗi: " + e.getMessage());

            TemplateInstance page = inventoryEditTemplate
                    .data("security", security())
                    .data("inventory", inventory)
                    .data("inventoryDto", inventoryDto)
                    .data("errors", catchErrors);

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(page).build();
        }
    }

    private Map<String, String> validateInventory(InventoryDto inventoryDto) {
        Map<String, String> errors = new HashMap<>();

        Set<ConstraintViolation<InventoryDto>> violations = validator.validate(inventoryDto);

        for (ConstraintViolation<InventoryDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }

        return errors;
    }

    private InventoryDto toDto(Inventory inventory) {
        InventoryDto inventoryDto = new InventoryDto();

        inventoryDto.setQuantity(inventory.getQuantity());
        inventoryDto.setMinThreshold(inventory.getMinThreshold());
        inventoryDto.setMaxThreshold(inventory.getMaxThreshold());
        inventoryDto.setRemark(inventory.getRemark());

        if (inventory.getMedicine() != null) {
            inventoryDto.setMedicineId(inventory.getMedicine().getMedicineId());
        }

        return inventoryDto;
    }
}