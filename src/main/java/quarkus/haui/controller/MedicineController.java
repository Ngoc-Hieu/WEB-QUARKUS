package quarkus.haui.controller;

import java.io.IOException;
import java.lang.module.ResolutionException;
import java.net.URI;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.jboss.resteasy.reactive.multipart.FileUpload;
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
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.MedicineDto;
import quarkus.haui.model.Relationship.Medicine;
import quarkus.haui.service.CategoryService;
import quarkus.haui.service.InventoryService;
import quarkus.haui.service.MedicineService;

@RolesAllowed({ "Storekeeper", "admin" })
@Path("/storekeeper/medicine")
public class MedicineController extends BaseController {

    @Inject
    private MedicineService medicineService;

    @Inject
    private CategoryService categoryService;

    @Inject
    private InventoryService inventoryService;

    @Inject
    private Validator validator;

    @Inject
    @Location("medicine/medicine.html")
    private Template medicine;

    private List<Map<String, Object>> wrapMedicineWithInventory(List<Medicine> medicines) {
        return medicines.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("medicine", m);
            map.put("inventory", inventoryService.findByMedicineId(m.getMedicineId()));
            return map;
        }).collect(Collectors.toList());
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response home() {
        List<Medicine> medicinesList = medicineService.listAllWithCategory();

        List<Map<String, Object>> items = medicinesList.stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("medicine", m);
            map.put("inventory", inventoryService.findByMedicineId(m.getMedicineId()));
            return map;
        }).collect(Collectors.toList());

        // THÊM DÒNG NÀY: Truyền ngày hiện tại sang Template
        TemplateInstance home = medicine.data("items", items).data("security", security())
                .data("today", java.time.LocalDate.now());
        return Response.ok(home).build();
    }

    // Tương tự cho hàm search()
    @GET
    @Path("/search")
    @Produces(MediaType.TEXT_HTML)
    public Response search(@QueryParam("keyword") String keyword) {
        List<Medicine> searchResults = medicineService.searchMedicine(keyword);

        TemplateInstance home = medicine.data("items", wrapMedicineWithInventory(searchResults))
                .data("security", security())
                .data("keyword", keyword)
                .data("today", java.time.LocalDate.now()); // THÊM DÒNG NÀY
        return Response.ok(home).build();
    }

    @GET
    @Path("/delete")
    @Produces(MediaType.TEXT_HTML)
    public Response delete(@QueryParam("medicineId") Integer medicineId) {
        if (medicineId != null && medicineId > 0) {
            medicineService.inactive(medicineId);
        }
        return Response.seeOther(URI.create("/storekeeper/medicine")).build();
    }

    @Inject
    @Location("medicine/add.html")
    private Template medicineAdd;

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response showAddForm() {
        // Luôn truyền 'today' để HTML so sánh hạn sử dụng
        TemplateInstance formAdd = medicineAdd.data("medicineDto", new MedicineDto()).data("security", security())
                .data("errors", new HashMap<String, String>())
                .data("today", LocalDate.now())
                .data("categories", categoryService.findByStatusTrue());
        return Response.ok(formAdd).build();
    }

    @POST
    @Path("/add/save")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public Response addSave(@BeanParam MedicineDto medicineDto,
            @RestForm("imageFile") FileUpload file) throws IOException {

        Map<String, String> errors = new HashMap<>();
        Set<ConstraintViolation<MedicineDto>> violations = validator.validate(medicineDto);

        for (ConstraintViolation<MedicineDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!errors.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(
                    medicineAdd.data("medicineDto", medicineDto)
                            .data("security", security())
                            .data("errors", errors)
                            .data("today", LocalDate.now())
                            .data("categories", categoryService.findByStatusTrue()))
                    .build();
        }

        try {

            medicineService.addMedicine(medicineDto, file);
            return Response.seeOther(URI.create("/storekeeper/medicine")).build();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Lỗi hệ thống: " + e.getMessage());

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
                    medicineAdd.data("medicineDto", medicineDto)
                            .data("security", security())
                            .data("errors", catchErrors)
                            .data("today", LocalDate.now())
                            .data("categories", categoryService.findByStatusTrue()))
                    .build();
        }
    }
    // @GET
    // @Path("/add")
    // @Produces(MediaType.TEXT_HTML)
    // public Response showAddForm() {

    // TemplateInstance formAdd = medicineAdd.data("medicineDto", new MedicineDto())
    // .data("errors", new HashMap<String, String>())
    // .data("today", LocalDate.now())
    // .data("medicine", new Medicine())
    // .data("categories", categoryService.findByStatusTrue());
    // return Response.ok(formAdd).build();
    // }

    // @POST
    // @Path("/add/save")
    // @Consumes(MediaType.MULTIPART_FORM_DATA)
    // @Produces(MediaType.TEXT_HTML)
    // public Response addSave(@BeanParam MedicineDto medicineDto,
    // @RestForm("imageFile") FileUpload file) throws IOException {

    // Map<String, String> errors = new HashMap<>();
    // Set<ConstraintViolation<MedicineDto>> violations =
    // validator.validate(medicineDto);

    // for (ConstraintViolation<MedicineDto> violation : violations) {
    // errors.put(violation.getPropertyPath().toString(), violation.getMessage());
    // }

    // if (!errors.isEmpty()) {
    // return Response.status(Response.Status.BAD_REQUEST).entity(
    // medicineAdd.data("medicineDto", medicineDto)
    // .data("errors", errors)
    // .data("today", LocalDate.now())
    // .data("categories", categoryService.findByStatusTrue()))
    // .build();
    // }

    // try {

    // medicineService.addMedicine(medicineDto, file);
    // return Response.seeOther(URI.create("/storekeeper/medicine")).build();
    // } catch (Exception e) {
    // e.printStackTrace();
    // Map<String, String> catchErrors = new HashMap<>();
    // catchErrors.put("global", "Lỗi hệ thống: " + e.getMessage());

    // return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(
    // medicineAdd.data("medicineDto", medicineDto)
    // .data("errors", catchErrors)
    // .data("today", LocalDate.now())
    // .data("categories", categoryService.findByStatusTrue()))
    // .build();
    // }
    // }

    @Inject
    @Location("medicine/edit.html")
    private Template medicineEdit;

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response showEditForm(@QueryParam("medicineId") Integer medicineId) {
        Medicine medicine = medicineService.findById(medicineId);

        if (medicine == null) {
            return Response.seeOther(URI.create("/storekeeper/medicine")).build();
        }

        MedicineDto medicineDto = new MedicineDto();

        medicineDto.setCode(medicine.getCode());
        medicineDto.setName(medicine.getName());

        if (medicine.getCategory() != null) {
            medicineDto.setCategoryId(medicine.getCategory().getCategoryId());
        }

        medicineDto.setForm(medicine.getForm());
        medicineDto.setProducer(medicine.getProducer());
        medicineDto.setSellPrice(medicine.getSellPrice());
        medicineDto.setExpiryDate(medicine.getExpiryDate());

        medicineDto.setStatus(medicine.getStatus());

        TemplateInstance editForm = medicineEdit.data("medicineDto", medicineDto).data("security", security())
                .data("categories", categoryService.findByStatusTrue())
                .data("medicine", medicine)
                .data("errors", new HashMap<String, String>());

        return Response.ok(editForm).build();
    }

    @POST
    @Path("/edit/save")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.TEXT_HTML)
    public Response editSave(@BeanParam MedicineDto medicineDto,
            @RestForm("imageFile") FileUpload file, @FormParam("medicineId") Integer medicineId) throws IOException {
        Map<String, String> errors = new HashMap<>();
        Medicine medicine = medicineService.findById(medicineId);
        if (medicine == null) {
            return Response.seeOther(URI.create("/storekeeper/medicine")).build();
        }
        Set<ConstraintViolation<MedicineDto>> violations = validator.validate(medicineDto);
        for (ConstraintViolation<MedicineDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        if (!errors.isEmpty()) {
            TemplateInstance errorTemplate = medicineEdit.data("medicineDto", medicineDto)
                    .data("security", security())
                    .data("errors", errors)
                    .data("medicine", medicine)
                    .data("categories", categoryService.findByStatusTrue());
            return Response.status(Response.Status.BAD_REQUEST).entity(errorTemplate).build();
        }
        try {
            medicineService.updateMedicine(medicineId, medicineDto, file);
            return Response.seeOther(URI.create("/storekeeper/medicine")).build();
        } catch (Exception e) {
            e.printStackTrace();

            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu: " + e.getMessage());

            TemplateInstance errorTemplate = medicineEdit.data("medicineDto", medicineDto)
                    .data("security", security())
                    .data("medicine", medicine)
                    .data("errors", catchErrors)
                    .data("categories", categoryService.findByStatusTrue());

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(errorTemplate).build();
        }
    }

}
