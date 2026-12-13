
import java.util.ArrayList;

public class Hotel {

    private ArrayList<Room> rooms;

    public Hotel() {
        rooms = new ArrayList<>();

        // Adding hotel rooms
        rooms.add(new Room(101, "Standard", 1500));
        rooms.add(new Room(102, "Standard", 1500));
        rooms.add(new Room(201, "Deluxe", 2500));
        rooms.add(new Room(202, "Deluxe", 2500));
        rooms.add(new Room(301, "Suite", 4000));
        rooms.add(new Room(302, "Suite", 4000));
    }

    public void displayAllRooms() {
        System.out.println("\n===== HOTEL ROOMS =====");

        for (Room room : rooms) {
            room.displayRoomDetails();
            System.out.println("----------------------");
        }
    }

    public Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }

        return null;
    }

    public void displayAvailableRooms() {
        System.out.println("\n===== AVAILABLE ROOMS =====");

        for (Room room : rooms) {
            if (room.isAvailable()) {
                room.displayRoomDetails();
                System.out.println("----------------------");
            }
        }
    }
}
