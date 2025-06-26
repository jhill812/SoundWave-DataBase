package ser322group3.soundwave.entities;

/**
 * Augmented Song record with album and track number information
 * @param songId
 * @param title
 * @param duration
 * @param albumId
 * @param trackNum
 */
public record AlbumSong(int songId, String title, int duration, int albumId, int trackNum) {}
