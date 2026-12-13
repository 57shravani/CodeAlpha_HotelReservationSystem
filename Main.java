
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static Scanner sc = new Scanner(System.in);
    private static Hotel hotel = new Hotel();
    private static ArrayList<Reservation> bookings = new ArrayList<>();

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("   HOTEL RESERVATION SYSTEM");
            System.out.println("================================");
            System.out.println("1. View All Rooms");
            System.out.println("2. View Available Rooms");
            System.out.println("3. Book a Room");
            System.out.println("4. Cancel Booking");
            System.out.println("5. View All Bookings");
            System.out.println("6. View Saved Bookings");
            System.out.println("7. Exit");
            System.out.println("================================");

            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                choice = 0;
                continue;
            }

            switch (choice) {
                case 1:
                    hotel.displayAllRooms();
                    break;

                case 2:
                    hotel.displayAvailableRooms();
                    break;

                case 3:
                    bookRoom();
                    break;

                case 4:
                    cancelBooking();
                    break;

                case 5:
                    viewAllBookings();
                    break;

                case 6:
                    FileManager.displaySavedBookings();
                    break;

                case 7:
                    FileManager.saveBookings(bookings);
                    System.out.println("Thank you for using our Hotel!");
                    System.out.println("Program closed successfully.");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 7);

        sc.close();
    }

    // Book a room
    private static void bookRoom() {

        hotel.displayAvailableRooms();

        System.out.print("\nEnter Room Number: ");
        int roomNumber;

        try {
            roomNumber = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid room number.");
            return;
        }

        Room room = hotel.findRoom(roomNumber);

        if (room == null || !room.isAvailable()) {
            System.out.println("Room is not available!");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine().trim();

        if (name.isEmpty() || !phone.matches("[0-9]{10}")) {
            System.out.println("Enter a valid name and 10-digit phone number.");
            return;
        }

        System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
        LocalDate checkIn;

        try {
            checkIn = LocalDate.parse(sc.nextLine());

            if (checkIn.isBefore(LocalDate.now())) {
                System.out.println("Check-in date cannot be in the past.");
                return;
            }

        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        System.out.print("Enter Number of Nights: ");
        int nights;

        try {
            nights = Integer.parseInt(sc.nextLine());

            if (nights <= 0) {
                System.out.println("Number of nights must be greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid number of nights.");
            return;
        }

        Reservation reservation = new Reservation(
                name, phone, room, checkIn, nights
        );

        System.out.println("\n===== PAYMENT DETAILS =====");
        System.out.println("Room Type: " + room.getRoomType());
        System.out.println("Price per Night: Rs. " + room.getPrice());
        System.out.println("Number of Nights: " + nights);
        System.out.println("Total Amount: Rs. " +
                reservation.getTotalAmount());

        System.out.println("\n1. Pay Now");
        System.out.println("2. Cancel Payment");
        System.out.print("Enter your choice: ");

        String paymentChoice = sc.nextLine();

        if (paymentChoice.equals("1")) {

            System.out.println("Processing payment...");

            reservation.confirmBooking();
            room.setAvailable(false);
            bookings.add(reservation);

            System.out.println("\nPayment Successful!");
            System.out.println("Room booked successfully!");

            reservation.displayBookingDetails();

        } else {
            System.out.println("Payment cancelled. Booking not completed.");
        }
    }

    // Cancel a booking
    private static void cancelBooking() {

        System.out.print("Enter Booking ID to cancel: ");
        String bookingId = sc.nextLine().trim();

        for (Reservation booking : bookings) {

            if (booking.getBookingId().equalsIgnoreCase(bookingId)
                    && booking.isConfirmed()) {

                booking.cancelBooking();

                System.out.println("Booking cancelled successfully!");
                return;
            }
        }

        System.out.println("Active booking not found!");
    }

    // View all bookings
    private static void viewAllBookings() {

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        System.out.println("\n===== ALL BOOKINGS =====");

        for (Reservation booking : bookings) {
            booking.displayBookingDetails();
        }
    }
}
