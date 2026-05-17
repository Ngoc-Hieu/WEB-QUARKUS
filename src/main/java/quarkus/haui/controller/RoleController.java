package quarkus.haui.controller;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.RoleDto;
import quarkus.haui.model.master_data.Role;
import quarkus.haui.service.RoleService;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;

@RolesAllowed("admin")
@Path("/admin/roles")
public class RoleController extends BaseController {

    @Inject
    RoleService roleService;

    @Inject
    @Location("admin/role/list.html")
    Template listTemplate;

    @Inject
    @Location("admin/role/add.html")
    Template addTemplate;

    @Inject
    @Location("admin/role/edit.html")
    Template editTemplate;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response list(@QueryParam("keyword") String keyword,
            @QueryParam("success") String success,
            @QueryParam("error") String error) {
        TemplateInstance ti = listTemplate.data("security", security())
                .data("roles", roleService.search(keyword))
                .data("keyword", keyword)
                .data("userCountByRole", roleService.getUserCountByRole())
                .data("successMessage", success)
                .data("errorMessage", error);
        return Response.ok(ti).build();
    }

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response addForm() {
        return Response.ok(addTemplate.data("dto", new RoleDto()).data("security", security()).data("errors", Map.of()))
                .build();
    }

    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response doAdd(@FormParam("name") String name,
            @FormParam("displayName") String displayName,
            @FormParam("description") String description,
            @FormParam("isActive") String isActiveStr) {
        RoleDto dto = buildDto(null, name, displayName, description, isActiveStr);
        Map<String, String> errors = roleService.validate(dto);
        if (!errors.isEmpty()) {
            return Response.ok(addTemplate
                    .data("security", security())
                    .data("dto", dto)
                    .data("errors", errors))
                    .build();
        }
        roleService.create(dto);
        return redirect("/admin/roles?success=" + enc("Tạo vai trò thành công"));
    }

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response editForm(@QueryParam("id") Integer id) {
        Optional<Role> roleOpt = roleService.findById(id);
        if (roleOpt.isEmpty()) {
            return redirect("/admin/roles?error=" + enc("Không tìm thấy vai trò"));
        }
        Role role = roleOpt.get();
        RoleDto dto = new RoleDto();
        dto.setRoleId(role.getRoleId());
        dto.setName(role.getName());
        dto.setDisplayName(role.getDisplayName());
        dto.setDescription(role.getDescription());
        dto.setIsActive(role.getIsActive());
        return Response.ok(
                editTemplate.data("role", role).data("security", security()).data("dto", dto).data("errors", Map.of()))
                .build();
    }

    @POST
    @Path("/edit")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response doEdit(@FormParam("roleId") Integer roleId,
            @FormParam("name") String name,
            @FormParam("displayName") String displayName,
            @FormParam("description") String description,
            @FormParam("isActive") String isActiveStr) {
        RoleDto dto = buildDto(roleId, name, displayName, description, isActiveStr);
        Map<String, String> errors = roleService.validate(dto);
        if (!errors.isEmpty()) {
            return Response.ok(editTemplate
                    .data("security", security())
                    .data("role", roleService.findById(roleId).orElse(null))
                    .data("dto", dto)
                    .data("errors", errors))
                    .build();
        }
        roleService.update(dto);
        return redirect("/admin/roles?success=" + enc("Cập nhật vai trò thành công"));
    }

    @POST
    @Path("/toggle-active")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response toggleActive(@FormParam("roleId") Integer roleId) {
        try {
            roleService.toggleActive(roleId);
            return redirect("/admin/roles?success=" + enc("Cập nhật trạng thái vai trò thành công"));
        } catch (Exception e) {
            return redirect("/admin/roles?error=" + enc(e.getMessage()));
        }
    }

    private RoleDto buildDto(Integer roleId, String name, String displayName, String description, String isActiveStr) {
        RoleDto dto = new RoleDto();
        dto.setRoleId(roleId);
        dto.setName(name);
        dto.setDisplayName(displayName);
        dto.setDescription(description);
        dto.setIsActive("true".equalsIgnoreCase(isActiveStr));
        return dto;
    }

    private Response redirect(String url) {
        return Response.seeOther(URI.create(url)).build();
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
