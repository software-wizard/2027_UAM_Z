package pl.uam.chess.lobby;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DomainSwaggerController {

    @GetMapping(value = {"/lobby", "/game-preparation", "/chess"}, produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String swagger(HttpServletRequest request) {
        String domain = request.getServletPath().substring(1);
        return """
                <!DOCTYPE html>
                <html lang="pl">
                <head>
                  <meta charset="utf-8">
                  <title>%s</title>
                  <link rel="stylesheet" href="/swagger-ui/swagger-ui.css">
                  <style>
                    body { margin: 0; }
                    .swagger-ui .info .version,
                    .swagger-ui .info a,
                    .swagger-ui .info .description,
                    .swagger-ui .scheme-container,
                    .swagger-ui .opblock-tag { display: none; }
                  </style>
                </head>
                <body>
                  <div id="swagger-ui"></div>
                  <script src="/swagger-ui/swagger-ui-bundle.js"></script>
                  <script>
                    SwaggerUIBundle({
                      url: "/v3/api-docs/%s",
                      dom_id: "#swagger-ui",
                      layout: "BaseLayout",
                      docExpansion: "list",
                      defaultModelsExpandDepth: -1,
                      defaultModelExpandDepth: -1,
                      displayRequestDuration: false,
                      showExtensions: false,
                      showCommonExtensions: false,
                      deepLinking: false
                    });
                  </script>
                </body>
                </html>
                """.formatted(domain, domain);
    }
}
