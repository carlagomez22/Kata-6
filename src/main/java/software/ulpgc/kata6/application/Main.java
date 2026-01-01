package software.ulpgc.kata6.application;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.kata6.architecture.Histogram;
import software.ulpgc.kata6.architecture.HistogramBuilder;
import software.ulpgc.kata6.architecture.Movie;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    public static File database = new File("movies.db");
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath())) {
            connection.setAutoCommit(false);
            importDatabaseIfRequiredWith(connection);
        }
        //Display.create().show(histogramOf(filter(moviesIn(connection))));

        Javalin app = Javalin.create();
        app.get("/movies/{year}", Main::moviesByYear);
        app.get("/movies/duration/{duration}", Main::moviesByDuration);

        app.start(8080);

    }

    private static void moviesByYear(@NotNull Context context) throws SQLException {
        String year = context.pathParam("year");

        if (toInt(year) < 1900 || toInt(year) > 2025) {
            context.status(400).json("Invalid year");
            return;
        }

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath())) {
            String query = "SELECT * FROM movies WHERE year = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, year);

            Stream<Movie> movies = moviesIn(statement);
            context.json(movies.toList());
        }
    }

    private static void moviesByDuration(@NotNull Context context) throws SQLException {
        String duration = context.pathParam("duration");

        if (toInt(duration) < 1) {
            context.status(400).json("Invalid duration");
        }

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath())) {
            String query = "SELECT * FROM movies WHERE duration = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, duration);

            Stream<Movie> movies = moviesIn(statement);
            context.json(movies.toList());
        }
    }

    private static Stream<Movie> moviesIn(PreparedStatement statement) throws SQLException {
        return new DatabaseStore(statement).movies();
    }

    private static void importDatabaseIfRequiredWith(Connection connection) {
        if (database.length() > 1) return;
        new DatabaseRecorder(connection).record(new RemoteStore(Main::fromTsv).movies());
    }

    private static Stream<Movie> filter(Stream<Movie> movies) {
        return movies.filter(m -> m.year() >= 1900).filter(m -> m.year() <= 2025);
    }

    private static Histogram histogramOf(Stream<Movie> movies) {
        return HistogramBuilder.with(movies)
                .title("Movies per Year")
                .x("Year")
                .y("Count")
                .legend("Movies")
                .build(Movie::year);
    }

    private static Movie fromTsv(String line) {
        return fromTsv(line.split("\t"));
    }

    private static Movie fromTsv(String[] split) {
        return new Movie(
                split[2],
                toInt(split[5]),
                toInt(split[7])
        );
    }

    private static int toInt(String s) {
        if (s.equals("\\N")) return -1;
        return Integer.parseInt(s);
    }
}
