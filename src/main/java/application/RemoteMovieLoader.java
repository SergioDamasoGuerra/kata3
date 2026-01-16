package application;

import io.MovieLoader;
import model.Movie;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;

public class RemoteMovieLoader implements MovieLoader {
    private static final String url = "https://datasets.imdbws.com/title.basics.tsv.gz";
    private final Function<String, Movie> deserializer;

    public RemoteMovieLoader(Function<String, Movie> deserializer) {
        this.deserializer = deserializer;
    }

    @Override
    public List<Movie> loadAll() {
        try{
            return loadFrom(new URL(url).openConnection());
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Movie> loadFrom(URLConnection urlConnection) throws IOException {
        try(InputStream is = unzip(urlConnection.getInputStream())){
            return loadFrom(is);
        }
    }

    private List<Movie> loadFrom(InputStream is) throws IOException {
        return loadFrom(new BufferedReader(new InputStreamReader(is)));
    }

    private List<Movie> loadFrom(BufferedReader reader) throws IOException {
        List<Movie> movies = new ArrayList<>();
        reader.readLine();
        while (true){
            String line = reader.readLine();
            if (line == null) break;
            movies.add(this.deserializer.apply(line));
        }
        return movies;
    }



    private InputStream unzip(InputStream is) throws IOException {
        return new GZIPInputStream(new BufferedInputStream(is));
    }
}
