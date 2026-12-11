import java.io.*;
import javax.swing.DefaultListModel;

/*
 * AIRPORT LOGIC  (all the code / data structures, no screen code here)
 *
 * DSA used:
 *   Array              -> flights[]            (AirportLogic)
 *   Singly Linked List -> passengers of flight (Flight, PassengerNode)
 *   Doubly Linked List -> activity history     (PassengerHistory, HistoryNode)
 *   Queue (FIFO)       -> boarding order       (PassengerQueue, QueueNode)
 *   Stack (LIFO)       -> undo booking         (BookingStack, StackNode)
 *   Recursion          -> Flight.collectPassengers()
 * File handling        -> saveData() / loadData()  (airport_data.txt)
 */
/*
 * Holds all program data (flights array, history, queue, stack)
 * and the file handling (save / load).
 *
 * Every field and method here is static, so the whole program (console
 * version and GUI version) shares one single copy of the data.
 */
public class AirportLogic {

    // =====================================================================
    // 1. PROGRAM DATA
    // =====================================================================

    // Maximum number of flights the array can hold
    static final int MAX_FLIGHTS = 20;

    // Name of the text file used to save and load the data
    static final String FILE_NAME = "airport_data.txt";

    // Array: stores all flights
    static Flight[] flights = new Flight[MAX_FLIGHTS];

    // How many flights are stored right now (also the next free index of the array)
    static int flightCount = 0;

    // Doubly linked list: record of everything that happens in the program
    static PassengerHistory history = new PassengerHistory();

    // Queue (FIFO): passengers waiting to board, in booking order
    static PassengerQueue boardingQueue = new PassengerQueue();

    // Stack (LIFO): bookings in the order they were made, used for undo
    static BookingStack undoStack = new BookingStack();

    // ID given to the next passenger; it increases by 1 after every booking
    static int nextPassengerId = 1001;


    // The data structure classes (HistoryNode, PassengerHistory, QueueNode,
    // PassengerQueue, StackNode, BookingStack) are written below this class.


    // =====================================================================
    // 2. HELPERS + FILE HANDLING
    // =====================================================================

    // Searches the flights array for a flight code (ignores upper/lower case).
    // Returns the Flight if found, otherwise null.   Time: O(n)
    static Flight findFlight(String code) {
        for (int i = 0; i < flightCount; i++) {
            if (flights[i].code.equalsIgnoreCase(code)) return flights[i];
        }
        return null;
    }

    // Searches every flight's passenger list for a passenger ID.
    // Returns the Passenger if found, otherwise null.
    static Passenger findPassenger(int id) {
        for (int i = 0; i < flightCount; i++) {
            PassengerNode cur = flights[i].passengerHead;   // start from first passenger of this flight
            while (cur != null) {
                if (cur.data.id == id) return cur.data;     // ID matched
                cur = cur.next;                             // move to the next passenger
            }
        }
        return null;                                        // not found in any flight
    }

    // The file uses "|" to separate values, so remove it from user input
    // (otherwise a "|" typed by the user would break the file format)
    static String clean(String text) {
        return text.replace("|", " ").trim();
    }

    // Creates two sample flights, used when there is no saved file yet
    static void seedData() {
        flights[flightCount++] = new Flight("PK101", "Lahore", 3);       // flightCount++ stores, then increases
        flights[flightCount++] = new Flight("PK202", "Islamabad", 2);
        history.add("System started. Sample flights PK101 and PK202 created.");
    }

    // Writes all data to the text file. Each line starts with a label:
    //   NEXTID|1003
    //   FLIGHT|code|destination|capacity
    //   PASSENGER|id|name|flightCode|boarded
    //   HISTORY|message
    // Returns a message that the screen can show (success or error).
    static String saveData() {
        // try-with-resources: the file is closed automatically at the end
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            out.println("NEXTID|" + nextPassengerId);

            // Write every flight, followed by its passengers
            for (int i = 0; i < flightCount; i++) {
                Flight f = flights[i];
                out.println("FLIGHT|" + f.code + "|" + f.destination + "|" + f.capacity);
                PassengerNode cur = f.passengerHead;
                while (cur != null) {
                    Passenger p = cur.data;
                    out.println("PASSENGER|" + p.id + "|" + p.name + "|" + p.flightCode + "|" + p.boarded);
                    cur = cur.next;
                }
            }

            // Write the history from the oldest message to the newest
            HistoryNode h = history.head;
            while (h != null) {
                out.println("HISTORY|" + h.message);
                h = h.next;
            }
            return "Data saved to " + FILE_NAME;
        } catch (IOException e) {
            return "Could not save data: " + e.getMessage();
        }
    }

    // Reads the text file and rebuilds all data.
    // Returns false if there is no file yet (or it is damaged), true if loaded.
    static boolean loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return false;                   // first run: no saved data

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {    // read one line at a time
                String[] parts = line.split("\\|");         // split the line at every "|"

                // parts[0] is the label that tells what kind of line this is
                if (parts[0].equals("NEXTID")) {
                    nextPassengerId = Integer.parseInt(parts[1]);
                } else if (parts[0].equals("FLIGHT")) {
                    flights[flightCount++] = new Flight(parts[1], parts[2], Integer.parseInt(parts[3]));
                } else if (parts[0].equals("PASSENGER")) {
                    Passenger p = new Passenger(Integer.parseInt(parts[1]), parts[2], parts[3]);
                    p.boarded = Boolean.parseBoolean(parts[4]);
                    Flight f = findFlight(p.flightCode);    // find the flight this passenger belongs to
                    if (f != null) f.addPassenger(p);
                } else if (parts[0].equals("HISTORY")) {
                    // substring keeps the whole message even if it contains "|"
                    history.add(line.substring("HISTORY|".length()));
                }
            }
        } catch (IOException | RuntimeException e) {
            // Corrupt file: start fresh
            flightCount = 0;
            flights = new Flight[MAX_FLIGHTS];
            history = new PassengerHistory();
            nextPassengerId = 1001;
            return false;
        }

        // Rebuild boarding queue (not boarded yet, in booking order).
        // The queue is not saved in the file, so it is rebuilt from the passenger IDs.
        for (int id = 1001; id < nextPassengerId; id++) {
            Passenger p = findPassenger(id);
            if (p != null && !p.boarded) boardingQueue.enqueue(p);
        }
        return true;
    }
}

// ---------------------------------------------------------------------
// Passenger: information about one booked passenger
// ---------------------------------------------------------------------
class Passenger {
    int id;                      // unique ID, given automatically (starts from 1001)
    String name, flightCode;     // passenger name and the flight he/she booked
    boolean boarded;             // true once the passenger has boarded

    // Constructor: fills the fields when the object is created
    Passenger(int id, String name, String flightCode) {
        this.id = id;
        this.name = name;
        this.flightCode = flightCode;
    }
}

// ---------------------------------------------------------------------
// PassengerNode: one box of the singly linked list of a flight
// (data = the passenger, next = the next box in the list)
// ---------------------------------------------------------------------
class PassengerNode {
    Passenger data;
    PassengerNode next;

    PassengerNode(Passenger data) {
        this.data = data;
    }
}

// ---------------------------------------------------------------------
// Flight: one flight and its own singly linked list of passengers
// ---------------------------------------------------------------------
class Flight {
    String code, destination;      // e.g. PK101, Lahore
    int capacity, booked;          // total seats and seats already booked
    PassengerNode passengerHead;   // first node of the passenger list (null = no passengers)

    Flight(String code, String destination, int capacity) {
        this.code = code;
        this.destination = destination;
        this.capacity = capacity;
    }

    // Adds a passenger at the END of the linked list.   Time: O(p)
    void addPassenger(Passenger p) {
        PassengerNode n = new PassengerNode(p);   // put the passenger in a new node
        if (passengerHead == null) {
            passengerHead = n;                    // list was empty: new node becomes the first node
        } else {
            PassengerNode cur = passengerHead;
            while (cur.next != null) cur = cur.next;   // walk to the last node
            cur.next = n;                              // link the new node after it
        }
        booked++;                                 // one more seat is taken
    }

    // Removes the passenger with the given ID from the linked list.   Time: O(p)
    void removePassenger(int id) {
        PassengerNode cur = passengerHead, prev = null;   // prev = node just before cur
        while (cur != null) {
            if (cur.data.id == id) {                      // passenger found
                if (prev == null) passengerHead = cur.next;   // removing the first node
                else prev.next = cur.next;                    // skip over the removed node
                booked--;                                     // one seat is free again
                return;
            }
            prev = cur;                                   // move both pointers one step forward
            cur = cur.next;
        }
    }

    // Recursion: adds every passenger to the screen list, node by node
    // Base case: node == null (end of list). Otherwise add this passenger,
    // then call the same method for the next node.
    void collectPassengers(PassengerNode node, DefaultListModel<Passenger> model) {
        if (node == null) return;                     // base case: stop
        model.addElement(node.data);                  // handle the current node
        collectPassengers(node.next, model);          // recursive call for the rest of the list
    }

    // Recursion: builds the passenger list text node by node
    // Returns "this passenger's line" + "text of the rest of the list"
    String passengersText(PassengerNode node) {
        if (node == null) return "";                  // base case: empty text at the end of the list
        String line = "ID " + node.data.id + "   |   " + node.data.name
                + (node.data.boarded ? "   [BOARDED]" : "") + "\n";   // add [BOARDED] only if boarded
        return line + passengersText(node.next);      // join with the text of the remaining nodes
    }
}

// ---------------------------------------------------------------------
// HistoryNode: one box of the doubly linked list (one history message)
// It has two links: prev (the older message) and next (the newer message)
// ---------------------------------------------------------------------
class HistoryNode {
    String message;
    HistoryNode prev, next;

    HistoryNode(String message) {
        this.message = message;
    }
}

// ---------------------------------------------------------------------
// PassengerHistory: doubly linked list of activity messages.
// It can be read from oldest to newest (forward) or newest to oldest (backward).
// ---------------------------------------------------------------------
class PassengerHistory {
    HistoryNode head, tail;   // head = oldest message, tail = newest message

    // Adds a new message at the end (tail).   Time: O(1)
    void add(String message) {
        HistoryNode n = new HistoryNode(message);
        if (tail == null) {
            head = tail = n;          // list was empty: the node is both head and tail
        } else {
            tail.next = n;            // old last node points forward to the new node
            n.prev = tail;            // new node points back to the old last node
            tail = n;                 // new node is now the tail
        }
    }

    // Copies the history into a screen list model.
    // forward = true: oldest first (head to tail), false: newest first (tail to head)
    void fillModel(boolean forward, DefaultListModel<String> model) {
        HistoryNode cur = forward ? head : tail;
        while (cur != null) {
            model.addElement(cur.message);
            cur = forward ? cur.next : cur.prev;      // go forward with next, backward with prev
        }
    }

    // Returns the whole history as one text (forward or backward)
    String toText(boolean forward) {
        if (head == null) return "No history yet.";
        StringBuilder sb = new StringBuilder();       // StringBuilder joins text efficiently
        HistoryNode cur = forward ? head : tail;
        while (cur != null) {
            sb.append(cur.message).append("\n");
            cur = forward ? cur.next : cur.prev;
        }
        return sb.toString();
    }
}

// ---------------------------------------------------------------------
// QueueNode: one box of the boarding queue (a passenger and the next box)
// ---------------------------------------------------------------------
class QueueNode {
    Passenger data;
    QueueNode next;

    QueueNode(Passenger data) {
        this.data = data;
    }
}

// ---------------------------------------------------------------------
// PassengerQueue: FIFO queue (first in, first out) for boarding.
// Passengers join at the rear and board from the front.
// ---------------------------------------------------------------------
class PassengerQueue {
    QueueNode front, rear;    // front = next to board, rear = last in the line

    // Adds a passenger at the rear of the queue.   Time: O(1)
    void enqueue(Passenger p) {
        QueueNode n = new QueueNode(p);
        if (rear == null) {
            front = rear = n;         // queue was empty: node is both front and rear
        } else {
            rear.next = n;            // link the new node after the current rear
            rear = n;                 // new node is now the rear
        }
    }

    // Removes and returns the passenger at the front (null if the queue is empty).   Time: O(1)
    Passenger dequeue() {
        if (front == null) return null;
        Passenger p = front.data;     // remember the passenger who is leaving the line
        front = front.next;           // second passenger becomes the front
        if (front == null) rear = null;   // queue became empty, so rear must be empty too
        return p;
    }

    // Checks whether a passenger with this ID is waiting in the queue.   Time: O(q)
    boolean contains(int id) {
        QueueNode cur = front;
        while (cur != null) {
            if (cur.data.id == id) return true;
            cur = cur.next;
        }
        return false;
    }

    // Removes a passenger from anywhere in the queue (used by Undo).   Time: O(q)
    void remove(int id) {
        QueueNode cur = front, prev = null;     // prev = node just before cur
        while (cur != null) {
            if (cur.data.id == id) {
                if (prev == null) front = cur.next;   // removing the front node
                else prev.next = cur.next;            // skip over the removed node
                if (cur == rear) rear = prev;         // removed the last node: rear moves back
                if (front == null) rear = null;       // queue became empty
                return;
            }
            prev = cur;
            cur = cur.next;
        }
    }
}

// ---------------------------------------------------------------------
// StackNode: one box of the undo stack (a passenger and the box below it)
// ---------------------------------------------------------------------
class StackNode {
    Passenger data;
    StackNode next;

    StackNode(Passenger data) {
        this.data = data;
    }
}

// ---------------------------------------------------------------------
// BookingStack: LIFO stack (last in, first out) used to undo bookings.
// The most recent booking is always on top.
// ---------------------------------------------------------------------
class BookingStack {
    StackNode top;    // top = the latest booking (null = stack is empty)

    // Puts a booking on top of the stack.   Time: O(1)
    void push(Passenger p) {
        StackNode n = new StackNode(p);
        n.next = top;       // new node points to the old top
        top = n;            // new node becomes the top
    }

    // Removes and returns the latest booking (null if the stack is empty).   Time: O(1)
    Passenger pop() {
        if (top == null) return null;
        Passenger p = top.data;     // remember the top passenger
        top = top.next;             // the booking below becomes the new top
        return p;
    }
}
