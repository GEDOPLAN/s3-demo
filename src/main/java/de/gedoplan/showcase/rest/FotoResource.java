package de.gedoplan.showcase.rest;

import de.gedoplan.showcase.model.Info;
import de.gedoplan.showcase.service.FotoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@Path("/foto")
public class FotoResource {
  @Inject
  FotoService fotoService;

  @GET
  public List<Info> list() {
    return fotoService.list();
  }

  @GET
  @Path("/{key}")
  @Produces(MediaType.APPLICATION_OCTET_STREAM)
  public byte[] get(@PathParam("key") String key) {
    return fotoService.get(key);
  }

  @POST
  @Consumes(MediaType.MULTIPART_FORM_DATA)
  public Response upload(@RestForm("image") FileUpload file,
      @RestForm @PartType(MediaType.APPLICATION_JSON) Info info,
      @Context UriInfo uriInfo) {
    try {
      var key = fotoService.upload(info, Files.readAllBytes(file.uploadedFile()), file.contentType());
      var location = uriInfo.getAbsolutePathBuilder().path(key).build();
      return Response.created(location).build();
    } catch (IOException e) {
      return Response.status(Response.Status.BAD_REQUEST).entity("Failed to read uploaded file").build();
    }
  }
}
