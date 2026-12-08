package in.onewish.web;

import in.onewish.config.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Locale;

@WebServlet("/track")
public class TrackServlet extends HttpServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String reference = request.getParameter("ref");
        if (reference != null && reference.matches("(?i)OW-[A-F0-9]{32}")) {
            try (Connection connection = Database.connect();
                 PreparedStatement statement = connection.prepareStatement(
                         "SELECT reference,status,total,created_at,fulfilment FROM orders WHERE reference=?")) {
                statement.setString(1, reference.toUpperCase(Locale.ROOT));
                try (ResultSet result = statement.executeQuery()) {
                    if (result.next()) {
                        request.setAttribute("order", new Object[]{result.getString(1), result.getString(2),
                                result.getBigDecimal(3), result.getTimestamp(4), result.getString(5)});
                    }
                }
            } catch (Exception exception) {
                getServletContext().log("Order lookup failed", exception);
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/track.jsp").forward(request, response);
    }
}
