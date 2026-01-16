package application;

import model.Movie;
import tasks.HistogramBuilder;
import viewmodel.Histogram;

import java.util.List;

public class Main {
    static void main() {
        List<Movie> movies = new RemoteMovieLoader(Main::fromTsv).loadAll();
        Histogram histogram = new HistogramBuilder(movies).build(Movie::year);
        for (Integer bin : histogram) {
            System.out.println(bin + ": " + histogram.count(bin));
        }
    }

    private static Movie fromTsv(String line) {
        String[] parts = line.split("\t");
        return new Movie(parts[2], toInt(parts[5]), toInt(parts[7]));
    }

    private static int toInt(String s) {
        if(s.equals("\\N")) return -1;
        return Integer.parseInt(s);
    }

}
