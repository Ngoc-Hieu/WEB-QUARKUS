package quarkus.haui.exception;

import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.net.URI;


@Provider
public class SecurityExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        // Chưa đăng nhập → về trang login
        if (exception instanceof UnauthorizedException) {
            return Response.seeOther(URI.create("/sign-in")).build();
        }
        // Đã đăng nhập nhưng không đủ quyền → trang 403
        if (exception instanceof ForbiddenException) {
            return Response.seeOther(URI.create("/403")).build();
        }
        // Mặc định
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(exception.getMessage()).build();
    }
}
