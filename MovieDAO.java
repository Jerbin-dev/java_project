package moviematchmaker;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovieDAO {
    
    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies ORDER BY rating DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                movies.add(new Movie(
                    rs.getInt("movie_id"),
                    rs.getString("title"),
                    rs.getString("genre"),
                    rs.getString("mood"),
                    rs.getDouble("rating"),
                    rs.getString("description")
                ));
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting movies: " + e.getMessage());
        }
        
        return movies;
    }
    
    public List<Movie> getMoviesByMood(String mood) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE mood = ? ORDER BY rating DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, mood);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                movies.add(new Movie(
                    rs.getInt("movie_id"),
                    rs.getString("title"),
                    rs.getString("genre"),
                    rs.getString("mood"),
                    rs.getDouble("rating"),
                    rs.getString("description")
                ));
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting movies by mood: " + e.getMessage());
        }
        
        return movies;
    }
    
    public boolean addToWatchlist(int userId, int movieId) {
        String sql = "INSERT INTO watchlist (user_id, movie_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, movieId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.out.println("Error adding to watchlist: " + e.getMessage());
            return false;
        }
    }
    
    public List<Movie> getWatchlist(int userId) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT m.* FROM movies m JOIN watchlist w ON m.movie_id = w.movie_id WHERE w.user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                movies.add(new Movie(
                    rs.getInt("movie_id"),
                    rs.getString("title"),
                    rs.getString("genre"),
                    rs.getString("mood"),
                    rs.getDouble("rating"),
                    rs.getString("description")
                ));
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting watchlist: " + e.getMessage());
        }
        
        return movies;
    }
}