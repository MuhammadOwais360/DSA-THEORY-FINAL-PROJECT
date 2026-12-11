import javax.swing.*;  // import javax.swing.*
import javax.swing.border.EmptyBorder;  // import javax.swing.border.EmptyBorder
import javax.swing.plaf.basic.BasicScrollBarUI;  // import javax.swing.plaf.basic.BasicScrollBarUI
import java.awt.*;  // import java.awt.*
import java.awt.event.*;  // import java.awt.event.*
import java.awt.geom.Path2D;  // import java.awt.geom.Path2D
import java.awt.geom.RoundRectangle2D;  // import java.awt.geom.RoundRectangle2D

/*
 * AIRPORT GUI  (all the screen code, Java Swing)
 *
 * AirportSimulatorGUI = the main window.
 * Below it: Theme (colors/fonts) and the custom buttons, fields, lists and header.
 * It uses the data and logic from AirportLogic.java.
 */
public class AirportSimulatorGUI extends JFrame {  // class AirportSimulatorGUI

    // ---------------------- window fields ----------------------
    // List models hold the data; the lists display it on screen
    DefaultListModel<Flight> flightModel = new DefaultListModel<>();  // data model: flightModel
    EmptyList<Flight> flightList = new EmptyList<>(flightModel);  // on-screen list: flightList
    DefaultListModel<Passenger> passengerModel = new DefaultListModel<>();  // data model: passengerModel
    EmptyList<Passenger> passengerList = new EmptyList<>(passengerModel);  // on-screen list: passengerList
    DefaultListModel<Passenger> queueModel = new DefaultListModel<>();  // data model: queueModel
    EmptyList<Passenger> queueList = new EmptyList<>(queueModel);  // on-screen list: queueList
    DefaultListModel<String> historyModel = new DefaultListModel<>();  // data model: historyModel
    EmptyList<String> historyList = new EmptyList<>(historyModel);  // on-screen list: historyList

    // Labels for titles, status bar and the four counters
    JLabel passengerTitle = new JLabel("Select a flight");  // create label passengerTitle
    JLabel tabCaption = new JLabel("Singly linked list + recursion");  // create label tabCaption
    JLabel status = new JLabel("Ready");  // create label status
    Dot statusDot = new Dot();  // define statusDot
    JLabel stFlights = new JLabel("0");  // create label stFlights
    JLabel stPassengers = new JLabel("0");  // create label stPassengers
    JLabel stWaiting = new JLabel("0");  // create label stWaiting
    JLabel stBoarded = new JLabel("0");  // create label stBoarded
    // Input fields of the 'Add New Flight' form
    RoundField codeField = new RoundField(8, "Flight code  (e.g. PK303)");  // create input field codeField
    RoundField destField = new RoundField(8, "Destination");  // create input field destField
    RoundField capField = new RoundField(8, "Seat capacity");  // create input field capField
    // CardLayout switches between the three tabs
    CardLayout cards = new CardLayout();  // define cards
    JPanel cardPanel;  // variable cardPanel
    boolean historyForward = true;  // define historyForward

    // Builds the main window and loads the current data
    AirportSimulatorGUI() {  // method AirportSimulatorGUI
        super("Airport Flight & Passenger Management");  // call the parent class
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);  // set DefaultCloseOperation
        setSize(1120, 720);  // set size
        setMinimumSize(new Dimension(1000, 640));  // set size
        setLocationRelativeTo(null);  // set LocationRelativeTo
        getContentPane().setBackground(Theme.BG);  // set background colour
        setLayout(new BorderLayout());  // set Layout

        add(buildHeader(), BorderLayout.NORTH);  // place at window NORTH

        JPanel body = new JPanel(new BorderLayout(16, 0));  // create panel body
        body.setBackground(Theme.BG);  // set background colour
        body.setBorder(new EmptyBorder(16, 16, 6, 16));  // set padding / border
        body.add(buildFlightPanel(), BorderLayout.WEST);  // add the FlightPanel section
        body.add(buildMain(), BorderLayout.CENTER);  // add the Main section
        add(body, BorderLayout.CENTER);  // place at window CENTER

        add(buildBottom(), BorderLayout.SOUTH);  // place at window SOUTH

        // Save data to file before the window closes
        addWindowListener(new WindowAdapter() {  // method addWindowListener
            @Override  // overrides a parent method
            public void windowClosing(WindowEvent e) {  // method windowClosing
                AirportLogic.saveData();  // save data to file
                dispose();  // close the window
                System.exit(0);  // end the program
            }
        });

        refreshAll();  // run refreshAll
        if (flightModel.size() > 0) flightList.setSelectedIndex(0);  // check condition
    }

    // ---------------------- building the screen ----------------------
    // Small grey heading used above a section
    JLabel sectionTitle(String text) {  // method sectionTitle
        JLabel l = new JLabel(text);  // create label l
        l.setFont(Theme.font(Font.BOLD, 12));  // set font
        l.setForeground(Theme.MUTED);  // set text colour
        l.setBorder(new EmptyBorder(0, 4, 0, 0));  // set padding / border
        return l;  // return the result
    }

    // Counter box shown in the header (number + caption)
    JPanel chip(JLabel value, String caption, Color accent) {  // method chip
        RoundPanel p = new RoundPanel(new Color(255, 255, 255, 24), 16, new GridLayout(2, 1, 0, 0));  // create panel p
        p.setBorder(new EmptyBorder(8, 16, 8, 16));  // set padding / border
        value.setFont(Theme.font(Font.BOLD, 24));  // set font
        value.setForeground(accent);  // set text colour
        value.setHorizontalAlignment(SwingConstants.CENTER);  // centre the text
        JLabel c = new JLabel(caption);  // create label c
        c.setFont(Theme.font(Font.PLAIN, 11));  // set font
        c.setForeground(new Color(0xd5, 0xde, 0xf0));  // set text colour
        c.setHorizontalAlignment(SwingConstants.CENTER);  // centre the text
        p.add(value);  // add value to p
        p.add(c);  // add c to p
        return p;  // return the result
    }

    // Top header: title, subtitle and live counters
    JPanel buildHeader() {  // method buildHeader
        Header h = new Header();  // define h

        JLabel title = new JLabel("AIRPORT CONTROL CENTER");  // create label title
        title.setForeground(Color.WHITE);  // set text colour
        title.setFont(Theme.font(Font.BOLD, 26));  // set font
        JLabel sub = new JLabel("Array  |  Linked Lists  |  Queue  |  Stack  |  Recursion  |  File Handling");  // create label sub
        sub.setForeground(Theme.GOLD);  // set text colour
        sub.setFont(Theme.font(Font.PLAIN, 13));  // set font
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));  // create panel text
        text.setOpaque(false);  // make text transparent
        text.add(title);  // add title to text
        text.add(sub);  // add sub to text
        h.add(text, BorderLayout.WEST);  // add text to h

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));  // create panel chips
        chips.setOpaque(false);  // make chips transparent
        chips.add(chip(stFlights, "FLIGHTS", Theme.GOLD));  // add a counter box to chips
        chips.add(chip(stPassengers, "PASSENGERS", Color.WHITE));  // add a counter box to chips
        chips.add(chip(stWaiting, "WAITING", Theme.GOLD));  // add a counter box to chips
        chips.add(chip(stBoarded, "BOARDED", Theme.GREEN));  // add a counter box to chips
        h.add(chips, BorderLayout.EAST);  // add chips to h
        return h;  // return the result
    }

    // Left side: flight list and 'Add Flight' form
    JPanel buildFlightPanel() {  // method buildFlightPanel
        JPanel p = new JPanel(new BorderLayout(0, 12));  // create panel p
        p.setOpaque(false);  // make p transparent
        p.setPreferredSize(new Dimension(330, 0));  // set size

        flightList.setCellRenderer(new FlightCell());  // custom look for flightList rows
        flightList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);  // set SelectionMode of flightList
        flightList.setFocusable(true);  // set Focusable of flightList
        flightList.emptyText = "No flights yet.";  // message when flightList is empty
        flightList.addListSelectionListener(e -> {  // when another flight is selected
            if (!e.getValueIsAdjusting()) refreshPassengers();  // check condition
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));  // create panel top
        top.setOpaque(false);  // make top transparent
        top.add(sectionTitle("FLIGHTS  (ARRAY)"), BorderLayout.NORTH);  // add section heading to top
        top.add(Theme.scroll(flightList), BorderLayout.CENTER);  // add scrollable flightList to top

        RoundPanel form = new RoundPanel(Theme.PANEL, 18, new GridLayout(5, 1, 0, 8));  // create panel form
        form.setBorder(new EmptyBorder(14, 14, 14, 14));  // set padding / border
        JLabel ft = new JLabel("ADD NEW FLIGHT");  // create label ft
        ft.setFont(Theme.font(Font.BOLD, 12));  // set font
        ft.setForeground(Theme.MUTED);  // set text colour
        RoundButton add = new RoundButton("Add Flight", Theme.GOLD, Theme.DARK);  // create button add
        add.addActionListener(e -> addFlight());  // action when add is used
        form.add(ft);  // add ft to form
        form.add(codeField);  // add codeField to form
        form.add(destField);  // add destField to form
        form.add(capField);  // add capField to form
        form.add(add);  // add add to form

        p.add(top, BorderLayout.CENTER);  // add top to p
        p.add(form, BorderLayout.SOUTH);  // add form to p
        return p;  // return the result
    }

    // Right side: Passengers, Boarding Queue and History tabs
    JPanel buildMain() {  // method buildMain
        JPanel p = new JPanel(new BorderLayout(0, 12));  // create panel p
        p.setOpaque(false);  // make p transparent

        // tab buttons
        TabButton t1 = new TabButton("Passengers");  // create button t1
        TabButton t2 = new TabButton("Boarding Queue");  // create button t2
        TabButton t3 = new TabButton("History");  // create button t3
        ButtonGroup group = new ButtonGroup();  // define group
        group.add(t1);  // add t1 to group
        group.add(t2);  // add t2 to group
        group.add(t3);  // add t3 to group
        t1.setSelected(true);  // t1 is selected by default
        t1.addActionListener(e -> showTab("pass", "Singly linked list + recursion"));  // clicking t1 switches the tab
        t2.addActionListener(e -> showTab("queue", "Queue  (FIFO)"));  // clicking t2 switches the tab
        t3.addActionListener(e -> showTab("history", "Doubly linked list"));  // clicking t3 switches the tab

        tabCaption.setFont(Theme.font(Font.PLAIN, 12));  // set font
        tabCaption.setForeground(Theme.MUTED);  // set text colour
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));  // create panel bar
        bar.setOpaque(false);  // make bar transparent
        bar.add(t1);  // add t1 to bar
        bar.add(t2);  // add t2 to bar
        bar.add(t3);  // add t3 to bar
        bar.add(Box.createHorizontalStrut(10));  // add a small gap
        bar.add(tabCaption);  // add tabCaption to bar

        cardPanel = new RoundPanel(Theme.PANEL, 20, cards);  // update cardPanel
        cardPanel.setBorder(new EmptyBorder(14, 14, 14, 14));  // set padding / border

        // card 1: passengers
        passengerTitle.setFont(Theme.font(Font.BOLD, 16));  // set font
        passengerTitle.setForeground(Theme.TEXT);  // set text colour
        passengerTitle.setBorder(new EmptyBorder(0, 4, 10, 0));  // set padding / border
        passengerList.setCellRenderer(new PassCell());  // custom look for passengerList rows
        JPanel c1 = new JPanel(new BorderLayout());  // create panel c1
        c1.setOpaque(false);  // make c1 transparent
        c1.add(passengerTitle, BorderLayout.NORTH);  // add passengerTitle to c1
        c1.add(Theme.scroll(passengerList), BorderLayout.CENTER);  // add scrollable passengerList to c1

        // card 2: boarding queue
        queueList.setCellRenderer(new QueueCell());  // custom look for queueList rows
        queueList.emptyText = "Boarding queue is empty.";  // message when queueList is empty
        JPanel c2 = new JPanel(new BorderLayout());  // create panel c2
        c2.setOpaque(false);  // make c2 transparent
        c2.add(Theme.scroll(queueList), BorderLayout.CENTER);  // add scrollable queueList to c2

        // card 3: history
        historyList.setCellRenderer(new HistoryCell());  // custom look for historyList rows
        historyList.emptyText = "No history yet.";  // message when historyList is empty
        TabButton fwd = new TabButton("Oldest first");  // create button fwd
        TabButton bwd = new TabButton("Newest first");  // create button bwd
        ButtonGroup g2 = new ButtonGroup();  // define g2
        g2.add(fwd);  // add fwd to g2
        g2.add(bwd);  // add bwd to g2
        fwd.setSelected(true);  // fwd is selected by default
        fwd.addActionListener(e -> {  // action when fwd is used
            historyForward = true;  // update historyForward
            refreshHistory();  // run refreshHistory
        });
        bwd.addActionListener(e -> {  // action when bwd is used
            historyForward = false;  // update historyForward
            refreshHistory();  // run refreshHistory
        });
        JPanel hb = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));  // create panel hb
        hb.setOpaque(false);  // make hb transparent
        hb.setBorder(new EmptyBorder(0, 0, 10, 0));  // set padding / border
        hb.add(fwd);  // add fwd to hb
        hb.add(bwd);  // add bwd to hb
        JPanel c3 = new JPanel(new BorderLayout());  // create panel c3
        c3.setOpaque(false);  // make c3 transparent
        c3.add(hb, BorderLayout.NORTH);  // add hb to c3
        c3.add(Theme.scroll(historyList), BorderLayout.CENTER);  // add scrollable historyList to c3

        cardPanel.add(c1, "pass");  // add c1 to cardPanel
        cardPanel.add(c2, "queue");  // add c2 to cardPanel
        cardPanel.add(c3, "history");  // add c3 to cardPanel

        p.add(bar, BorderLayout.NORTH);  // add bar to p
        p.add(cardPanel, BorderLayout.CENTER);  // add cardPanel to p
        return p;  // return the result
    }

    // Shows the selected tab and updates its caption
    void showTab(String name, String caption) {  // method showTab
        cards.show(cardPanel, name);  // switch the visible card
        tabCaption.setText(caption);  // update text of tabCaption
    }

    // Bottom area: action buttons and status bar
    JPanel buildBottom() {  // method buildBottom
        JPanel p = new JPanel(new BorderLayout(0, 10));  // create panel p
        p.setBackground(Theme.BG);  // set background colour
        p.setBorder(new EmptyBorder(8, 16, 14, 16));  // set padding / border

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));  // create panel buttons
        buttons.setOpaque(false);  // make buttons transparent
        RoundButton book = new RoundButton("Book Passenger", Theme.GOLD, Theme.DARK);  // create button book
        RoundButton board = new RoundButton("Board Next", Theme.BLUE, Color.WHITE);  // create button board
        RoundButton undo = new RoundButton("Undo Latest Booking", Theme.RED, Color.WHITE);  // create button undo
        RoundButton save = new RoundButton("Save to File", Theme.GREEN, Color.WHITE);  // create button save
        book.addActionListener(e -> bookPassenger());  // action when book is used
        board.addActionListener(e -> boardNext());  // action when board is used
        undo.addActionListener(e -> undoBooking());  // action when undo is used
        save.addActionListener(e -> {  // action when save is used
            String msg = AirportLogic.saveData();  // define msg
            if (msg.startsWith("Could not")) err(msg);  // check condition
            else ok(msg);  // otherwise
        });
        buttons.add(book);  // add book to buttons
        buttons.add(board);  // add board to buttons
        buttons.add(undo);  // add undo to buttons
        buttons.add(save);  // add save to buttons

        RoundPanel bar = new RoundPanel(Theme.PANEL, 14, new BorderLayout(10, 0));  // create panel bar
        bar.setBorder(new EmptyBorder(9, 14, 9, 14));  // set padding / border
        status.setFont(Theme.font(Font.PLAIN, 13));  // set font
        status.setForeground(Theme.TEXT);  // set text colour
        bar.add(statusDot, BorderLayout.WEST);  // add statusDot to bar
        bar.add(status, BorderLayout.CENTER);  // add status to bar

        p.add(buttons, BorderLayout.CENTER);  // add buttons to p
        p.add(bar, BorderLayout.SOUTH);  // add bar to p
        return p;  // return the result
    }

    // ---------------------- status messages ----------------------
    // Shows a message with a coloured dot in the status bar
    void say(String msg, Color c) {  // method say
        status.setText(msg);  // update text of status
        statusDot.color = c;  // change dot colour
        statusDot.repaint();  // redraw statusDot
    }

    // Success message (green)
    void ok(String msg) {  // method ok
        say(msg, Theme.GREEN);  // show message in status bar
    }

    // Error message (red)
    void err(String msg) {  // method err
        say(msg, Theme.RED);  // show message in status bar
    }

    // ---------------------- refresh methods ----------------------
    // Reloads the whole screen, keeping the selected flight
    void refreshAll() {  // method refreshAll
        int sel = flightList.getSelectedIndex();  // define sel
        flightModel.clear();  // empty flightModel
        for (int i = 0; i < AirportLogic.flightCount; i++) flightModel.addElement(AirportLogic.flights[i]);  // loop through all items
        if (sel >= 0 && sel < flightModel.size()) flightList.setSelectedIndex(sel);  // check condition
        refreshPassengers();  // run refreshPassengers
        refreshQueue();  // run refreshQueue
        refreshHistory();  // run refreshHistory
        refreshStats();  // run refreshStats
    }

    // Shows passengers of the selected flight
    void refreshPassengers() {  // method refreshPassengers
        Flight f = flightList.getSelectedValue();  // define f
        passengerModel.clear();  // empty passengerModel
        if (f == null) {  // check if f is missing
            passengerTitle.setText("Select a flight to see its passengers");  // update text of passengerTitle
            passengerList.emptyText = "";  // message when passengerList is empty
        } else {  // otherwise
            passengerTitle.setText(f.code + "  to  " + f.destination + "   -   " + f.booked + " of " + f.capacity + " seats booked");  // update text of passengerTitle
            f.collectPassengers(f.passengerHead, passengerModel);   // recursion
            passengerList.emptyText = "No passengers booked on this flight yet.";  // message when passengerList is empty
        }
        passengerList.repaint();  // redraw passengerList
    }

    // Walks the queue from front to rear and lists everyone
    void refreshQueue() {  // method refreshQueue
        queueModel.clear();  // empty queueModel
        QueueNode cur = AirportLogic.boardingQueue.front;  // define cur
        while (cur != null) {  // walk the linked nodes
            queueModel.addElement(cur.data);  // add item to queueModel
            cur = cur.next;  // move to next node
        }
    }

    // Shows history, oldest first or newest first
    void refreshHistory() {  // method refreshHistory
        historyModel.clear();  // empty historyModel
        AirportLogic.history.fillModel(historyForward, historyModel);  // fill the history list
        historyList.repaint();  // redraw historyList
    }

    // Counts total, waiting and boarded passengers
    void refreshStats() {  // method refreshStats
        int total = 0, boarded = 0;  // define total
        for (int i = 0; i < AirportLogic.flightCount; i++) {  // loop through all items
            PassengerNode cur = AirportLogic.flights[i].passengerHead;  // define cur
            while (cur != null) {  // walk the linked nodes
                total++;  // count total
                if (cur.data.boarded) boarded++;  // check condition
                cur = cur.next;  // move to next node
            }
        }
        stFlights.setText(String.valueOf(AirportLogic.flightCount));  // update text of stFlights
        stPassengers.setText(String.valueOf(total));  // update text of stPassengers
        stWaiting.setText(String.valueOf(total - boarded));  // update text of stWaiting
        stBoarded.setText(String.valueOf(boarded));  // update text of stBoarded
    }

    // ---------------------- booking dialog ----------------------
    // Popup that asks for a passenger name; returns null if cancelled
    String askName(Flight f) {  // method askName
        JDialog d = new JDialog(this, "Book Passenger", true);  // define d
        RoundPanel box = new RoundPanel(Theme.PANEL, 0, new BorderLayout(0, 14));  // create panel box
        box.setBorder(new EmptyBorder(22, 24, 20, 24));  // set padding / border

        JLabel l = new JLabel("Passenger name for flight " + f.code);  // create label l
        l.setFont(Theme.font(Font.BOLD, 15));  // set font
        l.setForeground(Theme.TEXT);  // set text colour
        RoundField field = new RoundField(24, "e.g. Ahmed Khan");  // create input field field
        RoundButton okBtn = new RoundButton("Book", Theme.GOLD, Theme.DARK);  // create button okBtn
        RoundButton cancel = new RoundButton("Cancel", Theme.PANEL2, Theme.TEXT);  // create button cancel

        final String[] result = {null};  // define result
        Runnable submit = () -> {  // define submit
            result[0] = field.getText();  // store the typed name
            d.dispose();  // close / release d
        };
        okBtn.addActionListener(e -> submit.run());  // action when okBtn is used
        field.addActionListener(e -> submit.run());  // action when field is used
        cancel.addActionListener(e -> d.dispose());  // action when cancel is used

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));  // create panel btns
        btns.setOpaque(false);  // make btns transparent
        btns.add(cancel);  // add cancel to btns
        btns.add(okBtn);  // add okBtn to btns

        box.add(l, BorderLayout.NORTH);  // add l to box
        box.add(field, BorderLayout.CENTER);  // add field to box
        box.add(btns, BorderLayout.SOUTH);  // add btns to box
        d.setContentPane(box);  // set ContentPane of d
        d.pack();  // size dialog to fit
        d.setLocationRelativeTo(this);  // set LocationRelativeTo of d
        d.setVisible(true);  // set Visible of d
        return result[0];  // return the result
    }

    // ---------------------- actions (same logic as before) ----------------------
    // Validates the form and adds a new flight
    void addFlight() {  // method addFlight
        if (AirportLogic.flightCount == AirportLogic.MAX_FLIGHTS) {  // check condition
            err("Flight storage is full.");  // show status message
            return;  // stop here
        }
        String code = AirportLogic.clean(codeField.getText());  // define code
        String dest = AirportLogic.clean(destField.getText());  // define dest
        if (code.isEmpty() || AirportLogic.findFlight(code) != null) {  // check for empty / invalid input
            err("Invalid or duplicate flight code.");  // show status message
            return;  // stop here
        }
        int cap;  // variable cap
        try {  // try to read the number
            cap = Integer.parseInt(capField.getText().trim());  // update cap
        } catch (NumberFormatException e) {  // handle invalid input
            err("Seat capacity must be a whole number.");  // show status message
            return;  // stop here
        }
        if (dest.isEmpty() || cap <= 0) {  // check for empty / invalid input
            err("Destination and capacity must be valid.");  // show status message
            return;  // stop here
        }
        AirportLogic.flights[AirportLogic.flightCount++] = new Flight(code, dest, cap);  // store the new flight in the array
        AirportLogic.history.add("Flight added: " + code + " to " + dest);  // record in history
        codeField.setText("");  // clear codeField
        destField.setText("");  // clear destField
        capField.setText("");  // clear capField
        refreshAll();  // run refreshAll
        flightList.setSelectedIndex(AirportLogic.flightCount - 1);  // select an item in flightList
        ok("Flight " + code + " added successfully.");  // show status message
    }

    // Books a passenger: flight list, boarding queue, undo stack and history
    void bookPassenger() {  // method bookPassenger
        Flight f = flightList.getSelectedValue();  // define f
        if (f == null) {  // check if f is missing
            err("Please select a flight first.");  // show status message
            return;  // stop here
        }
        if (f.booked >= f.capacity) {  // check condition
            err("Flight " + f.code + " is full.");  // show status message
            return;  // stop here
        }
        String input = askName(f);  // define input
        if (input == null) return;  // check if input is missing
        String name = AirportLogic.clean(input);  // define name
        if (name.isEmpty()) {  // check for empty / invalid input
            err("Name cannot be empty.");  // show status message
            return;  // stop here
        }
        Passenger p = new Passenger(AirportLogic.nextPassengerId++, name, f.code);  // define p
        f.addPassenger(p);  // add to the flight's passenger list
        AirportLogic.boardingQueue.enqueue(p);  // join the boarding queue
        AirportLogic.undoStack.push(p);  // remember for undo
        AirportLogic.history.add("Booked passenger " + p.id + " (" + p.name + ") on flight " + f.code);  // record in history
        refreshAll();  // run refreshAll
        ok("Booking successful. Passenger ID: " + p.id);  // show status message
    }

    // Boards the passenger at the front of the queue (FIFO)
    void boardNext() {  // method boardNext
        Passenger p = AirportLogic.boardingQueue.dequeue();  // define p
        if (p == null) {  // check if p is missing
            err("No passengers waiting to board.");  // show status message
            return;  // stop here
        }
        p.boarded = true;  // mark as boarded
        AirportLogic.history.add("Passenger " + p.id + " (" + p.name + ") boarded flight " + p.flightCode);  // record in history
        refreshAll();  // run refreshAll
        ok("Now boarding: " + p.name + "  |  ID " + p.id + "  |  Flight " + p.flightCode);  // show status message
    }

    // Cancels the latest booking (stack) if not yet boarded
    void undoBooking() {  // method undoBooking
        Passenger p = AirportLogic.undoStack.pop();  // define p
        if (p == null) {  // check if p is missing
            err("No booking available to undo.");  // show status message
            return;  // stop here
        }
        if (p.boarded || !AirportLogic.boardingQueue.contains(p.id)) {  // check condition
            err("Latest booking cannot be undone because the passenger has already boarded.");  // show status message
            return;  // stop here
        }
        Flight f = AirportLogic.findFlight(p.flightCode);  // define f
        if (f != null) f.removePassenger(p.id);  // check condition
        AirportLogic.boardingQueue.remove(p.id);  // remove from the queue
        AirportLogic.history.add("Booking undone for passenger " + p.id + " (" + p.name + ")");  // record in history
        refreshAll();  // run refreshAll
        ok("Booking undone for " + p.name + ".");  // show status message
    }
}

/* Colors, fonts and small drawing helpers shared by all screens. */
class Theme {  // class Theme
    static final Color BG     = new Color(0x0b, 0x13, 0x2b);  // app colour: BG
    static final Color PANEL  = new Color(0x1c, 0x25, 0x41);  // app colour: PANEL
    static final Color PANEL2 = new Color(0x26, 0x32, 0x58);  // define PANEL2
    static final Color GOLD   = new Color(0xfc, 0xa3, 0x11);  // app colour: GOLD
    static final Color TEXT   = new Color(0xf1, 0xf5, 0xf9);  // app colour: TEXT
    static final Color MUTED  = new Color(0x9a, 0xa8, 0xc7);  // app colour: MUTED
    static final Color GREEN  = new Color(0x2e, 0xc4, 0x8a);  // app colour: GREEN
    static final Color RED    = new Color(0xef, 0x47, 0x6f);  // app colour: RED
    static final Color BLUE   = new Color(0x3a, 0x86, 0xff);  // app colour: BLUE
    static final Color DARK   = new Color(0x14, 0x21, 0x3d);  // app colour: DARK

    // Returns the app font in the given style and size
    static Font font(int style, int size) {  // method font
        return new Font("Segoe UI", style, size);  // return the result
    }

    // Graphics copy with smooth (anti-aliased) drawing
    static Graphics2D aa(Graphics g) {  // method aa
        Graphics2D g2 = (Graphics2D) g.create();  // define g2
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // set RenderingHint of g2
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);  // set RenderingHint of g2
        return g2;  // return the result
    }

    // Blends two colours; t = 0 gives a, t = 1 gives b
    static Color mix(Color a, Color b, double t) {  // method mix
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),  // build the mixed colour
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),  // green part
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));  // blue part
    }

    // Wraps a component in a transparent scroll pane with a slim scrollbar
    static JScrollPane scroll(JComponent c) {  // method scroll
        JScrollPane sp = new JScrollPane(c);  // define sp
        sp.setBorder(null);  // set padding / border
        sp.setOpaque(false);  // make sp transparent
        sp.getViewport().setOpaque(false);  // transparent scroll area
        JScrollBar bar = sp.getVerticalScrollBar();  // define bar
        bar.setOpaque(false);  // make bar transparent
        bar.setUI(new SlimScrollBarUI());  // set UI of bar
        bar.setPreferredSize(new Dimension(10, 0));  // set size
        bar.setUnitIncrement(16);  // set UnitIncrement of bar
        return sp;  // return the result
    }
}

// Panel with rounded corners
class RoundPanel extends JPanel {  // class RoundPanel
    final Color fill;  // variable fill
    final int arc;  // variable arc

    RoundPanel(Color fill, int arc, LayoutManager lm) {  // method RoundPanel
        super(lm);  // call the parent class
        this.fill = fill;  // save fill
        this.arc = arc;  // save arc
        setOpaque(false);  // transparent background
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        g2.setColor(fill);  // set Color of g2
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);  // draw rounded rectangle
        g2.dispose();  // close / release g2
        super.paintComponent(g);  // call the parent class
    }
}

// Rounded button with hover and pressed effects
class RoundButton extends JButton {  // class RoundButton
    private final Color base;  // variable base
    private boolean hover;  // variable hover

    RoundButton(String text, Color base, Color fg) {  // method RoundButton
        super(text);  // call the parent class
        this.base = base;  // save base
        setForeground(fg);  // set text colour
        setFont(Theme.font(Font.BOLD, 13));  // set font
        setContentAreaFilled(false);  // set ContentAreaFilled
        setFocusPainted(false);  // set FocusPainted
        setBorderPainted(false);  // set BorderPainted
        setBorder(new EmptyBorder(11, 20, 11, 20));  // set padding / border
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // hand cursor on hover
        addMouseListener(new MouseAdapter() {  // method addMouseListener
            @Override  // overrides a parent method
            public void mouseEntered(MouseEvent e) {  // method mouseEntered
                hover = true;  // update hover
                repaint();  // redraw
            }

            @Override  // overrides a parent method
            public void mouseExited(MouseEvent e) {  // method mouseExited
                hover = false;  // update hover
                repaint();  // redraw
            }
        });
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        Color c = getModel().isPressed() ? base.darker() : hover ? Theme.mix(base, Color.WHITE, 0.18) : base;  // define c
        g2.setColor(c);  // set Color of g2
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);  // draw rounded rectangle
        g2.dispose();  // close / release g2
        super.paintComponent(g);  // call the parent class
    }
}

// Rounded text field with placeholder text
class RoundField extends JTextField {  // class RoundField
    private final String placeholder;  // variable placeholder

    RoundField(int cols, String placeholder) {  // method RoundField
        super(cols);  // call the parent class
        this.placeholder = placeholder;  // save placeholder
        setOpaque(false);  // transparent background
        setForeground(Theme.TEXT);  // set text colour
        setCaretColor(Theme.GOLD);  // set CaretColor
        setFont(Theme.font(Font.PLAIN, 14));  // set font
        setBorder(new EmptyBorder(9, 12, 9, 12));  // set padding / border
        addFocusListener(new FocusAdapter() {  // method addFocusListener
            @Override  // overrides a parent method
            public void focusGained(FocusEvent e) {  // method focusGained
                repaint();  // redraw
            }

            @Override  // overrides a parent method
            public void focusLost(FocusEvent e) {  // method focusLost
                repaint();  // redraw
            }
        });
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        g2.setColor(Theme.PANEL2);  // set Color of g2
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);  // draw rounded rectangle
        if (hasFocus()) {  // check condition
            g2.setColor(Theme.GOLD);  // set Color of g2
            g2.setStroke(new BasicStroke(1.5f));  // set Stroke of g2
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);  // draw rounded rectangle
        }
        g2.dispose();  // close / release g2
        super.paintComponent(g);  // call the parent class
        if (getText().isEmpty()) {  // check for empty / invalid input
            Graphics2D p = Theme.aa(g);  // define p
            p.setColor(new Color(0x6b, 0x7a, 0x9c));  // set Color of p
            p.setFont(getFont());  // set font
            FontMetrics fm = p.getFontMetrics();  // define fm
            p.drawString(placeholder, getInsets().left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());  // draw text
            p.dispose();  // close / release p
        }
    }
}

// Tab button, highlighted in gold when selected
class TabButton extends JToggleButton {  // class TabButton
    TabButton(String text) {  // method TabButton
        super(text);  // call the parent class
        setFont(Theme.font(Font.BOLD, 13));  // set font
        setFocusPainted(false);  // set FocusPainted
        setContentAreaFilled(false);  // set ContentAreaFilled
        setBorderPainted(false);  // set BorderPainted
        setBorder(new EmptyBorder(9, 18, 9, 18));  // set padding / border
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // hand cursor on hover
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        if (isSelected()) {  // check condition
            g2.setColor(Theme.GOLD);  // set Color of g2
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);  // draw rounded rectangle
        }
        g2.dispose();  // close / release g2
        setForeground(isSelected() ? Theme.DARK : Theme.MUTED);  // set text colour
        super.paintComponent(g);  // call the parent class
    }
}

// Small coloured status dot
class Dot extends JComponent {  // class Dot
    Color color = Theme.GREEN;  // define color

    Dot() {  // method Dot
        setPreferredSize(new Dimension(14, 14));  // set size
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        g2.setColor(color);  // set Color of g2
        g2.fillOval(2, 2, 10, 10);  // draw circle
        g2.dispose();  // close / release g2
    }
}

// Thin scrollbar without arrow buttons
class SlimScrollBarUI extends BasicScrollBarUI {  // class SlimScrollBarUI
    @Override  // overrides a parent method
    protected void configureScrollBarColors() {  // method configureScrollBarColors
        thumbColor = new Color(255, 255, 255, 70);  // update thumbColor
        trackColor = new Color(0, 0, 0, 0);  // update trackColor
    }

    private JButton zero() {  // method zero
        JButton b = new JButton();  // define b
        b.setPreferredSize(new Dimension(0, 0));  // set size
        b.setMinimumSize(new Dimension(0, 0));  // set size
        b.setMaximumSize(new Dimension(0, 0));  // set size
        return b;  // return the result
    }

    @Override  // overrides a parent method
    protected JButton createDecreaseButton(int orientation) {  // method createDecreaseButton
        return zero();  // return the result
    }

    @Override  // overrides a parent method
    protected JButton createIncreaseButton(int orientation) {  // method createIncreaseButton
        return zero();  // return the result
    }

    @Override  // overrides a parent method
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {  // method paintTrack
    }

    @Override  // overrides a parent method
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {  // method paintThumb
        if (r.isEmpty() || !scrollbar.isEnabled()) return;  // check for empty / invalid input
        Graphics2D g2 = Theme.aa(g);  // define g2
        g2.setColor(thumbColor);  // set Color of g2
        g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);  // draw rounded rectangle
        g2.dispose();  // close / release g2
    }
}

// List that shows a message when it is empty
class EmptyList<T> extends JList<T> {  // class EmptyList
    String emptyText = "";  // define emptyText

    EmptyList(ListModel<T> model) {  // method EmptyList
        super(model);  // call the parent class
        setOpaque(false);  // transparent background
        setFocusable(false);  // set Focusable
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        super.paintComponent(g);  // call the parent class
        if (getModel().getSize() == 0) {  // check condition
            Graphics2D g2 = Theme.aa(g);  // define g2
            g2.setFont(Theme.font(Font.PLAIN, 14));  // set font
            g2.setColor(Theme.MUTED);  // set Color of g2
            FontMetrics fm = g2.getFontMetrics();  // define fm
            g2.drawString(emptyText, (getWidth() - fm.stringWidth(emptyText)) / 2, 50);  // draw text
            g2.dispose();  // close / release g2
        }
    }
}

// Draws one flight card with its seat usage bar
class FlightCell extends JPanel implements ListCellRenderer<Flight> {  // class FlightCell
    Flight f;  // variable f
    boolean sel;  // variable sel

    FlightCell() {  // method FlightCell
        setOpaque(false);  // transparent background
        setPreferredSize(new Dimension(300, 86));  // set size
    }

    @Override  // overrides a parent method
    public Component getListCellRendererComponent(JList<? extends Flight> list, Flight value,  // called by Swing for each row
                                                  int index, boolean isSelected, boolean hasFocus) {  // row position and state
        f = value;  // update f
        sel = isSelected;  // update sel
        return this;  // return the result
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        if (f == null) return;  // check if f is missing
        Graphics2D g2 = Theme.aa(g);  // define g2
        int w = getWidth() - 4, h = getHeight() - 8;  // define w
        g2.setColor(sel ? Theme.PANEL2 : Theme.PANEL);  // set Color of g2
        g2.fillRoundRect(2, 4, w, h, 18, 18);  // draw rounded rectangle
        if (sel) {  // check condition
            g2.setColor(Theme.GOLD);  // set Color of g2
            g2.setStroke(new BasicStroke(2f));  // set Stroke of g2
            g2.drawRoundRect(3, 5, w - 2, h - 2, 18, 18);  // draw rounded rectangle
        }
        g2.setFont(Theme.font(Font.BOLD, 20));  // set font
        g2.setColor(Theme.GOLD);  // set Color of g2
        g2.drawString(f.code, 18, 34);  // draw text
        g2.setFont(Theme.font(Font.PLAIN, 13));  // set font
        g2.setColor(Theme.TEXT);  // set Color of g2
        g2.drawString("to " + f.destination, 18, 53);  // draw text

        int left = f.capacity - f.booked;  // define left
        String t = left == 0 ? "FULL" : left + (left == 1 ? " seat left" : " seats left");  // define t
        g2.setFont(Theme.font(Font.BOLD, 12));  // set font
        g2.setColor(left == 0 ? Theme.RED : Theme.GREEN);  // set Color of g2
        g2.drawString(t, 2 + w - 14 - g2.getFontMetrics().stringWidth(t), 32);  // draw text

        int bx = 18, by = 64, bw = w - 32, bh = 7;  // define bx
        g2.setColor(new Color(255, 255, 255, 30));  // set Color of g2
        g2.fillRoundRect(bx, by, bw, bh, 7, 7);  // draw rounded rectangle
        double ratio = (double) f.booked / f.capacity;  // define ratio
        g2.setColor(ratio < 0.6 ? Theme.GREEN : ratio < 1 ? Theme.GOLD : Theme.RED);  // set Color of g2
        g2.fillRoundRect(bx, by, (int) (bw * ratio), bh, 7, 7);  // draw rounded rectangle
        g2.dispose();  // close / release g2
    }
}

// Draws one passenger as a boarding pass
class PassCell extends JPanel implements ListCellRenderer<Passenger> {  // class PassCell
    Passenger p;  // variable p
    int idx;  // variable idx

    PassCell() {  // method PassCell
        setOpaque(false);  // transparent background
        setPreferredSize(new Dimension(400, 80));  // set size
    }

    @Override  // overrides a parent method
    public Component getListCellRendererComponent(JList<? extends Passenger> list, Passenger value,  // called by Swing for each row
                                                  int index, boolean isSelected, boolean hasFocus) {  // row position and state
        p = value;  // update p
        idx = index;  // update idx
        return this;  // return the result
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        if (p == null) return;  // check if p is missing
        Graphics2D g2 = Theme.aa(g);  // define g2
        int x = 2, y = 4, w = getWidth() - 4, h = getHeight() - 8;  // define x
        g2.setColor(new Color(0xf8, 0xfa, 0xfc));  // set Color of g2
        g2.fillRoundRect(x, y, w, h, 16, 16);  // draw rounded rectangle

        // gold stub on the left
        Shape old = g2.getClip();  // define old
        g2.setClip(new RoundRectangle2D.Float(x, y, w, h, 16, 16));  // set Clip of g2
        g2.setColor(Theme.GOLD);  // set Color of g2
        g2.fillRect(x, y, 92, h);  // draw rectangle
        g2.setClip(old);  // set Clip of g2
        g2.setFont(Theme.font(Font.BOLD, 10));  // set font
        g2.setColor(Theme.DARK);  // set Color of g2
        g2.drawString("FLIGHT", x + 22, y + 24);  // draw text
        g2.setFont(Theme.font(Font.BOLD, 20));  // set font
        g2.drawString(p.flightCode, x + 14, y + 48);  // draw text

        // perforation
        g2.setColor(new Color(0xcb, 0xd5, 0xe1));  // set Color of g2
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));  // set Stroke of g2
        g2.drawLine(x + 92, y + 8, x + 92, y + h - 8);  // draw line

        // Seat number comes from list position: 4 seats per row (A to D)
        String seat = (idx / 4 + 1) + "" + "ABCD".charAt(idx % 4);  // define seat
        g2.setFont(Theme.font(Font.BOLD, 17));  // set font
        g2.setColor(Theme.DARK);  // set Color of g2
        g2.drawString(p.name, x + 110, y + 30);  // draw text
        g2.setFont(Theme.font(Font.PLAIN, 12));  // set font
        g2.setColor(new Color(0x64, 0x74, 0x8b));  // set Color of g2
        g2.drawString("ID " + p.id + "   |   Seat " + seat, x + 110, y + 52);  // draw text

        // status badge
        String label = p.boarded ? "BOARDED" : "WAITING";  // define label
        g2.setFont(Theme.font(Font.BOLD, 11));  // set font
        FontMetrics fm = g2.getFontMetrics();  // define fm
        int bw = fm.stringWidth(label) + 22, bh = 24;  // define bw
        int bx = x + w - bw - 16, by = y + (h - bh) / 2;  // define bx
        g2.setColor(p.boarded ? Theme.GREEN : Theme.GOLD);  // set Color of g2
        g2.fillRoundRect(bx, by, bw, bh, 24, 24);  // draw rounded rectangle
        g2.setColor(p.boarded ? Color.WHITE : Theme.DARK);  // set Color of g2
        g2.drawString(label, bx + 11, by + 16);  // draw text
        g2.dispose();  // close / release g2
    }
}

// Draws one entry of the boarding queue; the first one is 'NEXT'
class QueueCell extends JPanel implements ListCellRenderer<Passenger> {  // class QueueCell
    Passenger p;  // variable p
    int idx;  // variable idx

    QueueCell() {  // method QueueCell
        setOpaque(false);  // transparent background
        setPreferredSize(new Dimension(400, 66));  // set size
    }

    @Override  // overrides a parent method
    public Component getListCellRendererComponent(JList<? extends Passenger> list, Passenger value,  // called by Swing for each row
                                                  int index, boolean isSelected, boolean hasFocus) {  // row position and state
        p = value;  // update p
        idx = index;  // update idx
        return this;  // return the result
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        if (p == null) return;  // check if p is missing
        Graphics2D g2 = Theme.aa(g);  // define g2
        int x = 2, y = 4, w = getWidth() - 4, h = getHeight() - 8;  // define x
        g2.setColor(idx == 0 ? Theme.PANEL2 : new Color(0x22, 0x2d, 0x4d));  // set Color of g2
        g2.fillRoundRect(x, y, w, h, 16, 16);  // draw rounded rectangle
        if (idx == 0) {  // check condition
            g2.setColor(Theme.GOLD);  // set Color of g2
            g2.setStroke(new BasicStroke(1.5f));  // set Stroke of g2
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 16, 16);  // draw rounded rectangle
        }
        // numbered circle
        g2.setColor(idx == 0 ? Theme.GOLD : Theme.PANEL);  // set Color of g2
        g2.fillOval(x + 12, y + 9, 34, 34);  // draw circle
        g2.setFont(Theme.font(Font.BOLD, 15));  // set font
        g2.setColor(idx == 0 ? Theme.DARK : Theme.MUTED);  // set Color of g2
        String n = String.valueOf(idx + 1);  // define n
        g2.drawString(n, x + 12 + (34 - g2.getFontMetrics().stringWidth(n)) / 2, y + 31);  // draw text

        g2.setFont(Theme.font(Font.BOLD, 15));  // set font
        g2.setColor(Theme.TEXT);  // set Color of g2
        g2.drawString(p.name, x + 60, y + 24);  // draw text
        g2.setFont(Theme.font(Font.PLAIN, 12));  // set font
        g2.setColor(Theme.MUTED);  // set Color of g2
        g2.drawString("ID " + p.id + "   |   Flight " + p.flightCode, x + 60, y + 42);  // draw text

        if (idx == 0) {  // check condition
            String label = "NEXT";  // define label
            g2.setFont(Theme.font(Font.BOLD, 11));  // set font
            int bw = g2.getFontMetrics().stringWidth(label) + 22;  // define bw
            g2.setColor(Theme.GOLD);  // set Color of g2
            g2.fillRoundRect(x + w - bw - 16, y + 14, bw, 24, 24, 24);  // draw rounded rectangle
            g2.setColor(Theme.DARK);  // set Color of g2
            g2.drawString(label, x + w - bw - 5, y + 30);  // draw text
        }
        g2.dispose();  // close / release g2
    }
}

// Draws one history entry on a timeline, coloured by type
class HistoryCell extends JPanel implements ListCellRenderer<String> {  // class HistoryCell
    String msg = "";  // define msg
    boolean last;  // variable last

    HistoryCell() {  // method HistoryCell
        setOpaque(false);  // transparent background
        setPreferredSize(new Dimension(400, 40));  // set size
    }

    @Override  // overrides a parent method
    public Component getListCellRendererComponent(JList<? extends String> list, String value,  // called by Swing for each row
                                                  int index, boolean isSelected, boolean hasFocus) {  // row position and state
        msg = value;  // update msg
        last = index == list.getModel().getSize() - 1;  // update last
        return this;  // return the result
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        Color c = Theme.MUTED;  // define c
        if (msg.startsWith("Booking undone")) c = Theme.RED;  // check condition
        else if (msg.startsWith("Booked")) c = Theme.GREEN;  // otherwise check another case
        else if (msg.contains("boarded")) c = Theme.BLUE;  // otherwise check another case
        else if (msg.startsWith("Flight added")) c = Theme.GOLD;  // otherwise check another case

        if (!last) {  // check condition
            g2.setColor(new Color(255, 255, 255, 35));  // set Color of g2
            g2.fillRect(21, 24, 2, getHeight() - 24);  // draw rectangle
        }
        g2.setColor(c);  // set Color of g2
        g2.fillOval(15, 12, 14, 14);  // draw circle
        g2.setColor(Theme.PANEL);  // set Color of g2
        g2.fillOval(19, 16, 6, 6);  // draw circle
        g2.setFont(Theme.font(Font.PLAIN, 13));  // set font
        g2.setColor(Theme.TEXT);  // set Color of g2
        g2.drawString(msg, 44, 24);  // draw text
        g2.dispose();  // close / release g2
    }
}

// Header background with a runway and an animated airplane
class Header extends JPanel {  // class Header
    int planeX = -60;  // define planeX

    Header() {  // method Header
        super(new BorderLayout());  // call the parent class
        setOpaque(false);  // transparent background
        setBorder(new EmptyBorder(16, 24, 30, 24));  // set padding / border
        setPreferredSize(new Dimension(0, 124));  // set size
        // Timer moves the plane every 30 ms
        new Timer(30, e -> {  // repeating animation timer
            planeX += 3;  // increase planeX
            if (planeX > getWidth() + 60) planeX = -60;  // check condition
            repaint();  // redraw
        }).start();  // start the timer
    }

    @Override  // overrides a parent method
    protected void paintComponent(Graphics g) {  // method paintComponent
        Graphics2D g2 = Theme.aa(g);  // define g2
        g2.setPaint(new GradientPaint(0, 0, Theme.DARK, getWidth(), getHeight(), new Color(0x1d, 0x3a, 0x7a)));  // set Paint of g2
        g2.fillRect(0, 0, getWidth(), getHeight());  // draw rectangle

        int ry = getHeight() - 14;  // define ry
        g2.setColor(new Color(255, 255, 255, 60));  // set Color of g2
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{12f, 10f}, 0f));  // set Stroke of g2
        g2.drawLine(0, ry, getWidth(), ry);  // draw line

        // Draw the airplane: body, two wings and tail
        g2.translate(planeX, ry - 8);  // move the drawing position
        g2.scale(0.55, 0.55);  // shrink the drawing
        g2.setColor(new Color(255, 255, 255, 230));  // set Color of g2
        g2.fill(new RoundRectangle2D.Double(-30, -5, 66, 10, 10, 10));  // draw airplane body
        Path2D wing1 = new Path2D.Double();  // define wing1
        wing1.moveTo(-5, -4);  // start shape wing1
        wing1.lineTo(-18, -26);  // add edge to wing1
        wing1.lineTo(-10, -26);  // add edge to wing1
        wing1.lineTo(10, -4);  // add edge to wing1
        wing1.closePath();  // finish shape wing1
        g2.fill(wing1);  // draw wing1
        Path2D wing2 = new Path2D.Double();  // define wing2
        wing2.moveTo(-5, 4);  // start shape wing2
        wing2.lineTo(-18, 26);  // add edge to wing2
        wing2.lineTo(-10, 26);  // add edge to wing2
        wing2.lineTo(10, 4);  // add edge to wing2
        wing2.closePath();  // finish shape wing2
        g2.fill(wing2);  // draw wing2
        Path2D tail = new Path2D.Double();  // define tail
        tail.moveTo(-30, -4);  // start shape tail
        tail.lineTo(-40, -17);  // add edge to tail
        tail.lineTo(-32, -17);  // add edge to tail
        tail.lineTo(-20, -4);  // add edge to tail
        tail.closePath();  // finish shape tail
        g2.fill(tail);  // draw tail
        g2.dispose();  // close / release g2
    }
}
