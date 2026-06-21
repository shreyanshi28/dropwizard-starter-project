package org.example.web;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;

@Path("/swagger")
public class SwaggerUiResource {
    @GET
    @Produces("text/html")
    public String html() {
        return "<!doctype html>\n" +
                "<html>\n" +
                "<head>\n" +
                "  <meta charset=\"utf-8\">\n" +
                "  <title>Swagger UI</title>\n" +
                "  <link rel=\"stylesheet\" href=\"https://unpkg.com/swagger-ui-dist@4.15.5/swagger-ui.css\" />\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div id=\"swagger-ui\"></div>\n" +
                "  <script src=\"https://unpkg.com/swagger-ui-dist@4.15.5/swagger-ui-bundle.js\"></script>\n" +
                "  <script>\n" +
                "    const ui = SwaggerUIBundle({ url: '/openapi.json', dom_id: '#swagger-ui' });\n" +
                "  </script>\n" +
                "</body>\n" +
                "</html>";
    }
}

