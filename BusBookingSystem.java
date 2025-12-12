package PROJCT;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class BusBookingSystem {

    private static final Scanner sc = new Scanner(System.in);
    private static final List<Bus> buses = new ArrayList<>();
    private static final List<Booking> bookings = new ArrayList<>();
    private static int nextBusId = 1;
    private static int nextTicketId = 1001;

    // Models 
    static class Bus {
        int busId;
        String from;
        String to;
        String date; 
        String time; 
        int capacity;
        boolean[] seats; 

        Bus(int busId, String from, String to, String date, String time, int capacity) {
            this.busId = busId;
            this.from = from;
            this.to = to;
            this.date = date;
            this.time = time;
            this.capacity = capacity;
            this.seats = new boolean[capacity];
        }

        int availableSeats() {
            int c = 0;
            for (boolean s : seats) if (!s) c++;
            return c;
        }

        int bookNextAvailableSeat() {
            for (int i = 0; i < capacity; i++) {
                if (!seats[i]) {
                    seats[i] = true;
                    return i + 1;
                }
            }
            return -1; // full
        }

        boolean cancelSeat(int seatNumber) {
            if (seatNumber < 1 || seatNumber > capacity) return false;
            if (seats[seatNumber - 1]) {
                seats[seatNumber - 1] = false;
                return true;
            }
            return false;
        }

        @Override
        public String toString() {
            return String.format("BusID:%d | %s -> %s | %s %s | Seats:%d/%d",
                    busId, from, to, date, time, availableSeats(), capacity);
        }
    }

    static class Booking {
        int ticketId;
        int busId;
        String passengerName;
        int seatNumber;

        Booking(int ticketId, int busId, String passengerName, int seatNumber) {
            this.ticketId = ticketId;
            this.busId = busId;
            this.passengerName = passengerName;
            this.seatNumber = seatNumber;
        }

        @Override
        public String toString() {
            return String.format("Ticket:%d | Bus:%d | Name:%s | Seat:%d", ticketId, busId, passengerName, seatNumber);
        }
    }

    // --- Main Menu & Actions ---
    public static void main(String[] args) {
 
        while (true) {
            showMenu();
            int choice = readInt("Choose option: ");
            switch (choice) {
                case 1 -> addBus();
                case 2 -> viewBuses();
                case 3 -> bookTicket();
                case 4 -> viewBookings();
                case 5 -> cancelBooking();
                case 6 -> searchBuses();
                case 0 -> {
                    System.out.println("Exiting. Bye!");
                    return;
                }
                default -> System.out.println("Invalid option. Try again.");
            }
            System.out.println();
        }
    }

    private static void showMenu() {
        System.out.println("=== Bus Booking Management System ===");
        System.out.println("1. Add Bus");
        System.out.println("2. View Buses");
        System.out.println("3. Book Ticket");
        System.out.println("4. View Bookings");
        System.out.println("5. Cancel Booking");
        System.out.println("6. Search Buses by Route");
        System.out.println("0. Exit");
    }

    private static void addBus() {
        System.out.println("--- Add Bus ---");
        String from = readString("From: ");
        String to = readString("To: ");
        String date = readString("Date (YYYY-MM-DD): ");
        String time = readString("Time (HH:MM): ");
        int capacity = readInt("Capacity (number of seats): ");
        if (capacity <= 0) {
            System.out.println("Capacity must be positive.");
            return;
        }
        Bus b = new Bus(nextBusId++, from, to, date, time, capacity);
        buses.add(b);
        System.out.println("Bus added: " + b);
    }

    private static void viewBuses() {
        System.out.println("--- Available Buses ---");
        if (buses.isEmpty()) {
            System.out.println("No buses added yet.");
            return;
        }
        for (Bus b : buses) {
            System.out.println(b);
        }
    }

    private static void bookTicket() {
        System.out.println("--- Book Ticket ---");
        if (buses.isEmpty()) {
            System.out.println("No buses available.");
            return;
        }
        viewBuses();
        int busId = readInt("Enter BusID to book on: ");
        Bus bus = findBusById(busId);
        if (bus == null) {
            System.out.println("Invalid BusID.");
            return;
        }
        if (bus.availableSeats() == 0) {
            System.out.println("Sorry, bus is full.");
            return;
        }
        String name = readString("Passenger Name: ");
        int seat = bus.bookNextAvailableSeat();
        if (seat == -1) {
            System.out.println("Booking failed.");
            return;
        }
        Booking booking = new Booking(nextTicketId++, busId, name, seat);
        bookings.add(booking);
        System.out.println("Booking successful! " + booking);
    }

    private static void viewBookings() {
        System.out.println("--- Bookings ---");
        if (bookings.isEmpty()) {
            System.out.println("No bookings yet.");
            return;
        }
        System.out.println("1. View All\n2. View by BusID");
        int ch = readInt("Choose: ");
        if (ch == 2) {
            int busId = readInt("Enter BusID: ");
            boolean found = false;
            for (Booking bk : bookings) {
                if (bk.busId == busId) {
                    System.out.println(bk);
                    found = true;
                }
            }
            if (!found) System.out.println("No bookings for BusID " + busId);
        } else {
            for (Booking bk : bookings) System.out.println(bk);
        }
    }

    private static void cancelBooking() {
        System.out.println("--- Cancel Booking ---");
        int ticketId = readInt("Enter Ticket ID to cancel: ");
        Booking toRemove = null;
        for (Booking bk : bookings) {
            if (bk.ticketId == ticketId) {
                toRemove = bk;
                break;
            }
        }
        if (toRemove == null) {
            System.out.println("Ticket not found.");
            return;
        }
        Bus bus = findBusById(toRemove.busId);
        if (bus != null) {
            boolean ok = bus.cancelSeat(toRemove.seatNumber);
            if (!ok) {
                System.out.println("Warning: seat wasn't marked booked. Still removing booking record.");
            }
        }
        bookings.remove(toRemove);
        System.out.println("Booking cancelled: " + toRemove);
    }

    private static void searchBuses() {
        System.out.println("--- Search Buses ---");
        String from = readString("From: ");
        String to = readString("To: ");
        boolean found = false;
        for (Bus b : buses) {
            if (b.from.equalsIgnoreCase(from.trim()) && b.to.equalsIgnoreCase(to.trim())) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No buses found for this route.");
    }

    private static Bus findBusById(int id) {
        for (Bus b : buses) if (b.busId == id) return b;
        return null;
    }

    // --- Utility input helpers 
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

   
}