/* ======================================================= 
    FESTIVAL CONTROLLER
    Handles the logic for the festival calendar screen.
    Connects to the database, loads events, and manages
    user interactions with the festival timeline.
======================================================= */

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.File;
import java.sql.ResultSet;
import java.time.ZoneId;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class festivalController {

    /*=======================================================
      FXML VARIABLES
      Connects Java variables to elements in festivalCalendar.fxml
      Each variable name must match the fx:id in the fxml file
    =======================================================*/
    @FXML private Button btnHome;
    @FXML private Button btnFood;
    @FXML private Button btnHeritage;
    @FXML private Button btnTransport;
    @FXML private Button btnFestival;
    @FXML private VBox   timelineContainer;
    @FXML private Button tabAll;
    @FXML private Button tabApril;
    @FXML private Button tabMay;
    @FXML private Button tabMain;
    @FXML private Label  todayLabel;
    @FXML private Label  nextEventLabel;

    /*=======================================================
      CLASS-LEVEL VARIABLES
      Shared across all methods in this controller
    =======================================================*/
    private DatabaseHelper db = new DatabaseHelper();

    private String cssPath = new File("src/css/festivalStyle.css")
        .toURI().toString();

    /*=======================================================
      INITIALIZE
      Runs automatically when festivalCalendar.fxml loads.
      Sets up the date display, loads events, and finds
      the next upcoming event from the database.
    =======================================================*/
    @FXML
    public void initialize() {

        ZoneId zoneId = ZoneId.of("Asia/Manila");
        LocalDate today = LocalDate.now(zoneId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");

        todayLabel.setText("📅 Today: " + today.format(formatter));

        loadFestivalEvents("SELECT * FROM festival_events");

        showNextEvent(today);
    }

    /*=======================================================
      SHOW NEXT EVENT
      Finds the closest upcoming event from the database
      by comparing each event date to today's date.
      Displays the result in nextEventLabel.
    =======================================================*/
    private void showNextEvent(LocalDate today) {
        try {
            db.connect();

            ResultSet rs = db.query("SELECT * FROM festival_events");

            /*-----------------------------------------------
              Month name to number map
              Needed because DB stores dates as text e.g. "April 10"
              We convert to LocalDate for date comparison
            -----------------------------------------------*/
            java.util.Map<String, Integer> months = new java.util.HashMap<>();
            months.put("January",  1);
            months.put("February", 2);
            months.put("March",    3);
            months.put("April",    4);
            months.put("May",      5);
            months.put("June",     6);

            String nextName = null;
            long nextEvent = Long.MAX_VALUE;

            while (rs.next()) {
                String name = rs.getString("name");
                String date = rs.getString("date");

                if (date.contains("-")) continue;

                String[] parts = date.split(" ");
                if (parts.length < 2) continue;

                Integer monthNum = months.get(parts[0]);
                if (monthNum == null) continue;

                int day = Integer.parseInt(parts[1]);

                LocalDate eventDate = LocalDate.of(
                    today.getYear(), monthNum, day
                );

                /*-------------------------------------------
                  Calculate days between today and event date
                  ChronoUnit.DAYS returns a whole number
                  Negative = past, Zero = today, Positive = future
                -------------------------------------------*/
                long daysUntil = today.until(
                    eventDate,
                    java.time.temporal.ChronoUnit.DAYS
                );

                if (daysUntil >= 0 && daysUntil < nextEvent) {
                    nextEvent = daysUntil;
                    nextName = name;
                }
            }

            db.disconnect();

            /*-----------------------------------------------
              Display the result based on days remaining
              0 days = happening today (red)
              1+ days = upcoming (normal)
              No events = show a default message
            -----------------------------------------------*/
            if (nextName != null && nextEvent == 0) {
                nextEventLabel.setText("🔴 HAPPENING TODAY: " + nextName);
                nextEventLabel.setStyle("-fx-text-fill: #e11d48;");
            } else if (nextName != null) {
                nextEventLabel.setText(
                    "⏳ Next Event in " + nextEvent + " days: " + nextName
                );
            } else {
                nextEventLabel.setText("✅ No upcoming events at this time.");
            }

        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    /*=======================================================
      LOAD FESTIVAL EVENTS
      Queries the database using the given SQL string,
      creates a timeline row for each result,
      and adds all rows to the timelineContainer VBox.
    =======================================================*/
    private void loadFestivalEvents(String sql) {
        try {
            timelineContainer.getChildren().clear();

            db.connect();
            ResultSet rs = db.query(sql);

            int count = 0;

            while (rs.next()) {
                String name        = rs.getString("name");
                String date        = rs.getString("date");
                String location    = rs.getString("location");
                String description = rs.getString("description");
                String time        = rs.getString("time");
                int    isHighlight = rs.getInt("is_highlight");

                HBox eventRow = createEventRow(
                    name, date, location,
                    description, time, isHighlight
                );

                timelineContainer.getChildren().add(eventRow);
                count++;
            }

            System.out.println("Loaded " + count + " events.");
            db.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      CREATE EVENT ROW
      Builds one complete timeline row for a single event.
      Structure: HBox [ Date Box | Connector | Event Card ]
      Returns the finished HBox to be added to the timeline.
    =======================================================*/
    private HBox createEventRow(
        String name, String date,
        String location, String description,
        String time, int isHighlight) {

        /*-----------------------------------------------
          DATE BOX — left side of the timeline row
          Splits "April 10" into day="10" and month="APR"
          Red text if highlight event, blue if normal
        -----------------------------------------------*/
        String[] dateParts = date.split(" ");
        String month = dateParts[0].toUpperCase().substring(0, 3);
        String day   = dateParts.length > 1 ? dateParts[1] : "?";

        Label dayLabel = new Label(day);
        dayLabel.getStyleClass().add(
            isHighlight == 1 ? "date-day-highlight" : "date-day-normal"
        );

        Label monthLabel = new Label(month);
        monthLabel.getStyleClass().add("date-month");

        VBox dateBox = new VBox(0, dayLabel, monthLabel);
        dateBox.setAlignment(Pos.CENTER);
        dateBox.setPrefWidth(80);
        dateBox.getStyleClass().add("date-box");
        dateBox.getStylesheets().add(cssPath);

        /*-----------------------------------------------
          CONNECTOR — vertical line with dot in the middle
          Visually connects the date box to the event card
          Red dot for highlight events, blue for normal
        -----------------------------------------------*/
        Region lineTop = new Region();
        lineTop.setPrefHeight(20);
        lineTop.setPrefWidth(2);
        lineTop.getStyleClass().add("timeline-line");

        Label dot = new Label("●");
        dot.getStyleClass().add(
            isHighlight == 1 ? "timeline-dot-highlight" : "timeline-dot-normal"
        );

        Region lineBottom = new Region();
        lineBottom.setPrefHeight(20);
        lineBottom.setPrefWidth(2);
        lineBottom.getStyleClass().add("timeline-line");

        VBox connector = new VBox(0, lineTop, dot, lineBottom);
        connector.setAlignment(Pos.CENTER);
        connector.setPrefWidth(40);
        connector.getStylesheets().add(cssPath);

        /*-----------------------------------------------
          EVENT CARD — right side of the timeline row
          Contains title, status pill, location,
          description, time, and an action button.
          Red border card for world record events.
        -----------------------------------------------*/
        Label titleLabel = new Label(name);
        titleLabel.getStyleClass().add("event-title");
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Label statusPill = new Label(getStatusText(name));
        statusPill.getStyleClass().add(
            getStatusPillClass(name, isHighlight)
        );

        HBox titleRow = new HBox(10, titleLabel, statusPill);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label locationLabel = new Label("📍  " + location);
        locationLabel.getStyleClass().add("event-location");

        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("event-description");
        descLabel.setWrapText(true);

        Label timeLabel = new Label("🕐  " + time);
        timeLabel.getStyleClass().add("event-time");
        HBox.setHgrow(timeLabel, Priority.ALWAYS);

        /*-----------------------------------------------
          ACTION BUTTON
          Red "View Map" button for highlight events
          Blue "Add to Calendar" for normal events
        -----------------------------------------------*/
        Button actionBtn;
        if (isHighlight == 1) {
            actionBtn = new Button("🗺  View Map");
            actionBtn.getStyleClass().add("map-button");
        } else {
            actionBtn = new Button("+ Add to Calendar");
            actionBtn.getStyleClass().add("calendar-button");
        }

        HBox footerRow = new HBox(10, timeLabel, actionBtn);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        VBox eventCard = new VBox(8,
            titleRow, locationLabel, descLabel, footerRow
        );
        HBox.setHgrow(eventCard, Priority.ALWAYS);
        eventCard.getStyleClass().add(
            isHighlight == 1 ? "event-card-highlight" : "event-card"
        );
        eventCard.getStylesheets().add(cssPath);

        HBox row = new HBox(0, dateBox, connector, eventCard);
        row.setAlignment(Pos.TOP_LEFT);

        return row;
    }

    /*=======================================================
      STATUS HELPER METHODS
      Returns the correct status label text and CSS pill
      class based on the event name and highlight flag.
    =======================================================*/
    private String getStatusText(String name) {
        if (name.contains("Opening"))     return "Opening";
        if (name.contains("Closing"))     return "Closing";
        if (name.contains("Kalutan"))     return "🏆 World Record";
        if (name.contains("Parade"))      return "Main Event";
        if (name.contains("Competition")) return "Competition";
        if (name.contains("Pageant"))     return "Pageant";
        if (name.contains("Dancing"))     return "Competition";
        if (name.contains("Trade"))       return "Trade Fair";
        return "Event";
    }

    private String getStatusPillClass(String name, int isHighlight) {
        if (isHighlight == 1)         return "pill-red";
        if (name.contains("Opening")) return "pill-gold";
        if (name.contains("Closing")) return "pill-gold";
        return "pill-blue";
    }

    /*=======================================================
      TAB FILTER METHODS
    =======================================================*/
    @FXML
    private void filterAll() {
        resetTabs();
        tabAll.getStyleClass().setAll("filter-festival-inactive");
        tabAll.getStyleClass().setAll("filter-festival-active");
        loadFestivalEvents("SELECT * FROM festival_events");
    }

    @FXML
    private void filterApril() {
        resetTabs();
        tabApril.getStyleClass().setAll("filter-festival-inactive");
        tabApril.getStyleClass().setAll("filter-festival-active");
        loadFestivalEvents(
            "SELECT * FROM festival_events WHERE date LIKE 'April%'"
        );
    }

    @FXML
    private void filterMay() {
        resetTabs();
        tabMay.getStyleClass().setAll("filter-festival-inactive");
        tabMay.getStyleClass().setAll("filter-festival-active");
        loadFestivalEvents(
            "SELECT * FROM festival_events WHERE date LIKE 'May%'"
        );
    }

    @FXML
    private void filterMain() {
        resetTabs();
        tabMain.getStyleClass().setAll("filter-festival-inactive");
        tabMain.getStyleClass().setAll("filter-festival-active");
        loadFestivalEvents(
            "SELECT * FROM festival_events WHERE is_highlight = 1"
        );
    }

    /*=======================================================
      RESET TABS
      Sets all tab buttons to inactive style before
      one of them is set to active by a filter method.
    =======================================================*/
    private void resetTabs() {
        tabAll.getStyleClass().remove("filter-festival-active");
        tabApril.getStyleClass().remove("filter-festival-active");
        tabMay.getStyleClass().remove("filter-festival-active");
        tabMain.getStyleClass().remove("filter-festival-active");

        tabAll.getStyleClass().add("filter-festival-inactive");
        tabApril.getStyleClass().add("filter-festival-inactive");
        tabMay.getStyleClass().add("filter-festival-inactive");
        tabMain.getStyleClass().add("filter-festival-inactive");

    }

    /*=======================================================
      NAVIGATION METHODS
      Loads a new FXML screen while preserving the current
      window size and maximized state.
    =======================================================*/
    @FXML private void goHome()       { loadScreen("home.fxml", "Home"); }
    @FXML private void goFoodFinder() { loadScreen("foodFinder.fxml", "Food Finder"); }
    @FXML private void goHeritage()   { loadScreen("heritageView.fxml", "Heritage Viewer"); }
    @FXML private void goTransport()  { loadScreen("transportGuide.fxml", "Transport Guide"); }
    @FXML private void goFestival()   { System.out.println("Already on Festival."); }

    private void loadScreen(String fxmlFile, String title) {
        try {
            File file = new File("src/fxml/" + fxmlFile);
            Parent root = FXMLLoader.load(file.toURI().toURL());
            Stage stage = (Stage) btnHome.getScene().getWindow();

            boolean wasMaximized = stage.isMaximized();
            double  currentWidth  = stage.getWidth();
            double  currentHeight = stage.getHeight();

            Scene scene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(scene);
            stage.setTitle("POLARIS | " + title);
            stage.setMaximized(wasMaximized);
            stage.show();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}