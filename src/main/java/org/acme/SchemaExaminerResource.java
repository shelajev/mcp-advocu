package org.acme;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * REST endpoint to run the schema examiner.
 */
@Path("/schema-examiner")
public class SchemaExaminerResource {

    @Inject
    SchemaExaminer schemaExaminer;

    @GET
    @Path("/members")
    @Produces(MediaType.TEXT_PLAIN)
    public Response examineMembersSchema() {
        try {
            // Capture output by redirecting to a string
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.PrintStream originalOut = System.out;
            java.io.PrintStream originalErr = System.err;
            
            java.io.PrintStream ps = new java.io.PrintStream(baos);
            System.setOut(ps);
            System.setErr(ps);
            
            schemaExaminer.examineMemberProfilesSchema();
            
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            String output = baos.toString();
            return Response.ok(output).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error examining members schema: " + e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/activities")
    @Produces(MediaType.TEXT_PLAIN)
    public Response examineActivitiesSchema() {
        try {
            // Capture output by redirecting to a string
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.PrintStream originalOut = System.out;
            java.io.PrintStream originalErr = System.err;
            
            java.io.PrintStream ps = new java.io.PrintStream(baos);
            System.setOut(ps);
            System.setErr(ps);
            
            schemaExaminer.examineActivitiesSchema();
            
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            String output = baos.toString();
            return Response.ok(output).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error examining activities schema: " + e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/all")
    @Produces(MediaType.TEXT_PLAIN)
    public Response examineAllSchemas() {
        try {
            // Capture output by redirecting to a string
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            java.io.PrintStream originalOut = System.out;
            java.io.PrintStream originalErr = System.err;
            
            java.io.PrintStream ps = new java.io.PrintStream(baos);
            System.setOut(ps);
            System.setErr(ps);
            
            schemaExaminer.examineAllSchemas();
            
            System.setOut(originalOut);
            System.setErr(originalErr);
            
            String output = baos.toString();
            return Response.ok(output).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error examining schemas: " + e.getMessage())
                    .build();
        }
    }
}