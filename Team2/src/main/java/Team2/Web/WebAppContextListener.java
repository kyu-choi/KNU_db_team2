package Team2.Web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Servlet 애플리케이션의 시작과 종료에 맞춰 공통 객체의 생명주기를 관리한다.
 */
@WebListener
public final class WebAppContextListener implements ServletContextListener {

    static final String DATABASE_URL_PROPERTY = "team2.db.url";
    static final String DATABASE_USER_PROPERTY = "team2.db.user";
    static final String DATABASE_PASSWORD_PROPERTY = "team2.db.password";

    static final String DATABASE_URL_ENVIRONMENT = "TEAM2_DB_URL";
    static final String DATABASE_USER_ENVIRONMENT = "TEAM2_DB_USER";
    static final String DATABASE_PASSWORD_ENVIRONMENT = "TEAM2_DB_PASSWORD";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext servletContext = event.getServletContext();
        WebAppContainer container = null;

        try {
            String databaseUrl = getRequiredSetting(DATABASE_URL_PROPERTY, DATABASE_URL_ENVIRONMENT);
            String databaseUser = getRequiredSetting(DATABASE_USER_PROPERTY, DATABASE_USER_ENVIRONMENT);
            String databasePassword = getRequiredSecret(
                    DATABASE_PASSWORD_PROPERTY, DATABASE_PASSWORD_ENVIRONMENT);

            container = WebAppContainer.initialize(databaseUrl, databaseUser, databasePassword);
            servletContext.setAttribute(WebAppContainer.CONTEXT_ATTRIBUTE, container);
            servletContext.log("Team2 웹 애플리케이션 초기화가 완료되었습니다.");
        } catch (RuntimeException | Error exception) {
            if (container != null) {
                container.close();
            }
            servletContext.log("Team2 웹 애플리케이션 초기화에 실패했습니다.", exception);
            throw exception;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        ServletContext servletContext = event.getServletContext();
        Object attribute = servletContext.getAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);

        if (attribute instanceof WebAppContainer container) {
            container.close();
            servletContext.removeAttribute(WebAppContainer.CONTEXT_ATTRIBUTE);
            servletContext.log("Team2 데이터베이스 연결 풀이 종료되었습니다.");
        }
    }

    private String getRequiredSetting(String propertyName, String environmentName) {
        String value = normalize(System.getProperty(propertyName));
        if (value == null) {
            value = normalize(System.getenv(environmentName));
        }
        if (value == null) {
            throw new IllegalStateException(
                    "필수 DB 설정이 없습니다: -D" + propertyName + " 또는 " + environmentName);
        }
        return value;
    }

    private String getRequiredSecret(String propertyName, String environmentName) {
        String value = System.getProperty(propertyName);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentName);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "필수 DB 설정이 없습니다: -D" + propertyName + " 또는 " + environmentName);
        }
        return value;
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}
