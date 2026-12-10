package tv.home.library;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class WeatherLineTest {
    @Test
    public void emptyCursorHidesWeather() {
        assertEquals("", WeatherLine.display(null, "☁"));
        assertEquals("", WeatherLine.display("", "☁"));
        assertEquals("", WeatherLine.display("  ", ""));
    }

    @Test
    public void degreesMatchTheClockRow() {
        assertEquals("3°", WeatherLine.display("3°", ""));
        assertEquals("3°", WeatherLine.degreesOf("3° Cloudy"));
        assertEquals("14°", WeatherLine.degreesOf("14° Cloudy"));
    }

    @Test
    public void optionalSkySymbolSitsBesideDegrees() {
        assertEquals("3° ☀", WeatherLine.display("3°", "☀"));
        assertEquals("14° ☁", WeatherLine.display("14° Cloudy", "☁"));
        assertEquals("71° ☃", WeatherLine.display("71° Sunny", "☃"));
    }
}
