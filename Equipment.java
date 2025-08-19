package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Equipment {
    private static final String AVAILABLE_STATUS = "Available";
    private Connection connection;

    public Equipment(Connection connection) {
        this.connection = connection;
    }

    public void viewAvailableEquipment() {
        String query = "SELECT * FROM equipment WHERE status = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, AVAILABLE_STATUS);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                System.out.println("Available Equipment: ");
                System.out.println("+----+--------------------+------------------+");
                System.out.println("| ID | Name               | Type             |");
                System.out.println("+----+--------------------+------------------+");
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("name");
                    String type = resultSet.getString("type");
                    System.out.printf("| %-2d | %-18s | %-16s |\n", id, name, type);
                    System.out.println("+----+--------------------+------------------+");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving available equipment: " + e.getMessage());
        }
    }

    public boolean checkEquipmentAvailability(int equipmentId) {
        String query = "SELECT status FROM equipment WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, equipmentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return AVAILABLE_STATUS.equals(resultSet.getString("status"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error checking equipment availability: " + e.getMessage());
        }
        return false;
    }

    public void addEquipment(String name, String type) {
        String query = "INSERT INTO equipment (name, type, status) VALUES (?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, type);
            preparedStatement.setString(3, AVAILABLE_STATUS);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Equipment added successfully!");
            } else {
                System.out.println("Failed to add equipment.");
            }
        } catch (SQLException e) {
            System.err.println("Error adding equipment: " + e.getMessage());
        }
    }
}
