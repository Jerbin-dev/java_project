package moviematchmaker;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/moviematchmaker";
    private static final String USER = "postgres";
    private static final String PASSWORD = "jerika647"; // Change to your PostgreSQL password
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found");
        }
    }
    
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create users table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                "user_id SERIAL PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(100) NOT NULL)");
            
            // Create movies table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS movies (" +
                "movie_id SERIAL PRIMARY KEY, " +
                "title VARCHAR(100) NOT NULL, " +
                "genre VARCHAR(50), " +
                "mood VARCHAR(50), " +
                "rating DECIMAL(3,1), " +
                "description TEXT)");
            
            // Create watchlist table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS watchlist (" +
                "watchlist_id SERIAL PRIMARY KEY, " +
                "user_id INTEGER REFERENCES users(user_id), " +
                "movie_id INTEGER REFERENCES movies(movie_id), " +
                "UNIQUE(user_id, movie_id))");
            
            // Check if movies table is empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM movies");
            rs.next();
            if (rs.getInt(1) == 0) {
                // Insert sample movies
                stmt.executeUpdate("INSERT INTO movies (title, genre, mood, rating, description) VALUES " +
                    "('The Avengers', 'Action', 'Exciting', 8.0, 'Superhero team saves the world')," +
                    "('Toy Story', 'Animation', 'Happy', 8.3, 'Toys come to life adventures')," +
                    "('Inception', 'Thriller', 'Mind-bending', 8.8, 'Dream within a dream concept')," +
                    "('The Dark Knight', 'Action', 'Intense', 9.0, 'Batman battles the Joker')," +
                    "('Forrest Gump', 'Drama', 'Inspiring', 8.8, 'Life story of Forrest Gump')," +
                    "('La La Land', 'Musical', 'Romantic', 8.1, 'Musical romance in Los Angeles')," +
                    "('The Lion King', 'Animation', 'Emotional', 8.5, 'Lion cubs journey to kingship')");
                
                System.out.println("Sample movies inserted successfully!");
            }
            
            System.out.println("Database initialized successfully!");
            
        } catch (SQLException e) {
            System.out.println("Database initialization error: " + e.getMessage());
        }
    }
}