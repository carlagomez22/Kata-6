package software.ulpgc.kata6.architecture;

import java.util.stream.Stream;

public interface Store {
    Stream<Movie> movies();
}
