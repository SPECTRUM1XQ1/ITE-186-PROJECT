import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.event.ActionEvent;
import java.io.File;
import javafx.scene.layout.Region;
import java.sql.ResultSet;

public class foodFinderController {

    /*=======================================================
      Connects Java variables to foodFinder.fxml elements
    =======================================================*/
    @FXML private Button btnHome;
    @FXML private Button btnFood;
    @FXML private Button btnHeritage;
    @FXML private Button btnTransport;
    @FXML private Button btnFestival;
    @FXML private Button filterAll;
    @FXML private Button filterBonuanGueset;
    @FXML private Button filterArellanoSt;
    @FXML private Button filterPantalHub;
    @FXML private Button filterTondaligan;
    @FXML public TextField searchInput;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private Label resultsLabel;
    @FXML private GridPane foodCardContainer;

    /*=======================================================
      Opens and queries polaris.db
    =======================================================*/
    private DatabaseHelper db = new DatabaseHelper();

    /*=======================================================
      Path to the CSS file used to style dynamically created cards
    =======================================================*/
    private String cssPath = new File("src/css/foodFinderStyle.css")
        .toURI().toString();

    /*=======================================================
      Runs automatically when the Food Finder screen opens
    =======================================================*/
    @FXML
    public void initialize() {

        /*=======================================================
          Populates the category dropdown with filter options
        =======================================================*/
        categoryFilter.getItems().addAll(
            "All Categories",
            "Fine Dining",
            "Casual Dining",
            "Public Markets",
            "Street Food"
        );
        categoryFilter.setValue("All Categories");

        /*=======================================================
          Loads all food place cards from the database on startup
        =======================================================*/
        loadFoodCards("SELECT * FROM food_places");
    }

    /*=======================================================
      Clears the card grid, queries the database, and
      rebuilds all cards
    =======================================================*/
    private void loadFoodCards(String sql) {
        try {
            foodCardContainer.getChildren().clear();

            db.connect();
            ResultSet rs = db.query(sql);

            int column = 0;
            int row    = 0;
            int count  = 0;

            /*=======================================================
              Loops through each database row and creates one card per row
            =======================================================*/
            while (rs.next()) {
                String name      = rs.getString("name");
                String category  = rs.getString("category");
                String location  = rs.getString("location");
                String specialty = rs.getString("specialty");
                String hours     = rs.getString("hours");
                String price     = rs.getString("price_range");

                VBox card = createFoodCard(
                    name, category, location,
                    specialty, hours, price
                );

                
                /*=======================================================
                  Places each card in the correct column and row of the grid
                =======================================================*/
                GridPane.setColumnIndex(card, column);
                GridPane.setRowIndex(card, row);
                foodCardContainer.getChildren().add(card);

                column++;
                count++;

                /*=======================================================
                  Moves to the next row after every 3 cards
                =======================================================*/
                if (column == 3) {
                    column = 0;
                    row++;
                }
            }

            /*=======================================================
              Updates the results count label above the card grid
            =======================================================*/
            resultsLabel.setText(
                "Showing " + count + " places in Dagupan City"
            );

            db.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      Builds and returns one complete food card using
      data from the database
    =======================================================*/
    private VBox createFoodCard(
        String name,     String category,
        String location, String specialty,
        String hours,    String price) {

        /*=======================================================
          Creates the top image area with an emoji and price tag overlay
        =======================================================*/
        Label iconLabel = new Label(getEmojiForCategory(category));
        iconLabel.getStyleClass().add("card-emoji");
        StackPane.setAlignment(iconLabel, Pos.CENTER);

        Label priceTag = new Label(price);
        priceTag.getStyleClass().add("price-tag");
        StackPane.setAlignment(priceTag, Pos.BOTTOM_RIGHT);

        StackPane imageArea = new StackPane(iconLabel, priceTag);
        imageArea.setPrefHeight(160);
        imageArea.getStyleClass().add(
            getImageClassForCategory(category)
        );

        /*=======================================================
          Creates the title row showing place name and category pill
        =======================================================*/
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("card-name");
        nameLabel.setWrapText(true);
        HBox.setHgrow(nameLabel, Priority.ALWAYS);

        Label categoryPill = new Label(category);
        categoryPill.setMinWidth(Region.USE_PREF_SIZE);
        categoryPill.getStyleClass().add(getPillClassForCategory(category));
        HBox titleRow = new HBox(8, nameLabel, categoryPill);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        /*=======================================================
          Creates the detail labels showing location, specialty, hours
        =======================================================*/
        Label locationLabel = new Label("📍 " + location);
        locationLabel.getStyleClass().add("card-meta");

        Label specialtyLabel = new Label("⭐ " + specialty);
        specialtyLabel.getStyleClass().add("card-meta");

        Label hoursLabel = new Label("🕐 Open: " + hours);
        hoursLabel.getStyleClass().add("card-meta");

        /*=======================================================
          Creates the View Details button at the bottom of the card
        =======================================================*/
        Button detailsBtn = new Button("View Details & Schedule");
        detailsBtn.setMaxWidth(Double.MAX_VALUE);
        detailsBtn.getStyleClass().add("details-button");

        /*=======================================================
          Creates the How to Get Here button that opens a popup
          showing routes passing through this food place's location.
          Extracts the keyword from the location string to use
          as the search term in the routes table.
        =======================================================*/
        Button howToGetHereBtn = new Button("🚐  How to Get Here?");
        howToGetHereBtn.setMaxWidth(Double.MAX_VALUE);
        howToGetHereBtn.setStyle(
            "-fx-background-color: #0056b3;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 0 10 0;" +
            "-fx-cursor: hand;"
        );

        // Extract first keyword from location for route matching
        // e.g. "Catacdang St, Bonuan Gueset" → "Bonuan"
        String locationKeyword = extractLocationKeyword(location);

        howToGetHereBtn.setOnAction(e ->
            showHowToGetHerePopup(name, locationKeyword)
        );

        /*=======================================================
          Groups all text content into the card info section
        =======================================================*/
        VBox cardInfo = new VBox(8,
            titleRow, locationLabel,
            specialtyLabel, hoursLabel,
            detailsBtn, howToGetHereBtn
        );
        cardInfo.getStyleClass().add("card-info");

        /*=======================================================
          Combines the image area and card info into the full card
        =======================================================*/
        VBox card = new VBox(0, imageArea, cardInfo);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("food-card");
        card.getStylesheets().add(cssPath);

        return card;
    }

    /*=======================================================
      Extracts the most useful keyword from a location string
      to use when searching for matching routes.
      Splits by comma and returns the most specific part.
      e.g. "Catacdang St, Bonuan Gueset" → "Bonuan"
           "Arellano St, Dagupan City"   → "Arellano"
           "Pantal, Dagupan City"        → "Pantal"
    =======================================================*/
    private String extractLocationKeyword(String location) {
        String[] parts = location.split(",");

        // Try each part to find a meaningful keyword
        // Skip generic words like "Dagupan" and "City"
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.equalsIgnoreCase("Dagupan City") &&
                !trimmed.equalsIgnoreCase("Dagupan") &&
                !trimmed.equalsIgnoreCase("City")) {

                // Extract first word only for broader matching
                String firstWord = trimmed.split(" ")[0];
                return firstWord;
            }
        }
        // Fallback — use the whole location
        return location;
    }

    /*=======================================================
      Shows a popup dialog listing all transport routes
      that pass through the food place's location.
      Queries the routes table using the location keyword
      and displays each matching route in a styled card.
    =======================================================*/
    private void showHowToGetHerePopup(
        String placeName, String locationKeyword) {

        // ── CREATE POPUP STAGE ────────────────────────────
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.DECORATED);
        popup.setTitle("🚐 How to Get There");
        popup.setWidth(500);
        popup.setMinWidth(400);

        // ── POPUP HEADER ──────────────────────────────────
        Label titleLabel = new Label("🚐 How to get to");
        titleLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #6b7a8d;"
        );

        Label placeLabel = new Label(placeName);
        placeLabel.setWrapText(true);
        placeLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #002855;"
        );

        Label keywordLabel = new Label(
            "📍 Searching routes near: " + locationKeyword
        );
        keywordLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #6b7a8d;"
        );

        VBox header = new VBox(4, titleLabel, placeLabel, keywordLabel);
        header.setStyle(
            "-fx-padding: 20 20 16 20;" +
            "-fx-border-color: transparent transparent #e2e8f0 transparent;" +
            "-fx-border-width: 0 0 1 0;"
        );

        // ── ROUTE RESULTS ─────────────────────────────────
        VBox routeList = new VBox(12);
        routeList.setStyle("-fx-padding: 16 20 16 20;");

        try {
            db.connect();

            ResultSet rs = db.query(
                "SELECT * FROM routes WHERE " +
                "path_in LIKE '%" + locationKeyword + "%' OR " +
                "path_out LIKE '%" + locationKeyword + "%' OR " +
                "destination LIKE '%" + locationKeyword + "%'"
            );

            int routeCount = 0;

            while (rs.next()) {
                String type        = rs.getString("type");
                String destination = rs.getString("destination");
                String path_in     = rs.getString("path_in");
                String terminal    = rs.getString("terminal");
                String fare        = rs.getString("fare");
                String hours       = rs.getString("hours");

                // Build one route result card
                VBox routeCard = createRouteResultCard(
                    type, destination, path_in,
                    terminal, fare, hours
                );

                routeList.getChildren().add(routeCard);
                routeCount++;
            }

            db.disconnect();

            /*-----------------------------------------------
              Show message if no routes found for this location
            -----------------------------------------------*/
            if (routeCount == 0) {
                Label noRouteLabel = new Label(
                    "😔 No direct routes found near " +
                    locationKeyword + ".\n" +
                    "Try taking a tricycle from downtown."
                );
                noRouteLabel.setWrapText(true);
                noRouteLabel.setStyle(
                    "-fx-font-size: 13px;" +
                    "-fx-text-fill: #6b7a8d;" +
                    "-fx-padding: 10 0 10 0;"
                );
                routeList.getChildren().add(noRouteLabel);
            }

        } catch (Exception e) {
            System.out.println("❌ Route search error: " + e.getMessage());
        }

        // ── CLOSE BUTTON ──────────────────────────────────
        Button closeBtn = new Button("Close");
        closeBtn.setMaxWidth(Double.MAX_VALUE);
        closeBtn.setStyle(
            "-fx-background-color: #f1f5f9;" +
            "-fx-text-fill: #002855;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 0 10 0;" +
            "-fx-cursor: hand;"
        );
        closeBtn.setOnAction(e -> popup.close());

        VBox closeBox = new VBox(closeBtn);
        closeBox.setStyle("-fx-padding: 0 20 20 20;");

        // ── SCROLL + LAYOUT ───────────────────────────────
        ScrollPane scroll = new ScrollPane(routeList);
        scroll.setFitToWidth(true);
        scroll.setStyle(
            "-fx-background: white;" +
            "-fx-background-color: white;" +
            "-fx-border-color: transparent;"
        );
        scroll.setPrefHeight(350);

        VBox popupRoot = new VBox(0, header, scroll, closeBox);
        popupRoot.setStyle("-fx-background-color: white;");

        popup.setScene(new Scene(popupRoot));
        popup.showAndWait();
    }

    /*=======================================================
      Builds one route result card inside the popup.
      Shows the transport type, destination, path stops,
      terminal info, fare, and operating hours.
    =======================================================*/
    private VBox createRouteResultCard(
        String type, String destination,
        String path_in, String terminal,
        String fare, String hours) {

        // Transport icon and type label
        String icon  = type.equals("Jeepney") ? "🚐" : "🛺";
        String color = type.equals("Jeepney") ? "#0056b3" : "#2e7d32";
        String bg    = type.equals("Jeepney") ? "#e3f2fd" : "#e8f5e9";

        Label iconLabel = new Label(icon + "  " + type.toUpperCase());
        iconLabel.setStyle(
            "-fx-background-color: " + bg + ";" +
            "-fx-text-fill: " + color + ";" +
            "-fx-background-radius: 20;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 4 12 4 12;"
        );

        // Route destination title
        Label destLabel = new Label("Dagupan → " + destination);
        destLabel.setWrapText(true);
        destLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #002855;"
        );

        // Route path with arrows
        String pathDisplay = path_in.replace(",", " → ");
        Label pathLabel = new Label("🛣  " + pathDisplay);
        pathLabel.setWrapText(true);
        pathLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #6b7a8d;"
        );

        // Terminal and hours info
        Label termLabel = new Label("📍 Terminal: " + terminal);
        termLabel.setWrapText(true);
        termLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #92400e;"
        );

        Label hoursLabel = new Label("🕐 " + hours);
        hoursLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #92400e;"
        );

        Label fareLabel = new Label("💰 Fare: " + fare);
        fareLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2e7d32;"
        );

        VBox infoBox = new VBox(4, termLabel, hoursLabel, fareLabel);
        infoBox.setStyle(
            "-fx-background-color: #fffbeb;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #fde68a;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 10 12 10 12;"
        );

        // Full route card
        VBox card = new VBox(8,
            iconLabel, destLabel, pathLabel, infoBox
        );
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 16;" +
            "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.06),8,0,0,2);"
        );

        return card;
    }

    /*=======================================================
      Returns the correct emoji based on food category
    =======================================================*/
    private String getEmojiForCategory(String category) {
        switch (category) {
            case "Fine Dining":   return "🥘";
            case "Casual Dining": return "🍽️";
            case "Street Food":   return "🍢";
            case "Public Market": return "🛒";
            default:              return "🐟";
        }
    }

    /*=======================================================
      Returns the correct image background CSS class based on food category
    =======================================================*/
    private String getImageClassForCategory(String category) {
        switch (category) {
            case "Fine Dining":   return "card-image-gold";
            case "Casual Dining": return "card-image-green";
            case "Street Food":   return "card-image-grey";
            default:              return "card-image-blue";
        }
    }

    /*=======================================================
      Returns the correct category pill CSS class based on food category
    =======================================================*/
    private String getPillClassForCategory(String category) {
        switch (category) {
            case "Fine Dining":   return "pill-gold";
            case "Casual Dining": return "pill-green";
            case "Street Food":   return "pill-grey";
            default:              return "pill-blue";
        }
    }

    /*=======================================================
      Filters food cards based on text typed in the search input
    =======================================================*/
    @FXML
    public void handleSearch() {
        String query = searchInput.getText().trim();

        if (query.isEmpty()) {
            loadFoodCards("SELECT * FROM food_places");
        } else {
            loadFoodCards(
                "SELECT * FROM food_places WHERE " +
                "name LIKE '%" + query + "%' OR " +
                "location LIKE '%" + query + "%' OR " +
                "specialty LIKE '%" + query + "%'"
            );
        }
    }

    /*=======================================================
      Filters food cards based on the selected category in the dropdown
    =======================================================*/
    @FXML
    private void handleCategoryFilter() {
        String selected = categoryFilter.getValue();

        if (selected.equals("All Categories")) {
            loadFoodCards("SELECT * FROM food_places");
        } else {
            loadFoodCards(
                "SELECT * FROM food_places " +
                "WHERE category = '" + selected + "'"
            );
        }
    }

    /*=======================================================
      Filters food cards based on the area chip button clicked
    =======================================================*/
    @FXML
    private void filterHeritage(ActionEvent e) {
        resetFilters();
        Button clicked = (Button) e.getSource();
        String area = clicked.getText();
        clicked.getStyleClass().setAll("filter-heritage-inactive");
        clicked.getStyleClass().setAll("filter-heritage-active");
        loadFoodCards(
            "SELECT * FROM food_places " +
            "WHERE location LIKE '%" + area + "%'"
        );
    }

    private void resetFilters() {
        filterAll.getStyleClass().remove("filter-heritage-active");
    filterBonuanGueset.getStyleClass().remove("filter-heritage-active");
    filterArellanoSt.getStyleClass().remove("filter-heritage-active");
    filterPantalHub.getStyleClass().remove("filter-heritage-active");
    filterTondaligan.getStyleClass().remove("filter-heritage-active");

    filterAll.getStyleClass().add("filter-heritage-inactive");
    filterBonuanGueset.getStyleClass().add("filter-heritage-inactive");
    filterArellanoSt.getStyleClass().add("filter-heritage-inactive");
    filterPantalHub.getStyleClass().add("filter-heritage-inactive");
    filterTondaligan.getStyleClass().add("filter-heritage-inactive");
    }
    /*=======================================================
      Navigates to the selected screen from the sidebar
    =======================================================*/
    @FXML private void goHome()       { loadScreen("home.fxml", "Home"); }
    @FXML private void goFoodFinder() { System.out.println("Already here."); }
    @FXML private void goHeritage()   { loadScreen("heritageView.fxml", "Heritage Viewer"); }
    @FXML private void goTransport()  { loadScreen("transportGuide.fxml", "Transport Guide"); }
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