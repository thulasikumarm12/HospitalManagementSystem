package Hospital_ManagementSystem;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static final String password = "****";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        
        Scanner scanner = new Scanner(System.in);
        
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection);
            Room room = new Room(connection);
            Equipment equipment = new Equipment(connection);
            Feedback feedback = new Feedback(connection, scanner);

            while (true) {
                System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctors");
                System.out.println("4. Book Appointment");
                System.out.println("5. Show Appointments");
                System.out.println("6. Book Room");
                System.out.println("7. Room Details");
                System.out.println("8. View Available Equipment");
                System.out.println("9. Submit Feedback");
                System.out.println("10. View Feedback");
                System.out.println("11. Add Equipment"); // New option
                System.out.println("12. Exit");
                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        patient.addPatient();
                        break;
                    case 2:
                        patient.viewPatients();
                        break;
                    case 3:
                        doctor.viewDoctors();
                        break;
                    case 4:
                        bookAppointment(patient, doctor, connection, scanner);
                        break;
                    case 5:
                        showAppointments(connection);
                        break;
                    case 6:
                        System.out.print("Enter Patient ID: ");
                        int patientId = scanner.nextInt();
                        System.out.print("Enter Room Number: ");
                        int roomNumber = scanner.nextInt();
                        System.out.print("Enter Booking Date (YYYY-MM-DD): ");
                        String bookingDate = scanner.next();
                        room.bookRoom(patientId, roomNumber, bookingDate);
                        break;
                    case 7:
                        room.viewRoomDetails();
                        break;
                    case 8:
                        equipment.viewAvailableEquipment();
                        break;
                    case 9:
                        System.out.print("Enter your Patient ID: ");
                        int feedbackPatientId = scanner.nextInt();
                        feedback.submitFeedback(feedbackPatientId);
                        break;
                    case 10:
                        feedback.viewFeedback();
                        break;
                    case 11: // Handle adding equipment
                        System.out.print("Enter Equipment Name: ");
                        String equipmentName = scanner.next();
                        System.out.print("Enter Equipment Type: ");
                        String equipmentType = scanner.next();
                        equipment.addEquipment(equipmentName, equipmentType);
                        break;
                    case 12:
                        System.out.println("THANK YOU FOR USING THE HOSPITAL MANAGEMENT SYSTEM!");
                        return;
                    default:
                        System.out.println("Enter a valid choice!");
                        break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
        System.out.print("Enter Patient Id: ");
        int patientId = scanner.nextInt();
        System.out.print("Enter Doctor Id: ");
        int doctorId = scanner.nextInt();
        System.out.print("Enter appointment date (YYYY-MM-DD): ");
        String appointmentDate = scanner.next();
        
        if (patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)) {
            if (checkDoctorAvailability(doctorId, appointmentDate, connection)) {
                String query = "INSERT INTO appointments(patient_id, doctor_id, appointment_date) VALUES(?, ?, ?)";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(query);
                    preparedStatement.setInt(1, patientId);
                    preparedStatement.setInt(2, doctorId);
                    preparedStatement.setString(3, appointmentDate);
                    int rowsAffected = preparedStatement.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Appointment Booked!");
                    } else {
                        System.out.println("Failed to Book Appointment!");
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("Doctor not available on this date!");
            }
        } else {
            System.out.println("Either doctor or patient doesn't exist!");
        }
    }

    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, doctorId);
            preparedStatement.setString(2, appointmentDate);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void showAppointments(Connection connection) {
        String query = "SELECT a.id, p.name AS patient_name, d.name AS doctor_name, a.appointment_date " +
                       "FROM appointments a JOIN patients p ON a.patient_id = p.id " +
                       "JOIN doctors d ON a.doctor_id = d.id";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Appointments:");
            System.out.println("+--------------+--------------------+--------------------+----------------+");
            System.out.println("| Appointment  | Patient            | Doctor             | Date           |");
            System.out.println("+--------------+--------------------+--------------------+----------------+");
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String patientName = resultSet.getString("patient_name");
                String doctorName = resultSet.getString("doctor_name");
                String date = resultSet.getString("appointment_date");
                System.out.printf("| %-12d | %-18s | %-18s | %-14s |\n", id, patientName, doctorName, date);
                System.out.println("+--------------+--------------------+--------------------+----------------+");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

