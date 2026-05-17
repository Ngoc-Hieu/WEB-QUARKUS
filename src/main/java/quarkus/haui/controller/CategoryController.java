package quarkus.haui.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import jakarta.validation.Validator;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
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
import quarkus.haui.dto.CategoryDto;
import quarkus.haui.model.master_data.DrugCategory;
import quarkus.haui.service.CategoryService;

@RolesAllowed("admin")
@Path("/admin/category/")
public class CategoryController extends BaseController {
    @Inject
    private CategoryService cs;

    @Inject
    private Validator validator;

    @Inject
    @Location("category/category.html")
    private Template category;

    // @GET
    // @Produces(MediaType.TEXT_HTML)
    // public TemplateInstance home() {
    // return category.data("categories", cs.listAll());
    // }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response home() {
        TemplateInstance home = category.data("categories", cs.listAll()).data("security", security());
        return Response.ok(home).build();
    }

    @GET
    @Path("/search")
    @Produces(MediaType.TEXT_HTML)
    public Response search(@QueryParam("keyword") String keyword) {
        TemplateInstance home = category.data("categories", cs.searchCategory(keyword)).data("security", security());
        return Response.ok(home).build();
    }

    // @GET
    // @Path("/add")
    // @Produces(MediaType.TEXT_HTML)
    // public TemplateInstance showAddForm() {
    // return categoryAdd.data("categoryDto", new CategoryDto())
    // .data("errors", new HashMap<String, String>());
    // }

    @Inject
    @Location("category/add.html")
    private Template categoryAdd;

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response showAddForm() {
        TemplateInstance form = categoryAdd.data("categoryDto", new CategoryDto()).data("security", security())
                .data("errors", new HashMap<String, String>());
        return Response.ok(form).build();
    }

    @POST
    @Path("/add/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response save(@BeanParam CategoryDto categoryDto) {
        Map<String, String> errors = new HashMap<>();

        Set<ConstraintViolation<CategoryDto>> violations = validator.validate(categoryDto);
        for (ConstraintViolation<CategoryDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!errors.isEmpty()) {
            TemplateInstance errorTemplate = categoryAdd.data("categoryDto", categoryDto)
                    .data("security", security())
                    .data("errors", errors);
            return Response.ok(errorTemplate).build();
        }

        try {
            cs.addCategory(categoryDto);
            return Response.seeOther(URI.create("/admin/category")).build();
        } catch (Exception e) {
            e.printStackTrace();

            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu!");

            TemplateInstance errorTemplate = categoryAdd.data("categoryDto", categoryDto)
                    .data("security", security())
                    .data("errors", catchErrors);
            return Response.ok(errorTemplate).build();
        }

    }

    @GET
    @Path("/delete")
    @Produces(MediaType.TEXT_HTML)
    public Response delete(@QueryParam("categoryId") String categoryId) {
        if (categoryId != null && !categoryId.isEmpty() && !categoryId.isBlank())
            cs.inactive(categoryId);
        return Response.seeOther(URI.create("/admin/category")).build();
    }

    @Inject
    @Location("category/edit.html")
    private Template categoryEdit;

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response showEditForm(@QueryParam("categoryId") String categoryId) {
        DrugCategory category = cs.findById(categoryId);
        if (category == null) {
            return Response.seeOther(URI.create("/admin/category")).build();
        }

        CategoryDto categoryDto = new CategoryDto();

        categoryDto.setName(category.getName());
        categoryDto.setDescription(category.getDescription());
        if (category.getActive().trim().equals("1"))
            categoryDto.setActive(true);
        else
            categoryDto.setActive(false);

        TemplateInstance form = categoryEdit.data("categoryDto", categoryDto).data("security", security())
                .data("category", category)
                .data("errors", new HashMap<String, String>());
        return Response.ok(form).build();

    }

    @POST
    @Path("/edit/save")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public Response editSave(@FormParam("categoryId") String categoryId, @BeanParam CategoryDto categoryDto) {
        Map<String, String> errors = new HashMap<>();

        DrugCategory category = cs.findById(categoryId);
        if (category == null) {
            return Response.seeOther(URI.create("/admin/category")).build();
        }

        Set<ConstraintViolation<CategoryDto>> violations = validator.validate(categoryDto);
        for (ConstraintViolation<CategoryDto> violation : violations) {
            errors.put(violation.getPropertyPath().toString(), violation.getMessage());
        }

        if (!errors.isEmpty()) {
            TemplateInstance errorTemplate = categoryEdit.data("category", category)
                    .data("security", security())
                    .data("categoryDto", categoryDto)
                    .data("errors", errors);
            return Response.ok(errorTemplate).build();
        }

        try {
            cs.updateCategory(categoryId, categoryDto);
            return Response.seeOther(URI.create("/admin/category")).build();
        } catch (Exception e) {
            e.printStackTrace();

            Map<String, String> catchErrors = new HashMap<>();
            catchErrors.put("global", "Có lỗi xảy ra khi lưu dữ liệu!");

            TemplateInstance errorTemplate = categoryEdit.data("categoryDto", categoryDto)
                    .data("security", security())
                    .data("errors", catchErrors);
            return Response.ok(errorTemplate).build();

        }

    }

}
