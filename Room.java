package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Room {
    private Connection connection;

    public Room(Connection connection) {
        this.connection = connection;
    }

    public void bookRoom(int patientId, int roomNumber, String bookingDate) {
        // Check if the room is available
        if (isRoomAvailable(roomNumber)) {
            String bookingQuery = "INSERT INTO room_bookings(patient_id, room_number, booking_date) VALUES(?, ?, ?)";
            try {
                PreparedStatement preparedStatement = connection.prepareStatement(bookingQuery);
                preparedStatement.setInt(1, patientId);
                preparedStatement.setInt(2, roomNumber);
                preparedStatement.setString(3, bookingDate);
                int rowsAffected = preparedStatement.executeUpdate();
                
                if (rowsAffected > 0) {
                    // Update room status to 'Occupied'
                    updateRoomStatus(roomNumber, "Occupied");
                    System.out.println("Room booked successfully!");
                } else {
                    System.out.println("Failed to book room.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("Room is not available for booking.");
        }
    }

    public boolean isRoomAvailable(int roomNumber) {
        String query = "SELECT status FROM rooms WHERE room_number = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, roomNumber);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return "Available".equals(resultSet.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void updateRoomStatus(int roomNumber, String status) {
        String updateQuery = "UPDATE rooms SET status = ? WHERE room_number = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(updateQuery);
            preparedStatement.setString(1, status);
            preparedStatement.setInt(2, roomNumber);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void viewRoomDetails() {
        String query = "SELECT * FROM rooms";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Room Details: ");
            System.out.println("+------------+------------------+");
            System.out.println("| Room No.  | Status           |");
            System.out.println("+------------+------------------+");
            while (resultSet.next()) {
                int roomNumber = resultSet.getInt("room_number");
                String status = resultSet.getString("status");
                System.out.printf("| %-10s | %-16s |\n", roomNumber, status);
                System.out.println("+------------+------------------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
