import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.File;
import java.sql.ResultSet;

public class homeController {

    /*=======================================================
      Connects Java variables to home.fxml sidebar buttons,
      search field, and stat count labels
    =======================================================*/
    @FXML private Button    btnHome;
    @FXML private Button    btnFood;
    @FXML private Button    btnHeritage;
    @FXML private Button    btnTransport;
    @FXML private Button    btnFestival;
    @FXML private TextField heroSearch;
    @FXML private Label     statRestaurants;
    @FXML private Label     statLandmarks;
    @FXML private Label     statRoutes;
    @FXML private Label     statEvents;
    @FXML private Label     countRestaurant;
    @FXML private Label     countLandmark;
    @FXML private Label     countRoutes;
    @FXML private Label     countEvents;

    /*=======================================================
      Opens and queries polaris.db
    =======================================================*/
    private DatabaseHelper db = new DatabaseHelper();

    /*=======================================================
      Runs automatically when the Home screen opens and
      loads the real stat counts from the database
    =======================================================*/
    @FXML
    public void initialize() {
        loadStats();
        try {
            db.connect();
            ResultSet resultSetCountRestaurant = db.query("SELECT COUNT(*) FROM food_places;");
            ResultSet resultSetCountLanmarks = db.query("SELECT COUNT(*) FROM landmarks;");
            ResultSet resultSetCountRoute = db.query("SELECT COUNT(*) FROM routes;");
            ResultSet resultSetCountEvents = db.query("SELECT COUNT(*) FROM festival_events;");
            
            // ------Restaurant Count ------
            if (resultSetCountRestaurant.next()) {
                int count = resultSetCountRestaurant.getInt(1);
                String stringCount = String.valueOf(count);
                countRestaurant.setText(stringCount + "+");
                System.out.println("The Count of Restuarant: " + count);
            }
            
            // ------Landmark Count ------
            if (resultSetCountLanmarks.next()) {
                int count = resultSetCountLanmarks.getInt(1);
                String stringCount = String.valueOf(count);
                countLandmark.setText(stringCount + "+");
                System.out.println("The Landmarks Count: " + count);
            }
            
            // ------Route Count ------
            if (resultSetCountRoute.next()) {
                int count = resultSetCountRoute.getInt(1);
                String stringCount = String.valueOf(count);
                countRoutes.setText(stringCount + "+");
                System.out.println("The Route Count: " + count);
                
            }
            
            // ------Event Count ------
            if (resultSetCountEvents.next()) {
                int count = resultSetCountEvents.getInt(1);
                String stringCount = String.valueOf(count);
                countEvents.setText(stringCount + "+");
                System.out.println("The Events Count: " + count);
                
            }
            db.disconnect();
        } catch (Exception e) {
            System.out.println(e.getStackTrace());
        }
    }



    /*=======================================================
      Queries each database table for its row count and
      updates the four stat labels on the home screen
    =======================================================*/
    private void loadStats() {
        try {
            db.connect();

            ResultSet resultSetFoodPlaces = db.query(
                "SELECT COUNT(*) AS total FROM food_places"
            );
            if (resultSetFoodPlaces.next()) {
                statRestaurants.setText(resultSetFoodPlaces.getInt("total") + "+");
            }

            ResultSet resultSetLandmark = db.query(
                "SELECT COUNT(*) AS total FROM landmarks"
            );
            if (resultSetLandmark.next()) {
                statLandmarks.setText(resultSetLandmark.getInt("total") + "+");
            }

            ResultSet resultSetRoute = db.query(
                "SELECT COUNT(*) AS total FROM routes"
            );
            if (resultSetRoute.next()) {
                statRoutes.setText(resultSetRoute.getInt("total") + "+");
            }

            ResultSet resultSetFestivalEvent = db.query(
                "SELECT COUNT(*) AS total FROM festival_events"
            );
            if (resultSetFestivalEvent.next()) {
                statEvents.setText(resultSetFestivalEvent.getInt("total") + "+");
            }

            db.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Stats error: " + e.getMessage());
        }
    }

    /*=======================================================
      Searches all 4 tables for the query text, counts
      matches in each table, then navigates directly to
      the feature screen that has the most matches.
      If no matches found anywhere, prints a message.
    =======================================================*/
    @FXML
    public void handleSearch() {
        String query = heroSearch.getText().trim();

        if (query.isEmpty()) {
            System.out.println("Search box is empty.");
            return;
        }

        if (query.length() > 0 && query.length() < 2) {
            System.out.println("Search query is too short.");
            return; 
        }

        System.out.println("Searching for: " + query);

        try {
            db.connect();

            /*-----------------------------------------------
              Count matches in food_places table
              Searches name, location, and specialty columns
            -----------------------------------------------*/
            ResultSet resultSetFoodPlaces = db.query(
                "SELECT COUNT(*) AS total FROM food_places WHERE " +
                "name LIKE '%" + query + "%' OR " +
                "location LIKE '%" + query + "%' OR " +
                "specialty LIKE '%" + query + "%'"
            );
            int foodCount = resultSetFoodPlaces.next() ? resultSetFoodPlaces.getInt("total") : 0;

            /*-----------------------------------------------
              Count matches in landmarks table
              Searches name, category, description, history
            -----------------------------------------------*/
            ResultSet resultSetLandmark = db.query(
                "SELECT COUNT(*) AS total FROM landmarks WHERE " +
                "name LIKE '%" + query + "%' OR " +
                "category LIKE '%" + query + "%' OR " +
                "description LIKE '%" + query + "%' OR " +
                "history LIKE '%" + query + "%'"
            );
            int heritageCount = resultSetLandmark.next() ? resultSetLandmark.getInt("total") : 0;

            /*-----------------------------------------------
              Count matches in routes table
              Searches destination, path_in, and terminal
            -----------------------------------------------*/
            ResultSet resultSetRoute = db.query(
                "SELECT COUNT(*) AS total FROM routes WHERE " +
                "destination LIKE '%" + query + "%' OR " +
                "path_in LIKE '%" + query + "%' OR " +
                "terminal LIKE '%" + query + "%'"
            );
            int transportCount = resultSetRoute.next() ? resultSetRoute.getInt("total") : 0;

            /*-----------------------------------------------
              Count matches in festival_events table
              Searches name, location, and description
            -----------------------------------------------*/
            ResultSet resultSetFestivalEvent = db.query(
                "SELECT COUNT(*) AS total FROM festival_events WHERE " +
                "name LIKE '%" + query + "%' OR " +
                "location LIKE '%" + query + "%' OR " +
                "description LIKE '%" + query + "%'"
            );
            int festivalCount = resultSetFestivalEvent.next() ? resultSetFestivalEvent.getInt("total") : 0;

            db.disconnect();

            /*-----------------------------------------------
              Print match counts to terminal for debugging
            -----------------------------------------------*/
            System.out.println("Food matches: "      + foodCount);
            System.out.println("Heritage matches: "  + heritageCount);
            System.out.println("Transport matches: " + transportCount);
            System.out.println("Festival matches: "  + festivalCount);

            /*-----------------------------------------------
              Find which table has the most matches and
              navigate directly to that feature screen.
              Ties are broken by the order checked below:
              Food → Heritage → Transport → Festival
            -----------------------------------------------*/
            int maxCount = Math.max(
                Math.max(foodCount, heritageCount),
                Math.max(transportCount, festivalCount)
            );

            if (maxCount == 0) {
                System.out.println("No results found for: " + query);
                return;
            }

            if (maxCount == foodCount) {
                loadScreenWithSearch(
                    "foodFinder.fxml", "Food Finder", query
                );
            } else if (maxCount == heritageCount) {
                loadScreenWithSearch(
                    "heritageView.fxml", "Heritage Viewer", query
                );
            } else if (maxCount == transportCount) {
                loadScreenWithSearch(
                    "transportGuide.fxml", "Transport Guide", query
                );
            } else {
                loadScreenWithSearch(
                    "festivalCalendar.fxml", "Festival Calendar", query
                );
            }

        } catch (Exception e) {
            System.out.println("❌ Search error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      Loads the target feature screen and passes the search
      query so the screen opens with results pre-filtered.
      Uses FXMLLoader to access the controller directly
      and call its search method with the query text.
    =======================================================*/
    private void loadScreenWithSearch(
        String fxmlFile, String title, String query) {
        try {
            File file = new File("src/fxml/" + fxmlFile);
            FXMLLoader loader = new FXMLLoader(file.toURI().toURL());
            Parent root = loader.load();

            Stage stage = (Stage) btnHome.getScene().getWindow();

            boolean wasMaximized = stage.isMaximized();
            double  currentWidth  = stage.getWidth();
            double  currentHeight = stage.getHeight();

            Scene scene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(scene);
            stage.setTitle("POLARIS | " + title);
            stage.setMaximized(wasMaximized);
            stage.show();

            /*-----------------------------------------------
              After the screen loads, inject the search query
              into the correct controller so cards are
              pre-filtered when the screen appears
            -----------------------------------------------*/
            Object controller = loader.getController();

            if (controller instanceof foodFinderController) {
                foodFinderController foodFinderSearch =
                    (foodFinderController) controller;
                foodFinderSearch.searchInput.setText(query);
                foodFinderSearch.handleSearch();

            } else if (controller instanceof heritageController) {
                heritageController heritageSearch =
                    (heritageController) controller;
                heritageSearch.searchInput.setText(query);
                heritageSearch.handleSearch();

            } else if (controller instanceof transController) {
                transController transportSearch =
                    (transController) controller;
                transportSearch.searchInput.setText(query);
                transportSearch.handleSearch();

            } else if (controller instanceof festivalController) {
                festivalController festivalSearch =
                    (festivalController) controller;
                // Festival has no search input but loads
                // the closest matching event tab
                System.out.println(
                    "Navigated to Festival for: " + query
                );
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /*=======================================================
      Navigates to the selected feature screen when a
      sidebar button or feature card is clicked
    =======================================================*/
    @FXML private void goHome()       { System.out.println("Already on Home."); }
    @FXML private void goFoodFinder() { loadScreen("foodFinder.fxml", "Food Finder"); }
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