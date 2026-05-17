package quarkus.haui.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
import quarkus.haui.dto.SupplierDto;
import quarkus.haui.model.master_data.Supplier;
import quarkus.haui.service.SupplierService;

@RolesAllowed("admin")
@Path("/admin/supplier")
public class SupplierController extends BaseController {
    @Inject
    private SupplierService supplierService;

    @Inject
    private Validator validator;

    @Inject
    @Location("supplier/supplier.html")
    private Template supplier;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response home() {
        TemplateInstance home = supplier.data("security", security()).data("suppliers", supplierService.listAll());
        return Response.ok(home).build();
    }

    @GET
    @Path("/search")
    @Produces(MediaType.TEXT_HTML)
    public Response search(@QueryParam("keyword") String keyword) {
        TemplateInstance home = supplier.data("security", security()).data("suppliers",
                supplierService.searchSupplier(keyword));
        return Response.ok(home).build();
    }

    @GET
    @Path("/delete")
    @Produces(MediaType.TEXT_HTML)
    public Response delete(@QueryParam("supplierId") Integer supplierId) {
        if (supplierId != null && supplierId > 0) {
            supplierService.inactive(supplierId);
        }
        return Response.seeOther(URI.create("/admin/supplier")).build();
    }

    @Inject
    @Location("supplier/add.html")
    private Template supplierAdd;

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response showAddForm() {
        TemplateInstance formAdd = supplierAdd.data("supplierDto", new SupplierDto()).data("security", security()).data(
                "errors",
                new HashMap<String, String>());
        return Response.ok(formAdd).build();
    }

    @POST
    @Path("/add/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response addSave(@BeanParam SupplierDto supplierDto) {
        Map<String, String> errors = new HashMap<>();
        Set<ConstraintViolation<SupplierDto>> violations = validator.validate(supplierDto);
        for (ConstraintViolation<SupplierDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        if (!errors.isEmpty()) {
            TemplateInstance errorTemplate = supplierAdd.data("supplierDto", supplierDto)
                    .data("security", security())
                    .data("errors", errors);
            return Response.ok(errorTemplate).build();
        }
        try {
            supplierService.addSupplier(supplierDto);
            return Response.seeOther(URI.create("/admin/supplier")).build();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu!");

            TemplateInstance errorTemplate = supplierAdd.data("supplierDto", supplierDto)
                    .data("security", security())
                    .data("errors", catchErrors);
            return Response.ok(errorTemplate).build();
        }
    }

    @Inject
    @Location("supplier/edit.html")
    private Template supplierEdit;

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response showEditForm(@QueryParam("supplierId") Integer supplierId) {
        Supplier supplier = supplierService.findById(supplierId);

        if (supplier == null) {
            return Response.seeOther(URI.create("/admin/supplier")).build();
        }

        SupplierDto supplierDto = new SupplierDto();

        supplierDto.setSupplierName(supplier.getSupplierName());
        supplierDto.setAddress(supplier.getAddress());
        supplierDto.setPhone(supplier.getPhone());
        supplierDto.setEmail(supplier.getEmail());
        if (supplier.getStatus().equals("1")) {
            supplierDto.setStatus(true);
        } else {
            supplierDto.setStatus(false);
        }
        supplierDto.setContactPerson(supplier.getContactPerson());

        TemplateInstance editForm = supplierEdit.data("security", security()).data("supplierDto", supplierDto)
                .data("supplier", supplier)
                .data("errors", new HashMap<String, String>());
        return Response.ok(editForm).build();
    }

    @POST
    @Path("/edit/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response editSave(@FormParam("supplierId") Integer supplierId, @BeanParam SupplierDto supplierDto) {
        Map<String, String> errors = new HashMap<>();
        Supplier supplier = supplierService.findById(supplierId);
        if (supplier == null) {
            return Response.temporaryRedirect(URI.create("/admin/supplier")).build();
        }
        Set<ConstraintViolation<SupplierDto>> violations = validator.validate(supplierDto);
        for (ConstraintViolation<SupplierDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }
        if (!errors.isEmpty()) {
            TemplateInstance errorTemplate = supplierEdit.data("supplierDto", supplierDto)
                    .data("security", security())
                    .data("supplier", supplier)
                    .data("errors", errors);
            return Response.ok(errorTemplate).build();
        }
        try {
            supplierService.updateSupplier(supplierId, supplierDto);
            return Response.seeOther(URI.create("/admin/supplier")).build();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu!");

            TemplateInstance errorTemplate = supplierEdit.data("supplierDto", supplierDto)
                    .data("security", security())
                    .data("supplier", supplier)
                    .data("errors", catchErrors);
            return Response.ok(errorTemplate).build();
        }
    }
}
