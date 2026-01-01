package software.ulpgc.kata6.architecture;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Stream;

public class HistogramBuilder {
    private final Stream<Movie> movies;
    private final Map<String, String> labels;

    public static HistogramBuilder with(Stream<Movie> movies) {
        if (movies == null) throw new IllegalArgumentException("movies cannot be null");
        return new HistogramBuilder(movies);
    }

    private HistogramBuilder(Stream<Movie> movies) {
        this.movies = movies;
        labels = new HashMap<>();
    }

    public Histogram build(Function<Movie, Integer> binarize) {
        Histogram histogram = new Histogram(labels);
        movies.map(binarize).forEach(histogram::addTo);

        return histogram;
    }

    public HistogramBuilder legend(String legend) {
        labels.put("legend", legend);
        return this;
    }

    public HistogramBuilder title(String title) {
        labels.put("title", title);
        return this;
    }

    public HistogramBuilder x(String x) {
        labels.put("x", x);
        return this;
    }

    public HistogramBuilder y(String y) {
        labels.put("y", y);
        return this;
    }
}
