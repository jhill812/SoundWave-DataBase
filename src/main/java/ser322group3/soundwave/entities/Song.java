package ser322group3.soundwave.entities;

/**
 * Standalone Song record, without associated Album information
 * @param songId
 * @param title
 * @param duration
 */
public record Song(int songId, String title, int duration) { }
