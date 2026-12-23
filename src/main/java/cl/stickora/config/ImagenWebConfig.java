package cl.stickora.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;

@Configuration
public class ImagenWebConfig implements WebMvcConfigurer {

    @Value("${stickora.storage.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path directorio = Path.of(uploadDir).toAbsolutePath().normalize();
        String ubicacion = directorio.toUri().toString();

        if (!ubicacion.endsWith("/")) {
            ubicacion += "/";
        }

        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(ubicacion);
    }
}