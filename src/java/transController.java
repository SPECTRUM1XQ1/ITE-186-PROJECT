import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.File;
import java.sql.ResultSet;

public class transController {

    /*=======================================================
      Connects Java variables to transportGuide.fxml
      sidebar buttons, search field, results label,
      route card grid, and transport type tab buttons
    =======================================================*/
    @FXML private Button    btnHome;
    @FXML private Button    btnFood;
    @FXML private Button    btnHeritage;
    @FXML private Button    btnTransport;
    @FXML private Button    btnFestival;
    @FXML public TextField searchInput;
    @FXML private Label     resultsLabel;
    @FXML private GridPane  routeCardContainer;
    @FXML private Button    filterVehicle;
    @FXML private Button    filterRouteAll;
    @FXML private Button    filterAll;
    @FXML private Button    filterJeepney;
    @FXML private Button    filterTricycle;
    @FXML private Button    filterRouteTondaligan;
    @FXML private Button    filterRoutePantal;
    @FXML private Button    filterRouteLucao;
    @FXML private Button    filterRouteBonuan;
    @FXML private Button    filterRouteDowntown;
    
    /*=======================================================
      Opens and queries polaris.db
    =======================================================*/
    private DatabaseHelper db = new DatabaseHelper();

    /*=======================================================
      Path to the CSS file used to style dynamically
      created route cards
    =======================================================*/
    private String cssPath = new File("src/css/transportStyle.css")
        .toURI().toString();

    /*=======================================================
      Runs automatically when the Transport Guide screen
      opens and loads all route cards from the database
    =======================================================*/
    @FXML
    public void initialize() {
        loadTransportCards("SELECT * FROM routes");
    }

    /*=======================================================
      Clears the card grid, queries the database, and
      rebuilds all route cards in a 2-column layout
    =======================================================*/
    private void loadTransportCards(String sql) {
        try {
            routeCardContainer.getChildren().clear();

            db.connect();
            ResultSet rs = db.query(sql);

            int col   = 0;
            int row   = 0;
            int count = 0;

            while (rs.next()) {
                String type        = rs.getString("type");
                String destination = rs.getString("destination");
                String path_in     = rs.getString("path_in");
                String path_out    = rs.getString("path_out");
                String terminal    = rs.getString("terminal");
                String fare        = rs.getString("fare");
                String hours       = rs.getString("hours");

                VBox card = createRouteCard(
                    type, destination, path_in,
                    path_out, terminal, fare, hours
                );

                GridPane.setColumnIndex(card, col);
                GridPane.setRowIndex(card, row);
                routeCardContainer.getChildren().add(card);

                col++;
                count++;

                if (col >= 2) {
                    col = 0;
                    row++;
                }
            }

            resultsLabel.setText(
                "Showing " + count + " routes in Dagupan City"
            );

            db.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      Builds and returns one complete route card using
      data from the database, including the accent bar,
      transport icon, route path, terminal box, stop pills,
      and the View Route Map button
    =======================================================*/
    private VBox createRouteCard(
        String type,       String destination,
        String path_in,    String path_out,
        String terminal,   String fare,
        String hours) {

        Region accentBar = new Region();
        accentBar.setPrefHeight(5);
        accentBar.getStyleClass().add(
            type.equals("Jeepney") ? "accent-jeepney" : "accent-tricycle"
        );

        Label iconLabel = new Label(
            type.equals("Jeepney") ? "🚐" : "🛺"
        );
        iconLabel.getStyleClass().add(
            type.equals("Jeepney") ? "icon-jeepney" : "icon-tricycle"
        );

        Label typeLabel = new Label(
            type.equals("Jeepney") ? "PUBLIC JEEPNEY" : "TRICYCLE"
        );
        typeLabel.getStyleClass().add("type-label");
        HBox.setHgrow(typeLabel, Priority.ALWAYS);

        Label fareLabel = new Label(fare);
        fareLabel.getStyleClass().add("fare-label");

        HBox headerRow = new HBox(10, iconLabel, typeLabel, fareLabel);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label routeTitle = new Label("Dagupan → " + destination);
        routeTitle.getStyleClass().add("route-title");
        routeTitle.setWrapText(true);

        String pathDisplay = path_in.replace(",", " → ");
        Label pathLabel = new Label("🛣  " + pathDisplay);
        pathLabel.getStyleClass().add("route-path");
        pathLabel.setWrapText(true);

        Label terminalLabel = new Label("📍 Terminal: " + terminal);
        terminalLabel.getStyleClass().add("terminal-text");
        terminalLabel.setWrapText(true);

        Label hoursLabel = new Label("🕐 Operating: " + hours);
        hoursLabel.getStyleClass().add("terminal-text");

        VBox terminalBox = new VBox(4, terminalLabel, hoursLabel);
        terminalBox.getStyleClass().add("terminal-box");

        String[] stops = path_in.split(",");
        HBox stopsRow = new HBox(6);
        for (String stop : stops) {
            Label stopPill = new Label(stop.trim());
            stopPill.getStyleClass().add("stop-pill");
            stopsRow.getChildren().add(stopPill);
        }

        Button routeBtn = new Button("🗺  View Full Route Map");
        routeBtn.setMaxWidth(Double.MAX_VALUE);
        routeBtn.getStyleClass().add("route-button");

        VBox cardBody = new VBox(10,
            headerRow, routeTitle, pathLabel,
            terminalBox, stopsRow, routeBtn
        );
        cardBody.getStyleClass().add("card-body");

        VBox card = new VBox(0, accentBar, cardBody);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("route-card");
        card.getStylesheets().add(cssPath);

        return card;
    }

    /*=======================================================
      Filters route cards based on text typed in the
      search input, searching destination, path, and terminal
    =======================================================*/
    @FXML
    public void handleSearch() {
        String query = searchInput.getText().trim();

        if (query.isEmpty()) {
            loadTransportCards("SELECT * FROM routes");
        } else {
            loadTransportCards(
                "SELECT * FROM routes WHERE " +
                "destination LIKE '%" + query + "%' OR " +
                "path_in LIKE '%" + query + "%' OR " +
                "terminal LIKE '%" + query + "%'"
            );
        }
    }

    /*=======================================================
    Shows all frequent routes and sets the tab as active 
    when the All Routes tab is clicked
    =======================================================*/
    @FXML
    private void filterByRoute(ActionEvent e) {
        resetFilterFrequent();
        Button clicked = (Button) e.getSource();
        String route = clicked.getText();

        clicked.getStyleClass().setAll("filter-transport-active");
        clicked.getStyleClass().setAll("filter-transport-inactive");

        loadTransportCards(
            "SELECT * FROM routes WHERE " +
            "destination LIKE '%" + route + "%' OR " +
            "path_in LIKE '%" + route + "%'"
        );
    }

    private void resetFilterFrequent() {


        filterRouteAll.getStyleClass().remove("filter-transport-active");
        filterRouteTondaligan.getStyleClass().remove("filter-transport-active"); 
        filterRoutePantal.getStyleClass().remove("filter-transport-active");
        filterRouteLucao.getStyleClass().remove("filter-transport-active");
        filterRouteBonuan.getStyleClass().remove("filter-transport-active");
        filterRouteDowntown.getStyleClass().remove("filter-transport-active");

        filterRouteAll.getStyleClass().add("filter-transport-inactive");
        filterRouteTondaligan.getStyleClass().add("filter-transport-inactive"); 
        filterRoutePantal.getStyleClass().add("filter-transport-inactive");
        filterRouteLucao.getStyleClass().add("filter-transport-inactive");
        filterRouteBonuan.getStyleClass().add("filter-transport-inactive");
        filterRouteDowntown.getStyleClass().add("filter-transport-inactive");
    }

    /*=======================================================
      Shows all vehicles and sets the tab as active 
      when the All Routes tab is clicked
    =======================================================*/
    @FXML
    private void filterVehicle(ActionEvent e) {
        resetFilter();
        
        Button clicked = (Button) e.getSource();
        String route = clicked.getText().trim().replaceAll("[^a-zA-Z]", "");
        System.out.println("Clicked: " + route);
        if (route.equalsIgnoreCase("Jeepney")) {
            clicked.getStyleClass().add("filter-transport-active");
            clicked.getStyleClass().remove("filter-transport-inactive");
            loadTransportCards(
                "SELECT * FROM routes WHERE type = 'Jeepney'"
            );
        }
        
        else if (route.equalsIgnoreCase("Tricycle")) {
            clicked.getStyleClass().add("filter-transport-active");
            clicked.getStyleClass().remove("filter-transport-inactive");
            loadTransportCards(
                "SELECT * FROM routes WHERE type = 'Tricycle'"
            );
        }

        else {
            clicked.getStyleClass().add("filter-transport-active");
            clicked.getStyleClass().remove("filter-transport-inactive");
            loadTransportCards("SELECT * FROM routes");
        }

    } 
    /*=======================================================
      RESET TABS
      Sets all tab buttons to inactive style before
      one of them is set to active by a filter method.
    =======================================================*/
    public void resetFilter(){
        filterAll.getStyleClass().setAll("filter-transport-inactive");
        filterJeepney.getStyleClass().setAll("filter-transport-inactive"); 
        filterTricycle.getStyleClass().setAll("filter-transport-inactive");
    }

    /*=======================================================
      Navigates to the selected screen from the sidebar
    =======================================================*/
    @FXML private void goHome()       { loadScreen("home.fxml", "Home"); }
    @FXML private void goFoodFinder() { loadScreen("foodFinder.fxml", "Food Finder"); }
    @FXML private void goHeritage()   { loadScreen("heritageView.fxml", "Heritage Viewer"); }
    @FXML private void goTransport()  { System.out.println("Already on Transport."); }
    @FXML private void goFestival()   { loadScreen("festivalCalendar.fxml", "Festival Calendar"); }

    /*=======================================================
      Loads the target FXML screen while preserving the
      current window size and maximized state
    =======================================================*/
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