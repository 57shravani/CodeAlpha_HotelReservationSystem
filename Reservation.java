
import java.time.LocalDate;
import java.util.UUID;

public class Reservation {

    private String bookingId;
    private String customerName;
    private String phoneNumber;
    private Room room;
    private LocalDate checkInDate;
    private int numberOfNights;
    private double totalAmount;
    private boolean confirmed;

    public Reservation(String customerName,
                       String phoneNumber,
                       Room room,
                       LocalDate checkInDate,
                       int numberOfNights) {

        this.bookingId = UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();

        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.room = room;
        this.checkInDate = checkInDate;
        this.numberOfNights = numberOfNights;
        this.totalAmount = room.getPrice() * numberOfNights;
        this.confirmed = false;
    }

    public String getBookingId() {
        return bookingId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void confirmBooking() {
        confirmed = true;
    }

    public void cancelBooking() {
        confirmed = false;
        room.setAvailable(true);
    }

    public void displayBookingDetails() {
        System.out.println("\n===== BOOKING DETAILS =====");
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Phone Number: " + phoneNumber);
        System.out.println("Room Number: " + room.getRoomNumber());
        System.out.println("Room Type: " + room.getRoomType());
        System.out.println("Check-in Date: " + checkInDate);
        System.out.println("Number of Nights: " + numberOfNights);
        System.out.println("Total Amount: Rs. " + totalAmount);
        System.out.println("Status: " +
                (confirmed ? "Confirmed" : "Cancelled"));
    }


    public String getCustomerName() {
        return customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public int getNumberOfNights() {
        return numberOfNights;
    }

}
