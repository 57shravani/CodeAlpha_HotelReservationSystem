
import java.io.*;
import java.util.ArrayList;

public class FileManager {

    private static final String FILE_NAME = "bookings.txt";

    public static void saveBookings(ArrayList<Reservation> bookings) {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (Reservation booking : bookings) {

                if (booking.isConfirmed()) {

                    writer.write("Booking ID: " + booking.getBookingId());
                    writer.newLine();

                    writer.write("Customer Name: " + booking.getCustomerName());
                    writer.newLine();

                    writer.write("Phone Number: " + booking.getPhoneNumber());
                    writer.newLine();

                    writer.write("Room Number: " +
                            booking.getRoom().getRoomNumber());
                    writer.newLine();

                    writer.write("Room Type: " +
                            booking.getRoom().getRoomType());
                    writer.newLine();

                    writer.write("Check-in Date: " +
                            booking.getCheckInDate());
                    writer.newLine();

                    writer.write("Number of Nights: " +
                            booking.getNumberOfNights());
                    writer.newLine();

                    writer.write("Total Amount: Rs. " +
                            booking.getTotalAmount());
                    writer.newLine();

                    writer.write("Status: CONFIRMED");
                    writer.newLine();

                    writer.write("--------------------------------");
                    writer.newLine();
                }
            }

            System.out.println("Complete booking details saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving bookings: " + e.getMessage());
        }
    }

    public static void displaySavedBookings() {

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            System.out.println("No saved bookings found.");
            return;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;
            boolean found = false;

            System.out.println("\n===== SAVED BOOKING DETAILS =====");

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                found = true;
            }

            if (!found) {
                System.out.println("No saved bookings found.");
            }

        } catch (IOException e) {
            System.out.println("Error reading bookings: " + e.getMessage());
        }
    }
}
