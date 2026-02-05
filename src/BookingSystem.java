import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BookingSystem {


    public void showAvailableRooms() {

        String sql = """
            SELECT room_number
            FROM rooms
            WHERE is_available = true
            ORDER BY room_number
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Available rooms:");

            boolean hasRooms = false;
            while (rs.next()) {
                hasRooms = true;
                System.out.println("Room " + rs.getInt("room_number"));
            }

            if (!hasRooms) {
                System.out.println("No available rooms.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void bookRoom(int roomNumber, Customer customer) {

        String checkRoom = """
            SELECT is_available
            FROM rooms
            WHERE room_number = ?
        """;

        String insertCustomer = """
            INSERT INTO customers (name, phone)
            VALUES (?, ?)
            RETURNING id
        """;

        String insertBooking = """
            INSERT INTO bookings (customer_id, room_number)
            VALUES (?, ?)
        """;

        String updateRoom = """
            UPDATE rooms
            SET is_available = false
            WHERE room_number = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(checkRoom)) {
                ps.setInt(1, roomNumber);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    System.out.println("Room does not exist.");
                    conn.rollback();
                    return;
                }

                if (!rs.getBoolean("is_available")) {
                    System.out.println("Room is already booked.");
                    conn.rollback();
                    return;
                }
            }

            int customerId;
            try (PreparedStatement ps = conn.prepareStatement(insertCustomer)) {
                ps.setString(1, customer.getName());
                ps.setString(2, customer.getPhone());

                ResultSet rs = ps.executeQuery();
                rs.next();
                customerId = rs.getInt(1);
            }

            try (PreparedStatement ps = conn.prepareStatement(insertBooking)) {
                ps.setInt(1, customerId);
                ps.setInt(2, roomNumber);
                ps.executeUpdate();
            }


            try (PreparedStatement ps = conn.prepareStatement(updateRoom)) {
                ps.setInt(1, roomNumber);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Room booked successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}