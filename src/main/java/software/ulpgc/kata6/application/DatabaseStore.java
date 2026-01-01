package software.ulpgc.kata6.application;

import software.ulpgc.kata6.architecture.Movie;
import software.ulpgc.kata6.architecture.Store;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.stream.Stream;

public class DatabaseStore implements Store {
    private final PreparedStatement statement;

    public DatabaseStore(PreparedStatement statement) {
        this.statement = statement;
    }

    @Override
    public Stream<Movie> movies() {
        try {
            return moviesIn(query(statement));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> moviesIn(ResultSet rs) {
        return Stream.generate(() -> movieIn(rs)).takeWhile(Objects::nonNull);
    }

    private Movie movieIn(ResultSet rs) {
        try {
            return rs.next() ? readMovieFrom(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Movie readMovieFrom(ResultSet rs) throws SQLException {
        return new Movie(
                rs.getString(1),
                rs.getInt(2),
                rs.getInt(3)
        );
    }

    private ResultSet query(PreparedStatement statement) throws SQLException {
        return statement.executeQuery();
    }
}
