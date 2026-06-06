import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Timer;
import java.util.TimerTask;

class Event {
    private String name;
    private LocalDateTime dateTime;

    public Event(String name, LocalDateTime dateTime) {
        this.name = name;
        this.dateTime = dateTime;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    @Override
    public String toString() {
        return "Event: '" + name + "' at " + dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}

class EventComparator implements Comparator<Event> {
    @Override
    public int compare(Event e1, Event e2) {
        return e1.getDateTime().compareTo(e2.getDateTime());
    }
}

public class EventReminder {
    private PriorityQueue<Event> eventQueue;
    private Scanner scanner;
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public EventReminder() {
        eventQueue = new PriorityQueue<>(new EventComparator());
        scanner = new Scanner(System.in);
    }

    public void start() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new ReminderTask(eventQueue), 0, 10000); // Check every 10 seconds

        int choice;
        do {
            System.out.println("\n--- Event Reminder Menu ---");
            System.out.println("1. Add Event");
            System.out.println("2. View Next Event");
            System.out.println("3. View All Events");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        addEvent();
                        break;
                    case 2:
                        viewNextEvent();
                        break;
                    case 3:
                        viewAllEvents();
                        break;
                    case 4:
                        System.out.println("Exiting...");
                        timer.cancel();
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); 
                choice = 0;
            }
        } while (choice != 4);
    }

    private void addEvent() {
        System.out.print("Enter event name: ");
        String name = scanner.nextLine();

        LocalDateTime dateTime = null;
        while (dateTime == null) {
            System.out.print("Enter event date and time (yyyy-MM-dd HH:mm): ");
            String dateTimeStr = scanner.nextLine();
            try {
                dateTime = LocalDateTime.parse(dateTimeStr, formatter);
                if (dateTime.isBefore(LocalDateTime.now())) {
                    System.out.println("You cannot set an event in the past. Please enter a future date and time.");
                    dateTime = null; 
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date and time format. Please use yyyy-MM-dd HH:mm");
            }
        }

        eventQueue.add(new Event(name, dateTime));
        System.out.println("Event added successfully!");
    }

    private void viewNextEvent() {
        if (eventQueue.isEmpty()) {
            System.out.println("No upcoming events.");
        } else {
            System.out.println("Next event: " + eventQueue.peek());
        }
    }

   
    private void viewAllEvents() {
        if (eventQueue.isEmpty()) {
            System.out.println("No upcoming events.");
        } else {
            System.out.println("\n--- All Upcoming Events ---");
            PriorityQueue<Event> tempQueue = new PriorityQueue<>(eventQueue);
            while (!tempQueue.isEmpty()) {
                System.out.println(tempQueue.poll());
            }
            System.out.println("--------------------------");
        }
    }

    public static void main(String[] args) {
        EventReminder reminderApp = new EventReminder();
        reminderApp.start();
    }
}


class ReminderTask extends TimerTask {
    private PriorityQueue<Event> eventQueue;

    public ReminderTask(PriorityQueue<Event> eventQueue) {
        this.eventQueue = eventQueue;
    }

    @Override
    public void run() {
        while (!eventQueue.isEmpty() && eventQueue.peek().getDateTime().isBefore(LocalDateTime.now().plusMinutes(1))) {
            Event event = eventQueue.poll();
            System.out.println("\n\n--- REMINDER ---");
            System.out.println("It's time for your event: " + event.getName());
            System.out.println("----------------\n");
            System.out.print("Enter your choice: "); 
        }
    }
}
