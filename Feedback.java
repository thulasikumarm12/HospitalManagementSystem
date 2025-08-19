package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Feedback {
    private static Connection connection;
    private Scanner scanner;

    public Feedback(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void submitFeedback(int patientId) {
        System.out.print("Enter your comments: ");
        String comments = scanner.next();
        System.out.print("Rate us (1-5): ");
        int rating = scanner.nextInt();

        String query = "INSERT INTO feedback(patient_id, comments, rating) VALUES(?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, patientId);
            preparedStatement.setString(2, comments);
            preparedStatement.setInt(3, rating);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Feedback submitted successfully!");
            } else {
                System.out.println("Failed to submit feedback.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void viewFeedback() {
        String query = "SELECT p.name, f.comments, f.rating FROM feedback f JOIN patients p ON f.patient_id = p.id";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            System.out.println("Patient Feedback: ");
            System.out.println("+--------------------+--------------------------+--------+");
            System.out.println("| Patient Name       | Comments                 | Rating |");
            System.out.println("+--------------------+--------------------------+--------+");
            while (resultSet.next()) {
                String name = resultSet.getString("name");
                String comments = resultSet.getString("comments");
                int rating = resultSet.getInt("rating");
                System.out.printf("| %-18s | %-24s | %-6d |\n", name, comments, rating);
                System.out.println("+--------------------+--------------------------+--------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
