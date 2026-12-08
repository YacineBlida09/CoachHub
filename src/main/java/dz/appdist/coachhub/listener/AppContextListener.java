package dz.appdist.coachhub.listener;

import java.io.InputStream;
import java.util.Properties;

import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.dao.jdbc.UserDAODBImpl;
import dz.appdist.coachhub.service.UserService;
import dz.appdist.coachhub.util.DBConnection;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();

        Properties props = new Properties();
        try (InputStream is = ctx.getResourceAsStream("/WEB-INF/db.properties")) {
            if (is != null) {
                props.load(is);
                DBConnection.setConnectionParams(
                    props.getProperty("db.url"),
                    props.getProperty("db.user"),
                    props.getProperty("db.password")
                );
                UserDAO userDAO = new UserDAODBImpl();
                UserService userService = new UserService(userDAO);
                ctx.setAttribute("userService", userService);
                System.out.println("CoachHub: Database configured from db.properties");
            } else {
                System.err.println("CoachHub: /WEB-INF/db.properties not found!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
