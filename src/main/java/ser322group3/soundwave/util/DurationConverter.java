package ser322group3.soundwave.util;

public class DurationConverter {
    public static String convert(int duration) {
        int minutes = duration / 60;
        int seconds = duration % 60;
        return minutes + ":" + seconds;
    }
}
