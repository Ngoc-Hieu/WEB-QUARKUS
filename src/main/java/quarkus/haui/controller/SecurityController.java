package quarkus.haui.controller;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.AccountDto;
import quarkus.haui.service.AccountService;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Path("/")
public class SecurityController {

    @Inject
    SecurityIdentity identity;

    @Inject
    @Location("sign-in.html")
    Template signInTemplate;

    @Inject
    @Location("403.html")
    Template forbiddenTemplate;

    @GET
    @Path("/sign-in")
    @Produces(MediaType.TEXT_HTML)
    public Response showLoginPage(
            @QueryParam("error") String error,
            @QueryParam("logout") String logout) {

        // Nếu đã đăng nhập rồi thì chuyển thẳng vào dashboard
        if (!identity.isAnonymous()) {
            return redirectByRole();
        }

        TemplateInstance ti = signInTemplate
                .data("error", error != null ? "Email hoặc mật khẩu không đúng!" : null)
                .data("logoutMsg", logout != null ? "Đăng xuất thành công!" : null);
        return Response.ok(ti).build();
    }

    @GET
    @Path("/dashboard")
    public Response dashboard() {
        if (identity.isAnonymous()) {
            return Response.seeOther(URI.create("/sign-in")).build();
        }
        return redirectByRole();
    }

    @GET
    @Path("/logout")
    public Response logout() {

        return Response
                .seeOther(URI.create("/sign-in?logout=true"))
                .cookie(new jakarta.ws.rs.core.NewCookie.Builder("quarkus-credential")
                        .maxAge(0).path("/").build())
                .build();
    }

    @GET
    @Path("/403")
    @Produces(MediaType.TEXT_HTML)
    public Response forbidden() {
        String username = identity.isAnonymous() ? "Khách" : identity.getPrincipal().getName();
        String role = identity.getRoles().stream().findFirst().orElse("Không xác định");
        TemplateInstance ti = forbiddenTemplate
                .data("username", username)
                .data("role", role);
        return Response.status(Response.Status.FORBIDDEN).entity(ti).build();
    }

    private Response redirectByRole() {
        if (identity.hasRole("admin")) {
            return Response.seeOther(URI.create("/admin/stats")).build();
        } else if (identity.hasRole("Pharmacist")) {
            return Response.seeOther(URI.create("/pharmacist")).build();
        } else if (identity.hasRole("Storekeeper")) {
            return Response.seeOther(URI.create("/storekeeper/report")).build();
        }

        return Response.seeOther(URI.create("/sign-in?error=true")).build();
    }

    @Inject
    AccountService accountService;

    @Inject
    @Location("sign-up.html")
    Template signUpTemplate;

    @GET
    @Path("/sign-up")
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public Response showRegisterForm() {
        TemplateInstance ti = signUpTemplate
                .data("dto", new AccountDto())
                .data("errors", Map.of())
                .data("successMessage", null)
                .data("errorMessage", null);
        return Response.ok(ti).build();
    }

    @POST
    @Path("/sign-up")
    @PermitAll
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response doRegister(
            @FormParam("email") String email,
            @FormParam("password") String password,
            @FormParam("confirmPassword") String confirmPassword,
            @FormParam("fullName") String fullName,
            @FormParam("phone") String phone) {

        // Tạo DTO – roleId sẽ được AccountService tự gán là Pharmacist
        AccountDto dto = new AccountDto();
        dto.setEmail(email);
        dto.setPassword(password);
        dto.setConfirmPassword(confirmPassword);
        dto.setFullName(fullName);
        dto.setPhone(phone);

        // Validate (không cần roleId vì đăng ký luôn là Pharmacist)
        Map<String, String> errors = accountService.validateRegister(dto);

        if (!errors.isEmpty()) {
            TemplateInstance ti = signUpTemplate
                    .data("dto", dto)
                    .data("errors", errors)
                    .data("successMessage", null)
                    .data("errorMessage", null);
            return Response.ok(ti).build();
        }

        try {
            accountService.register(dto);
        } catch (Exception e) {
            TemplateInstance ti = signUpTemplate
                    .data("dto", dto)
                    .data("errors", Map.of())
                    .data("successMessage", null)
                    .data("errorMessage", "Đăng ký thất bại: " + e.getMessage());
            return Response.ok(ti).build();
        }

        // Thành công → chuyển về sign-in với thông báo
        return Response.seeOther(URI.create(
                "/sign-in?success=" + enc("Đăng ký thành công! Vui lòng đăng nhập."))).build();
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
