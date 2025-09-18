package com.codegym.web;

import com.codegym.web.repository.InMemoryUserRepository;
import com.codegym.web.servlets.CreateUserServlet;
import com.codegym.web.servlets.DeleteUserServlet;
import com.codegym.web.servlets.EditUserServlet;
import com.codegym.web.servlets.ListUsersServlet;
import com.codegym.web.servlets.NewUserServlet;
import com.codegym.web.servlets.UpdateUserServlet;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.ContextConfig;
import org.apache.catalina.startup.Tomcat;
import org.apache.jasper.servlet.JasperInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

public class TomcatMain {
    private static final Logger LOGGER = LoggerFactory.getLogger(TomcatMain.class);
    private static final String BASE_DIR = "target/tomcat";
    private static final String WEBAPP_DIR = "src/main/webapp";
    private static final String JSP_SERVLET_NAME = "jsp";
    private static final String JSP_SERVLET_CLASS = "org.apache.jasper.servlet.JspServlet";
    private static final String JSP_MAPPING = "*.jsp";
    private static final String NO_DEFAULT_XML = "org/apache/catalina/startup/NO_DEFAULT_XML";
    private static final int PORT = 8082;

    public static void main(String[] args) {
        try {
            // Инициализация Tomcat
            Tomcat tomcat = new Tomcat();
            tomcat.setPort(PORT);
            LOGGER.info("Setting Tomcat port to {}", PORT);

            // Настройка директорий
            String baseDir = new File(BASE_DIR).getAbsolutePath();
            new File(baseDir).mkdirs();
            tomcat.setBaseDir(baseDir);
            String webAppDir = new File(WEBAPP_DIR).getCanonicalPath();
            new File(webAppDir).mkdirs();
            LOGGER.info("Base directory: {}", baseDir);
            LOGGER.info("Webapp directory: {}", webAppDir);

            // Проверка наличия WEB-INF/jsp
            File jspDir = new File(webAppDir, "WEB-INF/jsp");
            if (!jspDir.exists()) {
                LOGGER.warn("Creating WEB-INF/jsp directory");
                jspDir.mkdirs();
            }

            // Настройка контекста
            Context context = tomcat.addWebapp("", webAppDir);
            context.addWelcomeFile("index.jsp");
            context.addServletContainerInitializer(new JasperInitializer(), null);
            // Настройки для поддержки аннотаций и JSP
            context.getServletContext().setAttribute("org.apache.catalina.WEBAPP_CLASS_SCANNING", true);
            context.getServletContext().setAttribute("javax.servlet.context.tempdir", new File(baseDir, "work"));
            LOGGER.info("Webapp context initialized: {}", context.getPath());

            ContextConfig ctxCfg = new ContextConfig();
            context.addLifecycleListener(ctxCfg);
            ctxCfg.setDefaultWebXml(NO_DEFAULT_XML);
            context.setXmlValidation(false);
            context.setXmlNamespaceAware(false);

            // Логирование жизненного цикла
            context.addLifecycleListener(event -> LOGGER.info("Lifecycle event: {}", event.getType()));

            // Настройка JSP-сервлета
            Wrapper jsp = Tomcat.addServlet(context, JSP_SERVLET_NAME, JSP_SERVLET_CLASS);
            jsp.addInitParameter("fork", "false");
            jsp.setLoadOnStartup(3);
            context.addServletMappingDecoded(JSP_MAPPING, JSP_SERVLET_NAME);
            context.addServletMappingDecoded("*.jspx", JSP_SERVLET_NAME);
            LOGGER.info("JSP servlet configured with mappings: {}, *.jspx", JSP_MAPPING);

            // Инициализация репозитория
            InMemoryUserRepository userRepository = new InMemoryUserRepository();
            LOGGER.info("InMemoryUserRepository initialized");

            // Регистрация сервлетов
            Tomcat.addServlet(context, "createUserServlet", new CreateUserServlet(userRepository));
            Tomcat.addServlet(context, "deleteUserServlet", new DeleteUserServlet(userRepository));
            Tomcat.addServlet(context, "updateUserServlet", new UpdateUserServlet(userRepository));
            Tomcat.addServlet(context, "newUserServlet", new NewUserServlet(userRepository));
            Tomcat.addServlet(context, "editUserServlet", new EditUserServlet(userRepository));
            Tomcat.addServlet(context, "listUsersServlet", new ListUsersServlet(userRepository));
            LOGGER.info("Servlets registered");

            // Явные маппинги
            context.addServletMappingDecoded("/users", "listUsersServlet");
            context.addServletMappingDecoded("/users/create", "createUserServlet");
            context.addServletMappingDecoded("/users/delete", "deleteUserServlet");
            context.addServletMappingDecoded("/users/update", "updateUserServlet");
            context.addServletMappingDecoded("/users/new", "newUserServlet");
            context.addServletMappingDecoded("/users/edit", "editUserServlet");
            LOGGER.info("Explicit servlet mappings added");

            // Проверка аннотаций (диагностика)
            context.addServletContainerInitializer((c, ctx) -> {
                LOGGER.info("Annotation scan completed");
            }, null);

            // Запуск Tomcat
            tomcat.start();
            LOGGER.info("Tomcat started on port {}", tomcat.getConnector().getLocalPort());

            // Вывод маппингов
            LOGGER.info("Registered servlet mappings:");
            for (String pattern : context.findServletMappings()) {
                String name = context.findServletMapping(pattern);
                LOGGER.info("  {} -> {}", pattern, name);
            }

            tomcat.getServer().await();
        } catch (LifecycleException | IOException e) {
            LOGGER.error("Failed to start Tomcat", e);
            throw new RuntimeException("Tomcat startup failed", e);
        }
    }
}