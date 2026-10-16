package org.spring.demo.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration   // [3] STARTUP: this class defines the beans/config of the web context
@EnableWebMvc    // [4] STARTUP: registers HandlerMapping, HandlerAdapter, Jackson converter and validation
@ComponentScan("org.spring.demo")   // [5] STARTUP: finds @Repository/@Service/@Controller classes and creates them
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {   // callback invoked by @EnableWebMvc during [4]
        // used at [14] for @Controller methods only: "user-form" -> /WEB-INF/views/user-form.jsp
        // (WEB-INF = the browser cannot open the JSP directly, only through a controller)
        registry.jsp("/WEB-INF/views/", ".jsp");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {   // callback invoked by @EnableWebMvc during [4]
        // GET / -> HTTP 302 -> /users/new. The context path is added automatically,
        // so it works under /demo or /spring_mvc_war_exploded
        registry.addRedirectViewController("/", "/users/new");
    }
}
