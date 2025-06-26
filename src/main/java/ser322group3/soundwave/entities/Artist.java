package ser322group3.soundwave.entities;

/**
 * Artist record
 * @param artistId
 * @param name
 * @param bio
 * @param establishedDate
 */
public record Artist(int artistId, String name, String bio, String establishedDate) { }
