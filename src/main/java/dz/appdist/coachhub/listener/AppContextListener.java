package dz.appdist.coachhub.listener;

import java.io.InputStream;
import java.util.Properties;

import dz.appdist.coachhub.dao.MealEntryDAO;
import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.dao.MessageDAO;
import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.dao.WorkoutSetDAO;
import dz.appdist.coachhub.dao.jdbc.CoachingLinkDAODBImpl;
import dz.appdist.coachhub.dao.jdbc.MessageDAODBImpl;
import dz.appdist.coachhub.dao.jdbc.MealEntryDAODBImpl;
import dz.appdist.coachhub.dao.jdbc.UserDAODBImpl;
import dz.appdist.coachhub.dao.jdbc.WorkoutSetDAODBImpl;
import dz.appdist.coachhub.service.MealEntryService;
import dz.appdist.coachhub.service.ChatService;
import dz.appdist.coachhub.service.CoachTraineeDetailsService;
import dz.appdist.coachhub.service.FoodLookupService;
import dz.appdist.coachhub.service.ExerciseLookupService;
import dz.appdist.coachhub.service.TraineeDashboardService;
import dz.appdist.coachhub.service.CoachDashboardService;
import dz.appdist.coachhub.service.CoachTraineeLinkService;
import dz.appdist.coachhub.service.UserService;
import dz.appdist.coachhub.service.WorkoutSetService;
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
                String url = envOrProperty("DB_URL", props, "db.url");
                String user = envOrProperty("DB_USER", props, "db.user");
                String password = envOrProperty("DB_PASSWORD", props, "db.password");
                DBConnection.setConnectionParams(
                    url,
                    user,
                    password
                );
                UserDAO userDAO = new UserDAODBImpl();
                CoachingLinkDAO coachingLinkDAO = new CoachingLinkDAODBImpl();
                MessageDAO messageDAO = new MessageDAODBImpl();
                WorkoutSetDAO workoutSetDAO = new WorkoutSetDAODBImpl();
                MealEntryDAO mealEntryDAO = new MealEntryDAODBImpl();
                UserService userService = new UserService(userDAO);
                ctx.setAttribute("userService", userService);
                ctx.setAttribute("workoutSetService", new WorkoutSetService(workoutSetDAO));
                ctx.setAttribute("mealEntryService", new MealEntryService(mealEntryDAO));
                ctx.setAttribute("foodLookupService", new FoodLookupService());
                ctx.setAttribute("exerciseLookupService", new ExerciseLookupService());
                ctx.setAttribute(
                        "traineeDashboardService",
                        new TraineeDashboardService(workoutSetDAO, mealEntryDAO)
                );
                ctx.setAttribute(
                        "coachDashboardService",
                        new CoachDashboardService(coachingLinkDAO)
                );
                ctx.setAttribute(
                        "coachTraineeLinkService",
                        new CoachTraineeLinkService(userDAO, coachingLinkDAO)
                );
                ctx.setAttribute(
                        "coachTraineeDetailsService",
                        new CoachTraineeDetailsService(
                                coachingLinkDAO, userDAO, workoutSetDAO, mealEntryDAO)
                );
                ctx.setAttribute(
                        "chatService",
                        new ChatService(coachingLinkDAO, messageDAO, userDAO)
                );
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

    private String envOrProperty(String environmentName, Properties props, String propertyName) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue;
        }
        String value = props.getProperty(propertyName, "");
        return value.startsWith("${") && value.endsWith("}") ? "" : value;
    }
}
