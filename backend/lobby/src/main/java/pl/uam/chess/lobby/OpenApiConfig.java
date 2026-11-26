package pl.uam.chess.lobby;

import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    GroupedOpenApi lobbyApi() {
        return group("lobby", "/api/lobby", "/api/lobby/**");
    }

    @Bean
    GroupedOpenApi gamePreparationApi() {
        return group("game-preparation", "/api/preparation", "/api/preparation/**");
    }

    @Bean
    GroupedOpenApi chessApi() {
        return group("chess", "/api/game", "/api/game/**");
    }

    private GroupedOpenApi group(String name, String... paths) {
        return GroupedOpenApi.builder()
                .group(name)
                .pathsToMatch(paths)
                .addOpenApiCustomizer(api -> api.setInfo(new Info().title(name).version("1.0.0")))
                .build();
    }
}
