package com.portfolio.expense.web.action.ops;

import com.portfolio.expense.config.ServiceRegistry;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.struts2.ActionSupport;
import org.apache.struts2.ServletActionContext;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * GET /health -> {"status":"UP","database":"UP"} (200) or 503 when the DB is unreachable.
 * Used by Docker HEALTHCHECK and container platforms (App Runner, ECS, Render...).
 * Rendered with the "stream" result type - no JSP needed.
 */
public class HealthAction extends ActionSupport {

    private InputStream inputStream;

    @Override
    public String execute() {
        boolean dbUp = isDatabaseUp();
        HttpServletResponse response = ServletActionContext.getResponse();
        if (response != null) {
            response.setStatus(dbUp ? 200 : 503);
            response.setHeader("Cache-Control", "no-store");
        }
        String json = "{\"status\":\"" + (dbUp ? "UP" : "DOWN") + "\",\"database\":\"" + (dbUp ? "UP" : "DOWN") + "\"}";
        inputStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        return SUCCESS;
    }

    private static boolean isDatabaseUp() {
        try {
            DataSource ds = ServiceRegistry.get().dataSource();
            try (Connection c = ds.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT 1")) {
                return rs.next();
            }
        } catch (Exception e) {
            return false;
        }
    }

    public InputStream getInputStream() { return inputStream; }
}
