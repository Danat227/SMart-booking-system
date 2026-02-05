import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BookingSystem system = new BookingSystem();

        System.out.print("Enter your name: ");
        String name = sc.nextLine();

        System.out.print("Enter phone number: ");
        String phone = sc.nextLine();

        Customer customer = new Customer(name, phone);

        system.showAvailableRooms(); // 🔴 ВАЖНО

        System.out.print("Choose room number: ");
        int roomNumber = sc.nextInt();

        system.bookRoom(roomNumber, customer);
    }
}