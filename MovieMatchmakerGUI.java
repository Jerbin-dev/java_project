package moviematchmaker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MovieMatchmakerGUI extends JFrame {
    private User currentUser;
    private UserDAO userDAO;
    private MovieDAO movieDAO;
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private DefaultListModel<Movie> movieListModel;
    private JList<Movie> movieList;
    
    public MovieMatchmakerGUI() {
        userDAO = new UserDAO();
        movieDAO = new MovieDAO();
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("Movie Matchmaker - Personal Cinema Assistant");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create screens
        mainPanel.add(createLoginScreen(), "LOGIN");
        mainPanel.add(createRegisterScreen(), "REGISTER");
        mainPanel.add(createMainScreen(), "MAIN");
        
        add(mainPanel);
        showLoginScreen();
    }
    
    private JPanel createLoginScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleLabel = new JLabel("Movie Matchmaker", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 5, 10));
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        
        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 100, 200));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            
            currentUser = userDAO.loginUser(username, password);
            if (currentUser != null) {
                JOptionPane.showMessageDialog(this, "Welcome " + username + "!");
                cardLayout.show(mainPanel, "MAIN");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }
        });
        
        JButton registerButton = new JButton("Create New Account");
        registerButton.addActionListener(e -> cardLayout.show(mainPanel, "REGISTER"));
        
        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        gbc.gridy = 1;
        panel.add(formPanel, gbc);
        
        gbc.gridy = 2;
        panel.add(loginButton, gbc);
        
        gbc.gridy = 3;
        panel.add(registerButton, gbc);
        
        return panel;
    }
    
    private JPanel createRegisterScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleLabel = new JLabel("Create Account", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 100, 200));
        
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 5, 10));
        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        
        formPanel.add(new JLabel("Username:"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        
        JButton registerButton = new JButton("Register");
        registerButton.setBackground(new Color(0, 100, 200));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            
            if (userDAO.usernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }
            
            if (userDAO.registerUser(username, password)) {
                JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
                cardLayout.show(mainPanel, "LOGIN");
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed!");
            }
        });
        
        JButton backButton = new JButton("Back to Login");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));
        
        // Layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        gbc.gridy = 1;
        panel.add(formPanel, gbc);
        
        gbc.gridy = 2;
        panel.add(registerButton, gbc);
        
        gbc.gridy = 3;
        panel.add(backButton, gbc);
        
        return panel;
    }
    
    private JPanel createMainScreen() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(0, 100, 200));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel welcomeLabel = new JLabel("Movie Matchmaker - Find Your Perfect Movie!");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.RED);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> {
            currentUser = null;
            cardLayout.show(mainPanel, "LOGIN");
        });
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);
        
        // Main content
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Movie list
        movieListModel = new DefaultListModel<>();
        movieList = new JList<>(movieListModel);
        movieList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(movieList);
        
        // Movie details area
        JTextArea detailsArea = new JTextArea(5, 30);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        JScrollPane detailsScrollPane = new JScrollPane(detailsArea);
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder("Movie Details"));
        
        // Add selection listener to show details
        movieList.addListSelectionListener(e -> {
            Movie selected = movieList.getSelectedValue();
            if (selected != null) {
                detailsArea.setText("Title: " + selected.getTitle() + "\n\n" +
                                  "Genre: " + selected.getGenre() + "\n\n" +
                                  "Mood: " + selected.getMood() + "\n\n" +
                                  "Rating: ⭐" + selected.getRating() + "/10\n\n" +
                                  "Description: " + selected.getDescription());
            }
        });
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton allMoviesBtn = new JButton("All Movies");
        allMoviesBtn.setBackground(new Color(0, 150, 0));
        allMoviesBtn.setForeground(Color.WHITE);
        allMoviesBtn.addActionListener(e -> loadAllMovies());
        
        JButton moodBtn = new JButton("By Mood");
        moodBtn.setBackground(new Color(200, 100, 0));
        moodBtn.setForeground(Color.WHITE);
        moodBtn.addActionListener(e -> showMoodSelection());
        
        JButton watchlistBtn = new JButton("My Watchlist");
        watchlistBtn.setBackground(new Color(150, 0, 150));
        watchlistBtn.setForeground(Color.WHITE);
        watchlistBtn.addActionListener(e -> showWatchlist());
        
        JButton addWatchlistBtn = new JButton("Add to Watchlist");
        addWatchlistBtn.setBackground(new Color(0, 100, 200));
        addWatchlistBtn.setForeground(Color.WHITE);
        addWatchlistBtn.addActionListener(e -> addToWatchlist());
        
        buttonPanel.add(allMoviesBtn);
        buttonPanel.add(moodBtn);
        buttonPanel.add(watchlistBtn);
        buttonPanel.add(addWatchlistBtn);
        
        // Layout main content
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(new JLabel("Movies:"), BorderLayout.NORTH);
        listPanel.add(listScrollPane, BorderLayout.CENTER);
        listPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, listPanel, detailsScrollPane);
        splitPane.setDividerLocation(250);
        
        contentPanel.add(splitPane, BorderLayout.CENTER);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        // Load movies initially
        loadAllMovies();
        
        return panel;
    }
    
    private void loadAllMovies() {
        movieListModel.clear();
        List<Movie> movies = movieDAO.getAllMovies();
        for (Movie movie : movies) {
            movieListModel.addElement(movie);
        }
    }
    
    private void showMoodSelection() {
        String[] moods = {"Exciting", "Happy", "Mind-bending", "Intense", "Inspiring", "Romantic", "Emotional"};
        String selectedMood = (String) JOptionPane.showInputDialog(
            this, "Select your mood:", "Mood Selection",
            JOptionPane.QUESTION_MESSAGE, null, moods, moods[0]);
        
        if (selectedMood != null) {
            movieListModel.clear();
            List<Movie> movies = movieDAO.getMoviesByMood(selectedMood);
            for (Movie movie : movies) {
                movieListModel.addElement(movie);
            }
            if (movies.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No movies found for mood: " + selectedMood);
            }
        }
    }
    
    private void showWatchlist() {
        if (currentUser != null) {
            movieListModel.clear();
            List<Movie> watchlist = movieDAO.getWatchlist(currentUser.getUserId());
            for (Movie movie : watchlist) {
                movieListModel.addElement(movie);
            }
            if (watchlist.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your watchlist is empty!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please login first!");
        }
    }
    
    private void addToWatchlist() {
        Movie selectedMovie = movieList.getSelectedValue();
        if (selectedMovie != null && currentUser != null) {
            if (movieDAO.addToWatchlist(currentUser.getUserId(), selectedMovie.getMovieId())) {
                JOptionPane.showMessageDialog(this, "Added '" + selectedMovie.getTitle() + "' to watchlist!");
            } else {
                JOptionPane.showMessageDialog(this, "Movie already in watchlist!");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a movie and make sure you're logged in!");
        }
    }
    
    private void showLoginScreen() {
        cardLayout.show(mainPanel, "LOGIN");
    }
    
    public static void main(String[] args) {
        // Initialize database first
        DatabaseConnection.initializeDatabase();
        
        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new MovieMatchmakerGUI().setVisible(true);
        });
    }
}
