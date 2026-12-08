package guap.articlecatalog.config;

import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

public class WebAppInitializer implements WebApplicationInitializer {
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final long MAX_REQUEST_SIZE = 11L * 1024 * 1024;
    private static final int FILE_SIZE_THRESHOLD = 64 * 1024;

    @Override
    public void onStartup(ServletContext servletContext) {
        servletContext.setRequestCharacterEncoding("UTF-8");
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        ServletRegistration.Dynamic servlet = servletContext.addServlet("dispatcher", new DispatcherServlet(context));

        servlet.setLoadOnStartup(1);
        servlet.addMapping("/");
        servlet.setMultipartConfig(new MultipartConfigElement(
                "", MAX_FILE_SIZE, MAX_REQUEST_SIZE, FILE_SIZE_THRESHOLD
        ));
        context.register(WebConfig.class, DatabaseConfig.class);
    }
}
