package moviematchmaker;

public class Movie {
    private int movieId;
    private String title;
    private String genre;
    private String mood;
    private double rating;
    private String description;
    
    public Movie() {}
    
    public Movie(int movieId, String title, String genre, String mood, double rating, String description) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.mood = mood;
        this.rating = rating;
        this.description = description;
    }
    
    // Getters
    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getMood() { return mood; }
    public double getRating() { return rating; }
    public String getDescription() { return description; }
    
    @Override
    public String toString() {
        return title + " (" + genre + ") - ⭐" + rating;
    }
}