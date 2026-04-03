import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.event.ActionEvent;
import java.io.File;
import java.sql.ResultSet;

public class heritageController {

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

    /*=======================================================
      Navigates to the selected screen from the sidebar
    =======================================================*/
    @FXML private void goHome()       { loadScreen("home.fxml", "Home"); }
    @FXML private void goFoodFinder() { loadScreen("foodFinder.fxml", "Food Finder"); }
    @FXML private void goHeritage()   { System.out.println("Already on Heritage."); }
    @FXML private void goTransport()  { loadScreen("transportGuide.fxml", "Transport Guide"); }
    @FXML private void goFestival()   { loadScreen("festivalCalendar.fxml", "Festival Calendar"); }

    /*=======================================================
      Connects Java variables to heritageView.fxml elements
    =======================================================*/
    @FXML private Button    btnHome;
    @FXML private Button    btnFood;
    @FXML private Button    btnHeritage;
    @FXML private Button    btnTransport;
    @FXML private Button    btnFestival;
    @FXML private Button    filterAll;
    @FXML private Button    filterWWIISites;
    @FXML private Button    filterReligious;
    @FXML private Button    filterNature;
    @FXML private Button    filterMonuments;
    @FXML public  TextField searchInput;
    @FXML private Label     resultsLabel;
    @FXML private GridPane  heritageCardContainer;

    /*=======================================================
      Opens and queries polaris.db
    =======================================================*/
    private DatabaseHelper db = new DatabaseHelper();

    /*=======================================================
      Path to the CSS file 
    =======================================================*/
    private String cssPath = new File("src/css/heritageStyle.css")
        .toURI().toString();

    /*=======================================================
      Runs automatically when the Heritage Viewer screen opens
      and loads all landmark cards from the database
    =======================================================*/
    @FXML
    public void initialize() {
        loadHeritageCards("SELECT * FROM landmarks");
        System.out.println("Heritage Loading");
    }

    /*=======================================================
      Clears the card grid, queries the database, and
      rebuilds all heritage cards in a 2-column layout
    =======================================================*/
    private void loadHeritageCards(String sql) {
        try {
            heritageCardContainer.getChildren().clear();

            db.connect();
            ResultSet rs = db.query(sql);

            int col   = 0;
            int row   = 0;
            int count = 0;

            /*=======================================================
              Loops through each database row and creates one card per row
            =======================================================*/
            while (rs.next()) {
                String name        = rs.getString("name");
                String category    = rs.getString("category");
                String location    = rs.getString("location");
                String description = rs.getString("description");
                String history     = rs.getString("history");

                VBox card = createHeritageCard(
                    name, category, location,
                    description, history
                );

                /*=======================================================
                  Places each card in the correct column and row of the grid
                =======================================================*/
                GridPane.setColumnIndex(card, col);
                GridPane.setRowIndex(card, row);
                heritageCardContainer.getChildren().add(card);

                col++;
                count++;

                /*=======================================================
                  Moves to the next row after every 2 cards
                =======================================================*/
                if (col >= 2) {
                    col = 0;
                    row++;
                }
            }

            /*=======================================================
              Updates the results count label above the card grid
            =======================================================*/
            resultsLabel.setText(
                "Showing " + count + " landmarks in Dagupan City"
            );

            db.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      Builds and returns one complete heritage card using
      data from the database. Now includes a How to Get
      Here button that shows matching transport routes
      for this landmark's location.
    =======================================================*/
    private VBox createHeritageCard(
        String name,     String category,
        String location, String description,
        String history) {

        /*=======================================================
          Creates the top image area with emoji and category overlay text
        =======================================================*/
        Label iconLabel = new Label(getEmojiForCategory(category));
        iconLabel.getStyleClass().add("card-emoji");
        StackPane.setAlignment(iconLabel, Pos.CENTER);

        /*=======================================================
          Shows the category label at the bottom left of the image
        =======================================================*/
        Label categoryTag = new Label(category.toUpperCase());
        categoryTag.getStyleClass().add("card-category-tag");

        /*=======================================================
          Shows the landmark name over the image
        =======================================================*/
        Label nameOnImage = new Label(name);
        nameOnImage.getStyleClass().add("card-landmark-name");
        nameOnImage.setWrapText(true);

        /*=======================================================
          Groups the category tag and landmark name at the bottom left
        =======================================================*/
        VBox overlayText = new VBox(2, categoryTag, nameOnImage);
        overlayText.getStyleClass().add("card-overlay");
        StackPane.setAlignment(overlayText, Pos.BOTTOM_LEFT);

        /*=======================================================
          Layers the emoji and overlay text on the gradient background
        =======================================================*/
        StackPane imageArea = new StackPane(iconLabel, overlayText);
        imageArea.setPrefHeight(180);
        imageArea.getStyleClass().add(
            getImageClassForCategory(category)
        );

        /*=======================================================
          Creates the description text shown below the image
        =======================================================*/
        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("card-description");
        descLabel.setWrapText(true);

        /*=======================================================
          Creates the location and history labels in the meta section
        =======================================================*/
        Label locationLabel = new Label("📍  " + location);
        locationLabel.getStyleClass().add("card-meta");
        locationLabel.setWrapText(true);

        Label historyLabel = new Label("📜  " + history);
        historyLabel.getStyleClass().add("card-meta");
        historyLabel.setWrapText(true);

        /*=======================================================
          Groups location and history with a top border divider
        =======================================================*/
        VBox metaSection = new VBox(6, locationLabel, historyLabel);
        metaSection.getStyleClass().add("card-meta-section");

        /*=======================================================
          Creates the Read Full Trivia button
        =======================================================*/
        Button triviaBtn = new Button("Read Full Trivia");
        triviaBtn.setMaxWidth(Double.MAX_VALUE);
        triviaBtn.getStyleClass().add("trivia-button");

        /*=======================================================
          Creates the How to Get Here button that opens a popup
        =======================================================*/
        Button howToBtn = new Button("🚐  How to Get Here?");
        howToBtn.setMaxWidth(Double.MAX_VALUE);
        howToBtn.setStyle(
            "-fx-background-color: #0056b3;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 0 10 0;" +
            "-fx-cursor: hand;"
        );

        // Extract keyword from landmark location for route matching
        String locationKeyword = extractLocationKeyword(location);

        howToBtn.setOnAction(e ->
            showHowToGetHerePopup(name, locationKeyword)
        );


        /*=======================================================
          Groups description, meta section, trivia button,
          and how to get here button into the card body
        =======================================================*/
        VBox cardBody = new VBox(10,
            descLabel, metaSection, triviaBtn, howToBtn
        );
        cardBody.getStyleClass().add("card-body");

        /*=======================================================
          Combines the image area and card body into the full card
        =======================================================*/
        VBox card = new VBox(0, imageArea, cardBody);
        card.setMaxWidth(Double.MAX_VALUE);
        card.getStyleClass().add("heritage-card");
        card.getStylesheets().add(cssPath);

        return card;
    }

    /*=======================================================
      Extracts the most useful keyword from a location string
      to use when searching for matching transport routes.
      Skips generic words like "Dagupan" and "City".
      e.g. "Bonuan Gueset, Dagupan" → "Bonuan"
           "Lingayen Gulf, Dagupan"  → "Lingayen"
           "AB Fernandez Ave, Dagupan" → "AB"
    =======================================================*/
    private String extractLocationKeyword(String location) {
        String[] parts = location.split(",");

        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.equalsIgnoreCase("Dagupan City") &&
                !trimmed.equalsIgnoreCase("Dagupan") &&
                !trimmed.equalsIgnoreCase("City")) {

                // Return first word for broader matching
                return trimmed.split(" ")[0];
            }
        }
        return location;
    }

    /*=======================================================
      Shows a popup dialog listing all transport routes
      that pass near the landmark's location.
      Queries the routes table using the location keyword
      and displays each matching route in a styled card.
      =======================================================*/

    private void showHowToGetHerePopup(
        String landmarkName, String locationKeyword) { 
            // ── CREATE How to Get There POPUP STAGE ────────────────────────────
            Stage popupHowToGet = new Stage();
            popupHowToGet.initModality(Modality.APPLICATION_MODAL);
            popupHowToGet.initStyle(StageStyle.DECORATED);
            popupHowToGet.setTitle("🚐 How to Get There");
            popupHowToGet.setWidth(500);
            popupHowToGet.setMinWidth(400);


        // ── How to Get There POPUP HEADER ──────────────────────────────────
            Label howToGetThereLabel = new Label("🚐 How to get to");
            howToGetThereLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #6b7a8d;"
            );

            Label landmarkLabel = new Label(landmarkName);
            landmarkLabel.setWrapText(true);
            landmarkLabel.setStyle(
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

            VBox header = new VBox(4,
                howToGetThereLabel, landmarkLabel, keywordLabel
            );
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
                    "destination LIKE '%" + locationKeyword + "%' OR " +
                    "landmarks LIKE '%" + locationKeyword + "%'"
                );

                int routeCount = 0;

                while (rs.next()) {
                    String type        = rs.getString("type");
                    String destination = rs.getString("destination");
                    String path_in     = rs.getString("path_in");
                    String terminal    = rs.getString("terminal");
                    String fare        = rs.getString("fare");
                    String hours       = rs.getString("hours");

                    VBox routeCard = createRouteResultCard(
                        type, destination, path_in,
                        terminal, fare, hours
                    );

                    routeList.getChildren().add(routeCard);
                    routeCount++;
                }

                db.disconnect();

                /*-----------------------------------------------
                Show message if no routes found for this landmark
                -----------------------------------------------*/
                if (routeCount == 0) {
                    Label noRouteLabel = new Label(
                        "😔 No direct routes found near " +
                        locationKeyword + ".\n" +
                        "Try taking a tricycle from downtown Dagupan."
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
        closeBtn.setOnAction(e -> popupHowToGet.close());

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

        popupHowToGet.setScene(new Scene(popupRoot));
        popupHowToGet.showAndWait();
    }

    /*=======================================================
      Builds one route result card inside the popup.
      Shows transport type, destination, path stops,
      terminal info, fare, and operating hours.
    =======================================================*/
    private VBox createRouteResultCard(
        String type, String destination,
        String path_in, String terminal,
        String fare, String hours) {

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

        Label destLabel = new Label("Dagupan → " + destination);
        destLabel.setWrapText(true);
        destLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #002855;"
        );

        String pathDisplay = path_in.replace(",", " → ");
        Label pathLabel = new Label("🛣  " + pathDisplay);
        pathLabel.setWrapText(true);
        pathLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #6b7a8d;"
        );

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
      Returns the correct emoji based on landmark category
    =======================================================*/
    private String getEmojiForCategory(String category) {
        switch (category) {
            case "Religious":  return "⛪";
            case "WWII Sites": return "🗿";
            case "Monuments":  return "🏛️";
            default:           return "🏖️";
        }
    }

    /*=======================================================
      Returns the correct image background CSS class based on landmark category
    =======================================================*/
    private String getImageClassForCategory(String category) {
        switch (category) {
            case "Religious":  return "card-image-purple";
            case "WWII Sites": return "card-image-forest";
            case "Monuments":  return "card-image-navy";
            default:           return "card-image-ocean";
        }
    }

    /*=======================================================
      Filters landmark cards based on text typed in the search input
    =======================================================*/
    @FXML
    public void handleSearch() {
        String query = searchInput.getText().trim();

        if (query.isEmpty()) {
            loadHeritageCards("SELECT * FROM landmarks");
        } else {
            loadHeritageCards(
                "SELECT * FROM landmarks WHERE " +
                "name LIKE '%" + query + "%' OR " +
                "category LIKE '%" + query + "%' OR " +
                "description LIKE '%" + query + "%' OR " +
                "history LIKE '%" + query + "%'"
            );
        }
    }

    /*=======================================================
      Filters landmark cards based on the category chip button clicked
    =======================================================*/
    @FXML
    private void filterHeritage(ActionEvent e) {
        resetFilter();
        Button clicked = (Button) e.getSource();
        String category = clicked.getText();
        System.out.println("Filtering by category: " + category);
        if (category.equals("All")) {
            clicked.getStyleClass().setAll("filter-inactive");
            clicked.getStyleClass().setAll("filter-active");
            loadHeritageCards("SELECT * FROM landmarks");
        } else {
            clicked.getStyleClass().setAll("filter-inactive");
            clicked.getStyleClass().setAll("filter-active");
            loadHeritageCards(
                "SELECT * FROM landmarks " +
                "WHERE category = '" + category + "'"
            );
        }
    }
    private void resetFilter() {

        filterAll.getStyleClass().remove("filter-active");
        filterWWIISites.getStyleClass().remove("filter-active");
        filterReligious.getStyleClass().remove("filter-active");
        filterNature.getStyleClass().remove("filter-active");
        filterMonuments.getStyleClass().remove("filter-active");

        filterAll.getStyleClass().add("filter-inactive");
        filterWWIISites.getStyleClass().add("filter-inactive");
        filterReligious.getStyleClass().add("filter-inactive");
        filterNature.getStyleClass().add("filter-inactive");
        filterMonuments.getStyleClass().add("filter-inactive");
    }
}