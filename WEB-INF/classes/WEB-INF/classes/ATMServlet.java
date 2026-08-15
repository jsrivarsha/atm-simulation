import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.annotation.WebServlet;

@WebServlet("/atm")
public class ATMServlet extends HttpServlet {

    // Database settings
    // Render will provide these values using Environment Variables.
    private static final String URL =
            System.getenv("DB_URL") != null
            ? System.getenv("DB_URL")
            : "jdbc:mysql://localhost:3306/atmdb";

    private static final String USER =
            System.getenv("DB_USER") != null
            ? System.getenv("DB_USER")
            : "root";

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD") != null
            ? System.getenv("DB_PASSWORD")
            : "";

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(
                    URL, USER, PASSWORD
            );

            // LOGIN / PIN CHECK
            if ("login".equals(action)) {

                String pin = request.getParameter("pin");

                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM account WHERE pin = ?"
                );

                ps.setString(1, pin);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    out.print("success");
                } else {
                    out.print("invalid");
                }

                rs.close();
                ps.close();
            }

            // CHECK BALANCE
            else if ("check".equals(action)) {

                PreparedStatement ps = con.prepareStatement(
                        "SELECT balance FROM account WHERE id = 1"
                );

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    double balance =
                            rs.getDouble("balance");

                    out.print(balance);
                }

                rs.close();
                ps.close();
            }

            // DEPOSIT MONEY
            else if ("deposit".equals(action)) {

                double amount = Double.parseDouble(
                        request.getParameter("amount")
                );

                if (amount <= 0) {

                    out.print("Invalid amount");

                } else {

                    PreparedStatement ps =
                            con.prepareStatement(
                            "UPDATE account SET balance = balance + ? WHERE id = 1"
                    );

                    ps.setDouble(1, amount);

                    ps.executeUpdate();

                    ps.close();

                    PreparedStatement ps2 =
                            con.prepareStatement(
                            "SELECT balance FROM account WHERE id = 1"
                    );

                    ResultSet rs = ps2.executeQuery();

                    if (rs.next()) {

                        double balance =
                                rs.getDouble("balance");

                        out.print(
                                "Deposit successful. Current Balance: Rs."
                                + balance
                        );
                    }

                    rs.close();
                    ps2.close();
                }
            }

            // WITHDRAW MONEY
            else if ("withdraw".equals(action)) {

                double amount = Double.parseDouble(
                        request.getParameter("amount")
                );

                if (amount <= 0) {

                    out.print("Invalid amount");

                } else {

                    PreparedStatement check =
                            con.prepareStatement(
                            "SELECT balance FROM account WHERE id = 1"
                    );

                    ResultSet rs = check.executeQuery();

                    double balance = 0;

                    if (rs.next()) {

                        balance =
                                rs.getDouble("balance");
                    }

                    rs.close();
                    check.close();

                    if (amount > balance) {

                        out.print("Insufficient Balance");

                    } else {

                        PreparedStatement ps =
                                con.prepareStatement(
                                "UPDATE account SET balance = balance - ? WHERE id = 1"
                        );

                        ps.setDouble(1, amount);

                        ps.executeUpdate();

                        ps.close();

                        double newBalance =
                                balance - amount;

                        out.print(
                                "Withdrawal successful. Current Balance: Rs."
                                + newBalance
                        );
                    }
                }
            }

            // RESET BALANCE TO ZERO
            else if ("reset".equals(action)) {

                PreparedStatement ps =
                        con.prepareStatement(
                        "UPDATE account SET balance = 0 WHERE id = 1"
                );

                ps.executeUpdate();

                ps.close();

                out.print("Account reset successfully. Current Balance: Rs.0");
            }

            else {

                out.print("Invalid action");
            }

            con.close();

        } catch (Exception e) {

            out.print("Error: " + e.getMessage());
        }
    }
}
