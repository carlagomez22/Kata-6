package software.ulpgc.kata6.application;

import software.ulpgc.kata6.architecture.Movie;
import software.ulpgc.kata6.architecture.Store;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

public class RemoteStore implements Store {
    private final Function<String, Movie> deserializer;

    public RemoteStore(Function<String, Movie> deserializer) {
        this.deserializer = deserializer;
    }

    @Override
    public Stream<Movie> movies() {
        try {
            return streamIn(new URL("https://datasets.imdbws.com/title.basics.tsv.gz"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> streamIn(URL url) throws IOException {
        return streamIn(url.openConnection());
    }

    private Stream<Movie> streamIn(URLConnection urlConnection) throws IOException {
        return streamIn(unzip(urlConnection.getInputStream()));
    }

    private Stream<Movie> streamIn(InputStream is) throws IOException {
        return streamIn(toReader(is)).onClose(() -> close(is));
    }

    private void close(InputStream is) {
        try {
            is.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> streamIn(BufferedReader reader) throws IOException {
        return reader.lines().skip(1).map(deserializer);
    }


    private BufferedReader toReader(InputStream is) {
        return new BufferedReader(new InputStreamReader(is));
    }

    private InputStream unzip(InputStream inputStream) throws IOException {
        return new GZIPInputStream(new BufferedInputStream(inputStream, 4096));
    }
}
