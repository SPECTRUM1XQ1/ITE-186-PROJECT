import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseHelper {

    // Path to your database file
    private static final String DB_PATH =
        "src/database/polaris.db";

    private static final String DB_URL =
        "jdbc:sqlite:" + DB_PATH;

    private Connection connection;

    // =====================================================
    // connect() — opens connection to polaris.db
    // =====================================================
    public void connect() {
    try {
        // polaris.db already exists so just connect directly
        connection = DriverManager.getConnection(DB_URL);
        System.out.println("✅ Connected: " + DB_PATH);

    } catch (Exception e) {
        System.out.println("❌ Failed: " + e.getMessage());
        e.printStackTrace();
    }
}

    // =====================================================
    // disconnect() — closes the connection
    // =====================================================
    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Disconnected.");
            }
        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    /*======================================================
    Create tables
    ======================================================*/ 
    public void createTables() {
        try {
            Statement stmt = connection.createStatement();

            // Food Places table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS food_places (" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name        TEXT NOT NULL," +
                "category    TEXT NOT NULL," +
                "location    TEXT NOT NULL," +
                "specialty   TEXT NOT NULL," +
                "hours       TEXT NOT NULL," +
                "price_range TEXT NOT NULL)"
            );

            // Landmarks table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS landmarks (" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name        TEXT NOT NULL," +
                "category    TEXT NOT NULL," +
                "location    TEXT NOT NULL," +
                "description TEXT NOT NULL," +
                "history     TEXT NOT NULL)"
            );

            // Routes table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS routes (" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "type        TEXT NOT NULL," +
                "destination TEXT NOT NULL," +
                "path_in     TEXT NOT NULL," +
                "path_out    TEXT NOT NULL," +
                "terminal    TEXT NOT NULL," +
                "fare        TEXT NOT NULL," +
                "hours       TEXT NOT NULL," +
                "landmarks   TEXT," +
                "is_twoway   INTEGER DEFAULT 1)"
            );

            // Festival Events table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS festival_events (" +
                "id           INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name         TEXT NOT NULL," +
                "date         TEXT NOT NULL," +
                "location     TEXT NOT NULL," +
                "description  TEXT NOT NULL," +
                "time         TEXT NOT NULL," +
                "is_highlight INTEGER DEFAULT 0)"
            );

            System.out.println("✅ Tables created.");
            stmt.close();

        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    // =====================================================
    // insertSampleData() — inserts real Dagupan data
    // INSERT OR IGNORE = skip if row already exists
    // =====================================================
    public void insertSampleData() {
        try {
            Statement stmt = connection.createStatement();

            // FOOD PLACES
            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(1,'Bonuan Gueset Fish Market','Public Market'," +
                "'Catacdang St, Bonuan Gueset'," +
                "'Fresh/Raw Bangus','5:00 AM - 12:00 NN','Budget')");

            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(2,'Billabong Restaurant','Casual Dining'," +
                "'Arellano St, Dagupan City'," +
                "'Grilled Bangus, Sinigang','10:00 AM - 10:00 PM','Moderate')");

            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(3,'Bonuan Blue Beach Restaurant','Casual Dining'," +
                "'Tondaligan, Bonuan Gueset'," +
                "'Bonuan Bangus, Seafood','8:00 AM - 9:00 PM','Moderate')");

            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(4,'Puro Pinoy Restaurant','Casual Dining'," +
                "'Perez Blvd, Dagupan City'," +
                "'Bangus Sisig, Kare-kare','10:00 AM - 10:00 PM','Moderate')");

            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(5,'Dagupan Public Market','Public Market'," +
                "'AB Fernandez Ave, Dagupan'," +
                "'Fresh Seafood, Vegetables','4:00 AM - 6:00 PM','Budget')");

            stmt.execute("INSERT OR IGNORE INTO food_places " +
                "(id,name,category,location,specialty,hours,price_range) VALUES " +
                "(6,'Isdaan Floating Restaurant','Fine Dining'," +
                "'Pantal, Dagupan City'," +
                "'Live Seafood, Bangus','11:00 AM - 10:00 PM','Fine Dining')");

            // LANDMARKS
            stmt.execute("INSERT OR IGNORE INTO landmarks " +
                "(id,name,category,location,description,history) VALUES " +
                "(1,'Tondaligan Blue Beach','Nature'," +
                "'Bonuan Gueset, Dagupan'," +
                "'Famous for its long coastline and clear blue waters.'," +
                "'Significant as part of the Lingayen Gulf Landing during WWII.')");

            stmt.execute("INSERT OR IGNORE INTO landmarks " +
                "(id,name,category,location,description,history) VALUES " +
                "(2,'St. John the Evangelist Cathedral','Religious'," +
                "'Poblacion Oeste, Dagupan'," +
                "'Central landmark of faith with long-standing history.'," +
                "'Built in 18th century, rebuilt after 1990 earthquake.')");

            stmt.execute("INSERT OR IGNORE INTO landmarks " +
                "(id,name,category,location,description,history) VALUES " +
                "(3,'MacArthur Landing Monument','WWII Sites'," +
                "'Lingayen Gulf, Dagupan'," +
                "'Marks the historic liberation landing of General MacArthur.'," +
                "'Landing occurred on January 9, 1945 during WWII.')");

            stmt.execute("INSERT OR IGNORE INTO landmarks " +
                "(id,name,category,location,description,history) VALUES " +
                "(4,'Dagupan City Hall','Monuments'," +
                "'AB Fernandez Ave, Dagupan'," +
                "'Seat of local government, symbol of civic pride.'," +
                "'Dagupan chartered as a city on June 20, 1947.')");

            // ROUTES
            stmt.execute("INSERT OR IGNORE INTO routes " +
                "(id,type,destination,path_in,path_out," +
                "terminal,fare,hours,landmarks,is_twoway) VALUES " +
                "(1,'Jeepney','Bonuan Tondaligan'," +
                "'Del Pilar,Perez Blvd,AB Fernandez,Bonuan,Tondaligan'," +
                "'Tondaligan,Bonuan,AB Fernandez,Perez Blvd,Del Pilar'," +
                "'M.H. Del Pilar St (Near Mercury Drug)'," +
                "'Min. P13.00','5:00 AM - 8:00 PM'," +
                "'Tondaligan Beach,MacArthur Monument',1)");

            stmt.execute("INSERT OR IGNORE INTO routes " +
                "(id,type,destination,path_in,path_out," +
                "terminal,fare,hours,landmarks,is_twoway) VALUES " +
                "(2,'Jeepney','Pantal District'," +
                "'Arellano St,Perez Blvd,Pantal River Area'," +
                "'Pantal,Perez Blvd,Arellano St'," +
                "'Arellano St Public Market'," +
                "'Min. P13.00','5:30 AM - 7:00 PM'," +
                "'Pantal River,Fish Market',1)");

            stmt.execute("INSERT OR IGNORE INTO routes " +
                "(id,type,destination,path_in,path_out," +
                "terminal,fare,hours,landmarks,is_twoway) VALUES " +
                "(3,'Tricycle','Lucao District'," +
                "'City Hall,Malued,Lucao Barangay'," +
                "'Lucao,Malued,City Hall'," +
                "'City Hall Area'," +
                "'Min. P10.00','6:00 AM - 9:00 PM'," +
                "'City Hall,Lucao Church',1)");

            stmt.execute("INSERT OR IGNORE INTO routes " +
                "(id,type,destination,path_in,path_out," +
                "terminal,fare,hours,landmarks,is_twoway) VALUES " +
                "(4,'Tricycle','Bonuan Binloc'," +
                "'Perez Blvd,Bonuan Boquig,Bonuan Binloc'," +
                "'Bonuan Binloc,Bonuan Boquig,Perez Blvd'," +
                "'Perez Blvd Tricycle Stand'," +
                "'Min. P10.00','5:00 AM - 10:00 PM'," +
                "'Bonuan Church,Bonuan Fish Market',1)");

            // FESTIVAL EVENTS
            stmt.execute("INSERT OR IGNORE INTO festival_events " +
                "(id,name,date,location,description,time,is_highlight) VALUES " +
                "(1,'Festival Opening Ceremony','April 10'," +
                "'Dagupan City Hall Grounds'," +
                "'Official launch with city officials and cultural performances.'," +
                "'8:00 AM - 12:00 NN',0)");

            stmt.execute("INSERT OR IGNORE INTO festival_events " +
                "(id,name,date,location,description,time,is_highlight) VALUES " +
                "(2,'Grand Opening Parade','April 15'," +
                "'AB Fernandez Ave, Downtown Dagupan'," +
                "'Parade with local floats, street dancers, and drum and lyre corps.'," +
                "'7:00 AM - 10:00 AM',0)");

            stmt.execute("INSERT OR IGNORE INTO festival_events " +
                "(id,name,date,location,description,time,is_highlight) VALUES " +
                "(3,'Bangus Cooking Competition','April 20'," +
                "'Dagupan City Coliseum'," +
                "'Chefs compete to create the most creative Bangus dish.'," +
                "'9:00 AM - 3:00 PM',0)");

            stmt.execute("INSERT OR IGNORE INTO festival_events " +
                "(id,name,date,location,description,time,is_highlight) VALUES " +
                "(4,'Kalutan ed Dalan','April 30'," +
                "'Judge Jose de Venecia Sr. Expressway'," +
                "'World famous street grilling — thousands simultaneously grill Bonuan Bangus.'," +
                "'6:00 AM - 12:00 NN',1)");

            stmt.execute("INSERT OR IGNORE INTO festival_events " +
                "(id,name,date,location,description,time,is_highlight) VALUES " +
                "(5,'Closing Ceremony and Fireworks','May 5'," +
                "'Tondaligan Blue Beach'," +
                "'Grand closing with live performances and fireworks over Lingayen Gulf.'," +
                "'6:00 PM - 10:00 PM',0)");

            System.out.println("✅ Data inserted.");
            stmt.close();

        } catch (Exception e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    // =====================================================
    // query() — runs SELECT and returns results
    // Used by controllers to get data
    // =====================================================
    public ResultSet query(String sql) {
        try {
            Statement stmt = connection.createStatement();
            return stmt.executeQuery(sql);
        } catch (Exception e) {
            System.out.println("❌ Query failed: " + e.getMessage());
            return null;
        }
    }

    // =====================================================
    // getConnection() — returns connection object
    // =====================================================
    public Connection getConnection() {
        return connection;
    }
}