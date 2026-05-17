package quarkus.haui.controller;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.AccountDto;
import quarkus.haui.model.master_data.User;
import quarkus.haui.service.AccountService;
import quarkus.haui.service.RoleService;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@RolesAllowed("admin")
@Path("/admin/accounts")
public class AccountController extends BaseController {

    @Inject
    AccountService accountService;

    @Inject
    RoleService roleService;

 

    @Inject
    @Location("admin/account/list.html")
    Template listTemplate;

    @Inject
    @Location("admin/account/add.html")
    Template addTemplate;

    @Inject
    @Location("admin/account/edit.html")
    Template editTemplate;

   

    @GET
    @Produces(MediaType.TEXT_HTML)
    public Response list(
            @QueryParam("keyword") String keyword,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size,
            @QueryParam("success") String success,
            @QueryParam("error") String error) {

        List<User> users = accountService.search(keyword, page, size);
        long total = accountService.countSearch(keyword);
        int totalPages = (int) Math.ceil((double) total / size);

        int prevPage = page > 0 ? page - 1 : 0;
        int nextPage = page + 1;
        int displayPage = page + 1;
        int displayTotalPages = totalPages == 0 ? 1 : totalPages;
        boolean hasPrev = page > 0;
        boolean hasNext = page + 1 < totalPages;
        TemplateInstance ti = listTemplate
                .data("security", security())
                .data("prevPage", prevPage)
                .data("nextPage", nextPage)
                .data("displayPage", displayPage)
                .data("displayTotalPages", displayTotalPages)
                .data("hasPrev", hasPrev)
                .data("hasNext", hasNext)
                .data("users", users)
                .data("keyword", keyword)
                .data("currentPage", page)
                .data("pageSize", size)
                .data("totalPages", totalPages)
                .data("totalRecords", total)
                .data("roles", roleService.listActive())
                .data("stats", accountService.getStats())
                .data("successMessage", success)
                .data("errorMessage", error);

        return Response.ok(ti).build();
    }

    

    @GET
    @Path("/add")
    @Produces(MediaType.TEXT_HTML)
    public Response addForm() {
        TemplateInstance ti = addTemplate
                .data("security", security())
                .data("roles", roleService.listActive())
                .data("errors", Map.of())
                .data("dto", new AccountDto());
        return Response.ok(ti).build();
    }

    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response doAdd(
            @FormParam("email") String email,
            @FormParam("password") String password,
            @FormParam("confirmPassword") String confirmPassword,
            @FormParam("fullName") String fullName,
            @FormParam("phone") String phone,
            @FormParam("roleId") Integer roleId,
            @FormParam("isActive") String isActiveStr) {

        AccountDto dto = new AccountDto();
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setConfirmPassword(confirmPassword);
        dto.setFullName(fullName);
        dto.setPhone(phone);
        dto.setRoleId(roleId);
        dto.setIsActive("true".equalsIgnoreCase(isActiveStr));

        Map<String, String> errors = accountService.validateCreate(dto);

        if (!errors.isEmpty()) {
            TemplateInstance ti = addTemplate
                    .data("security", security())
                    .data("roles", roleService.listActive())
                    .data("errors", errors)
                    .data("dto", dto);
            return Response.ok(ti).build();
        }

        accountService.create(dto);
        return redirect("/admin/accounts?success=" + enc("Tạo tài khoản thành công"));
    }

    

    @GET
    @Path("/edit")
    @Produces(MediaType.TEXT_HTML)
    public Response editForm(@QueryParam("id") Integer id) {
        Optional<User> userOpt = accountService.findById(id);
        if (userOpt.isEmpty()) {
            return redirect("/admin/accounts?error=" + enc("Không tìm thấy tài khoản"));
        }

        User user = userOpt.get();
        AccountDto dto = new AccountDto();
        dto.setUserId(user.getUserId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhone(user.getPhone());
        dto.setIsActive(user.getIsActive());
        if (user.getRoleEntity() != null) {
            dto.setRoleId(user.getRoleEntity().getRoleId());
        }

        TemplateInstance ti = editTemplate.data("security", security())
                .data("user", user)
                .data("dto", dto)
                .data("roles", roleService.listActive())
                .data("errors", Map.of());
        return Response.ok(ti).build();
    }

    @POST
    @Path("/edit")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response doEdit(
            @FormParam("userId") Integer userId,
            @FormParam("email") String email,
            @FormParam("password") String password,
            @FormParam("confirmPassword") String confirmPassword,
            @FormParam("fullName") String fullName,
            @FormParam("phone") String phone,
            @FormParam("roleId") Integer roleId,
            @FormParam("isActive") String isActiveStr) {

        AccountDto dto = new AccountDto();
        dto.setUserId(userId);
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setConfirmPassword(confirmPassword);
        dto.setFullName(fullName);
        dto.setPhone(phone);
        dto.setRoleId(roleId);
        dto.setIsActive("true".equalsIgnoreCase(isActiveStr));

        Map<String, String> errors = accountService.validateUpdate(dto);

        if (!errors.isEmpty()) {
            Optional<User> userOpt = accountService.findById(userId);
            TemplateInstance ti = editTemplate
                    .data("security", security())
                    .data("user", userOpt.orElse(null))
                    .data("dto", dto)
                    .data("roles", roleService.listActive())
                    .data("errors", errors);
            return Response.ok(ti).build();
        }

        accountService.update(dto);
        return redirect("/admin/accounts?success=" + enc("Cập nhật tài khoản thành công"));
    }

    

    @POST
    @Path("/toggle-active")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response toggleActive(@FormParam("userId") Integer userId) {
        try {
            accountService.toggleActive(userId);
            return redirect("/admin/accounts?success=" + enc("Cập nhật trạng thái thành công"));
        } catch (Exception e) {
            return redirect("/admin/accounts?error=" + enc(e.getMessage()));
        }
    }

    

    @POST
    @Path("/change-role")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response changeRole(
            @FormParam("userId") Integer userId,
            @FormParam("roleId") Integer roleId) {
        try {
            accountService.changeRole(userId, roleId);
            return redirect("/admin/accounts?success=" + enc("Đổi vai trò thành công"));
        } catch (Exception e) {
            return redirect("/admin/accounts?error=" + enc(e.getMessage()));
        }
    }

    private Response redirect(String url) {
        return Response.seeOther(URI.create(url)).build();
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}