import java.io.*;
import java.time.LocalDate;
import java.util.*;

// ================= INTERFACE =================
interface Displayable {
    void displayDetails();
}

// ================= BASE CLASS =================
abstract class Event implements Displayable {
    private int eventId;
    private String eventName;
    private String organizerName;
    private String eventDate;
    private static int idCounter = 1001;

    public Event(String eventName, String organizerName) {
        this.eventId = generateId();
        this.eventName = eventName;
        this.organizerName = organizerName;
        this.eventDate = LocalDate.now().toString();
    }

    private static synchronized int generateId() {
        return idCounter++;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public String getEventDate() {
        return eventDate;
    }

    // Polymorphism (Method Overriding)
    public abstract double calculateCost();

    public String toFileString() {
        return eventId + "," + eventName + "," + organizerName + "," + eventDate;
    }
}

// ================= CHILD CLASS 1 =================
class WeddingEvent extends Event {
    private int guests;

    public WeddingEvent(String name, String organizer, int guests) {
        super(name, organizer);
        this.guests = guests;
    }

    @Override
    public double calculateCost() {
        return guests * 1000;
    }

    @Override
    public void displayDetails() {
        System.out.println("\n--- Wedding Event ---");
        System.out.println("ID: " + getEventId());
        System.out.println("Name: " + getEventName());
        System.out.println("Organizer: " + getOrganizerName());
        System.out.println("Date Created: " + getEventDate());
        System.out.println("Guests: " + guests);
        System.out.println("Total Cost: Rs. " + calculateCost());
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ",Wedding," + guests + "," + calculateCost();
    }
}

// ================= CHILD CLASS 2 =================
class ConferenceEvent extends Event {
    private int participants;

    public ConferenceEvent(String name, String organizer, int participants) {
        super(name, organizer);
        this.participants = participants;
    }

    @Override
    public double calculateCost() {
        return participants * 500;
    }

    @Override
    public void displayDetails() {
        System.out.println("\n--- Conference Event ---");
        System.out.println("ID: " + getEventId());
        System.out.println("Name: " + getEventName());
        System.out.println("Organizer: " + getOrganizerName());
        System.out.println("Date Created: " + getEventDate());
        System.out.println("Participants: " + participants);
        System.out.println("Total Cost: Rs. " + calculateCost());
    }

    @Override
    public String toFileString() {
        return super.toFileString() + ",Conference," + participants + "," + calculateCost();
    }
}

// ================= MULTITHREADING =================
class SaveToFileThread extends Thread {
    private String data;

    public SaveToFileThread(String data) {
        this.data = data;
    }

    @Override
    public void run() {
        try (FileWriter fw = new FileWriter("events.txt", true);
             BufferedWriter bw = new BufferedWriter(fw)) {

            bw.write(data);
            bw.newLine();
            System.out.println("Data saved successfully in file (Threaded).");

        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
}

// ================= MAIN CLASS =================
public class Main {

    // Method Overloading (Polymorphism)
    public static void showMenu() {
        System.out.println("\n===== EVENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Create Wedding Event");
        System.out.println("2. Create Conference Event");
        System.out.println("3. View Saved Events");
        System.out.println("4. Exit");
        System.out.print("Choose option: ");
    }

    public static void showMenu(String message) {
        System.out.println(message);
        showMenu();
    }

    public static void viewEvents() {
        try (BufferedReader br = new BufferedReader(new FileReader("events.txt"))) {
            String line;
            System.out.println("\n--- Saved Events ---");
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (FileNotFoundException e) {
            System.out.println("No events found yet.");
        } catch (IOException e) {
            System.out.println("Error reading file.");
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            showMenu();

            try {
                choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {

                    case 1:
                        System.out.print("Enter Event Name: ");
                        String wName = sc.nextLine();

                        System.out.print("Enter Organizer Name: ");
                        String wOrg = sc.nextLine();

                        System.out.print("Enter Number of Guests: ");
                        int guests = sc.nextInt();

                        if (guests <= 0) {
                            throw new IllegalArgumentException("Guests must be positive.");
                        }

                        Event wedding = new WeddingEvent(wName, wOrg, guests);
                        wedding.displayDetails();

                        SaveToFileThread t1 = new SaveToFileThread(wedding.toFileString());
                        t1.start();
                        break;

                    case 2:
                        System.out.print("Enter Event Name: ");
                        String cName = sc.nextLine();

                        System.out.print("Enter Organizer Name: ");
                        String cOrg = sc.nextLine();

                        System.out.print("Enter Number of Participants: ");
                        int participants = sc.nextInt();

                        if (participants <= 0) {
                            throw new IllegalArgumentException("Participants must be positive.");
                        }

                        Event conference = new ConferenceEvent(cName, cOrg, participants);
                        conference.displayDetails();

                        SaveToFileThread t2 = new SaveToFileThread(conference.toFileString());
                        t2.start();
                        break;

                    case 3:
                        viewEvents();
                        break;

                    case 4:
                        System.out.println("Exiting System...");
                        System.exit(0);

                    default:
                        System.out.println("Invalid Choice.");
                }

            } catch (InputMismatchException e) {
                System.out.println("Invalid input type.");
                sc.nextLine();
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
