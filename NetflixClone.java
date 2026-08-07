import java.util.*;
import java.util.stream.Collectors;

/**
 * Netflix Clone - Console Application
 *
 * A Java-based mini Netflix application demonstrating:
 * - OOP
 * - ArrayList / HashMap / HashSet
 * - Search and filtering
 * - Watchlist management
 * - User profiles
 * - Continue watching
 * - Personalized recommendations
 * - Rating system
 * - Java Streams and Comparator
 *
 * Run:
 *   javac src/NetflixClone.java
 *   java -cp src NetflixClone
 */
public class NetflixClone {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Integer, Movie> catalog = new LinkedHashMap<>();
    private static final Map<String, User> users = new HashMap<>();

    public static void main(String[] args) {
        loadCatalog();
        loadDemoUser();

        System.out.println("======================================");
        System.out.println("          NETFLIX JAVA CLONE          ");
        System.out.println("======================================");

        User currentUser = login();
        if (currentUser == null) {
            System.out.println("Goodbye!");
            return;
        }

        runApplication(currentUser);
    }

    // -------------------- APPLICATION --------------------

    private static void runApplication(User user) {
        boolean running = true;

        while (running) {
            printMenu(user);
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> browseMovies();
                case 2 -> searchMovies();
                case 3 -> filterByGenre();
                case 4 -> showTrending();
                case 5 -> showRecommendations(user);
                case 6 -> showWatchlist(user);
                case 7 -> addToWatchlist(user);
                case 8 -> removeFromWatchlist(user);
                case 9 -> watchMovie(user);
                case 10 -> showContinueWatching(user);
                case 11 -> rateMovie(user);
                case 12 -> showProfile(user);
                case 0 -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("\nThank you for using Netflix Java Clone!");
    }

    private static void printMenu(User user) {
        System.out.println("\n--------------------------------------");
        System.out.println("Welcome, " + user.getName() + "!");
        System.out.println("--------------------------------------");
        System.out.println("1. Browse Movies");
        System.out.println("2. Search Movies");
        System.out.println("3. Browse by Genre");
        System.out.println("4. Trending Movies");
        System.out.println("5. Recommended for You");
        System.out.println("6. My Watchlist");
        System.out.println("7. Add to Watchlist");
        System.out.println("8. Remove from Watchlist");
        System.out.println("9. Watch Movie");
        System.out.println("10. Continue Watching");
        System.out.println("11. Rate Movie");
        System.out.println("12. My Profile");
        System.out.println("0. Exit");
    }

    // -------------------- LOGIN --------------------

    private static User login() {
        System.out.println("\nDemo login:");
        System.out.println("Username: demo");
        System.out.println("Password: demo123");

        String username = readText("\nEnter username: ");
        String password = readText("Enter password: ");

        User user = users.get(username);

        if (user != null && user.getPassword().equals(password)) {
            System.out.println("\nLogin successful.");
            return user;
        }

        System.out.println("Invalid username or password.");
        return null;
    }

    // -------------------- CATALOG --------------------

    private static void loadCatalog() {
        addMovie(new Movie(1, "Inception", "Sci-Fi", 2010, 8.8, 148));
        addMovie(new Movie(2, "Interstellar", "Sci-Fi", 2014, 8.7, 169));
        addMovie(new Movie(3, "The Dark Knight", "Action", 2008, 9.0, 152));
        addMovie(new Movie(4, "The Matrix", "Sci-Fi", 1999, 8.7, 136));
        addMovie(new Movie(5, "The Shawshank Redemption", "Drama", 1994, 9.3, 142));
        addMovie(new Movie(6, "The Social Network", "Drama", 2010, 7.8, 120));
        addMovie(new Movie(7, "Avengers: Endgame", "Action", 2019, 8.4, 181));
        addMovie(new Movie(8, "Spider-Man: No Way Home", "Action", 2021, 8.2, 148));
        addMovie(new Movie(9, "Toy Story", "Animation", 1995, 8.3, 81));
        addMovie(new Movie(10, "Coco", "Animation", 2017, 8.4, 105));
        addMovie(new Movie(11, "The Conjuring", "Horror", 2013, 7.5, 112));
        addMovie(new Movie(12, "A Quiet Place", "Horror", 2018, 7.5, 90));
        addMovie(new Movie(13, "La La Land", "Romance", 2016, 8.0, 128));
        addMovie(new Movie(14, "The Notebook", "Romance", 2004, 7.8, 123));
        addMovie(new Movie(15, "Top Gun: Maverick", "Action", 2022, 8.2, 130));
    }

    private static void addMovie(Movie movie) {
        catalog.put(movie.getId(), movie);
    }

    private static void loadDemoUser() {
        User demo = new User("demo", "demo123", "Mio");
        demo.addFavoriteGenre("Sci-Fi");
        demo.addFavoriteGenre("Action");
        demo.addToWatchlist(2);
        demo.addToWatchlist(15);
        demo.updateProgress(1, 62);
        users.put(demo.getUsername(), demo);
    }

    // -------------------- BROWSE --------------------

    private static void browseMovies() {
        System.out.println("\n========== MOVIE CATALOG ==========");

        catalog.values().stream()
                .sorted(Comparator.comparing(Movie::getTitle))
                .forEach(NetflixClone::printMovie);
    }

    private static void searchMovies() {
        String keyword = readText("\nEnter movie title or keyword: ").toLowerCase();

        List<Movie> results = catalog.values().stream()
                .filter(movie -> movie.getTitle().toLowerCase().contains(keyword)
                        || movie.getGenre().toLowerCase().contains(keyword))
                .collect(Collectors.toList());

        printResults(results, "SEARCH RESULTS");
    }

    private static void filterByGenre() {
        Set<String> genres = catalog.values().stream()
                .map(Movie::getGenre)
                .collect(Collectors.toCollection(TreeSet::new));

        System.out.println("\nAvailable genres: " + String.join(", ", genres));
        String genre = readText("Enter genre: ");

        List<Movie> results = catalog.values().stream()
                .filter(movie -> movie.getGenre().equalsIgnoreCase(genre))
                .collect(Collectors.toList());

        printResults(results, "GENRE RESULTS");
    }

    private static void showTrending() {
        List<Movie> results = catalog.values().stream()
                .sorted(Comparator.comparingDouble(Movie::getRating).reversed())
                .limit(7)
                .collect(Collectors.toList());

        printResults(results, "TRENDING MOVIES");
    }

    // -------------------- RECOMMENDATIONS --------------------

    private static void showRecommendations(User user) {
        List<Movie> recommendations = catalog.values().stream()
                .filter(movie -> user.getFavoriteGenres().contains(movie.getGenre()))
                .filter(movie -> !user.getWatchlist().contains(movie.getId()))
                .sorted(Comparator.comparingDouble(Movie::getRating).reversed())
                .limit(5)
                .collect(Collectors.toList());

        if (recommendations.isEmpty()) {
            recommendations = catalog.values().stream()
                    .sorted(Comparator.comparingDouble(Movie::getRating).reversed())
                    .limit(5)
                    .collect(Collectors.toList());
        }

        printResults(recommendations, "RECOMMENDED FOR YOU");
    }

    // -------------------- WATCHLIST --------------------

    private static void showWatchlist(User user) {
        List<Movie> watchlist = user.getWatchlist().stream()
                .map(catalog::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        printResults(watchlist, "MY WATCHLIST");
    }

    private static void addToWatchlist(User user) {
        int id = readInt("\nEnter movie ID to add: ");

        if (!catalog.containsKey(id)) {
            System.out.println("Movie not found.");
            return;
        }

        if (user.getWatchlist().add(id)) {
            System.out.println(catalog.get(id).getTitle() + " added to your watchlist.");
        } else {
            System.out.println("Movie is already in your watchlist.");
        }
    }

    private static void removeFromWatchlist(User user) {
        int id = readInt("\nEnter movie ID to remove: ");

        if (user.getWatchlist().remove(id)) {
            System.out.println("Movie removed from your watchlist.");
        } else {
            System.out.println("Movie was not found in your watchlist.");
        }
    }

    // -------------------- WATCHING --------------------

    private static void watchMovie(User user) {
        int id = readInt("\nEnter movie ID to watch: ");
        Movie movie = catalog.get(id);

        if (movie == null) {
            System.out.println("Movie not found.");
            return;
        }

        int currentProgress = user.getProgress().getOrDefault(id, 0);

        System.out.println("\nNow playing: " + movie.getTitle());
        System.out.println("Genre: " + movie.getGenre());
        System.out.println("Duration: " + movie.getDuration() + " minutes");
        System.out.println("Current progress: " + currentProgress + "%");

        int progress = readInt("Enter new watch progress (0-100): ");

        if (progress < 0 || progress > 100) {
            System.out.println("Progress must be between 0 and 100.");
            return;
        }

        user.updateProgress(id, progress);

        if (progress == 100) {
            user.addFavoriteGenre(movie.getGenre());
            System.out.println("Movie completed! Your recommendations have been updated.");
        } else {
            System.out.println("Progress saved at " + progress + "%.");
        }
    }

    private static void showContinueWatching(User user) {
        System.out.println("\n========== CONTINUE WATCHING ==========");

        boolean found = false;

        for (Map.Entry<Integer, Integer> entry : user.getProgress().entrySet()) {
            int progress = entry.getValue();

            if (progress > 0 && progress < 100) {
                Movie movie = catalog.get(entry.getKey());

                if (movie != null) {
                    System.out.printf("%d. %-30s %d%%%n",
                            movie.getId(), movie.getTitle(), progress);
                    found = true;
                }
            }
        }

        if (!found) {
            System.out.println("No movies to continue watching.");
        }
    }

    // -------------------- RATING --------------------

    private static void rateMovie(User user) {
        int id = readInt("\nEnter movie ID to rate: ");
        Movie movie = catalog.get(id);

        if (movie == null) {
            System.out.println("Movie not found.");
            return;
        }

        double rating = readDouble("Enter your rating (1-10): ");

        if (rating < 1 || rating > 10) {
            System.out.println("Rating must be between 1 and 10.");
            return;
        }

        user.rateMovie(id, rating);
        user.addFavoriteGenre(movie.getGenre());

        System.out.println("Your rating for \"" + movie.getTitle() + "\" has been saved.");
    }

    // -------------------- PROFILE --------------------

    private static void showProfile(User user) {
        System.out.println("\n========== MY PROFILE ==========");
        System.out.println("Name       : " + user.getName());
        System.out.println("Username   : " + user.getUsername());
        System.out.println("Watchlist  : " + user.getWatchlist().size() + " movies");
        System.out.println("Preferences: " + user.getFavoriteGenres());

        if (user.getRatings().isEmpty()) {
            System.out.println("Ratings    : No ratings yet");
        } else {
            System.out.println("Ratings    : " + user.getRatings().size() + " movies rated");
        }
    }

    // -------------------- HELPERS --------------------

    private static void printResults(List<Movie> movies, String heading) {
        System.out.println("\n========== " + heading + " ==========");

        if (movies.isEmpty()) {
            System.out.println("No movies found.");
            return;
        }

        movies.forEach(NetflixClone::printMovie);
    }

    private static void printMovie(Movie movie) {
        System.out.printf(
                "%-3d | %-30s | %-10s | %d | %.1f/10 | %d min%n",
                movie.getId(),
                movie.getTitle(),
                movie.getGenre(),
                movie.getYear(),
                movie.getRating(),
                movie.getDuration()
        );
    }

    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // -------------------- MOVIE CLASS --------------------

    static class Movie {
        private final int id;
        private final String title;
        private final String genre;
        private final int year;
        private final double rating;
        private final int duration;

        public Movie(int id, String title, String genre, int year,
                     double rating, int duration) {
            this.id = id;
            this.title = title;
            this.genre = genre;
            this.year = year;
            this.rating = rating;
            this.duration = duration;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getGenre() {
            return genre;
        }

        public int getYear() {
            return year;
        }

        public double getRating() {
            return rating;
        }

        public int getDuration() {
            return duration;
        }
    }

    // -------------------- USER CLASS --------------------

    static class User {
        private final String username;
        private final String password;
        private final String name;

        private final Set<Integer> watchlist = new LinkedHashSet<>();
        private final Map<Integer, Integer> progress = new LinkedHashMap<>();
        private final Map<Integer, Double> ratings = new LinkedHashMap<>();
        private final Set<String> favoriteGenres = new LinkedHashSet<>();

        public User(String username, String password, String name) {
            this.username = username;
            this.password = password;
            this.name = name;
        }

        public String getUsername() {
            return username;
        }

        public String getPassword() {
            return password;
        }

        public String getName() {
            return name;
        }

        public Set<Integer> getWatchlist() {
            return watchlist;
        }

        public Map<Integer, Integer> getProgress() {
            return progress;
        }

        public Map<Integer, Double> getRatings() {
            return ratings;
        }

        public Set<String> getFavoriteGenres() {
            return favoriteGenres;
        }

        public void addToWatchlist(int movieId) {
            watchlist.add(movieId);
        }

        public void updateProgress(int movieId, int percentage) {
            progress.put(movieId, percentage);
        }

        public void rateMovie(int movieId, double rating) {
            ratings.put(movieId, rating);
        }

        public void addFavoriteGenre(String genre) {
            favoriteGenres.add(genre);
        }
    }
}
