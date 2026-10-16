package org.spring.demo.config;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

@NullMarked   // same contract as Spring's base class: non-null by default, @Nullable where null is allowed
public class AppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {
    // [1] STARTUP: Tomcat starts the WAR; Spring's SpringServletContainerInitializer (Servlet 3+ SPI)
    //     finds this class automatically and calls it. It replaces web.xml. Nothing calls it manually.
    // [2] STARTUP: it creates the Spring context and registers the DispatcherServlet (Front Controller)

    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return null;   // no parent (root) context: one web context is enough for this demo
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class<?>[]{ WebConfig.class };   // [3] STARTUP: config loaded into the DispatcherServlet's context
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };   // every URL goes through the DispatcherServlet
    }
}
