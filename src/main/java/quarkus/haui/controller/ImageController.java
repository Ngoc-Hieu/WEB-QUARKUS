package quarkus.haui.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import quarkus.haui.dto.Constant;

import java.io.File;
import java.nio.file.Files;


@Path("/UploadFiles")
public class ImageController implements Constant{

    @GET
    @Path("/medicine/{fileName}")
    public Response getMedicineImage(@PathParam("fileName") String fileName) {
        File file = new File(FOLDER_PATH + "medicine/" + fileName);
        if (!file.exists()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        String contentType = "image/jpeg"; 
        try {
            contentType = Files.probeContentType(file.toPath());
        } catch (Exception e) {

        }
        return Response.ok(file).type(contentType).build();
    }
}