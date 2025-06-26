/*
	This should contain a series of SELECT queries to demonstrate functionality and use cases
*/

--List all Artists store in the database
SELECT *
FROM ARTIST;

--List all Albums created by Artists who started before the year 2000

SELECT ALBUM.*
FROM ALBUM
         JOIN CREATES ON ALBUM.AlbumID = CREATES.AlbumID
         JOIN ARTIST ON CREATES.ArtistID = ARTIST.ArtistID
WHERE ARTIST.EstablishedDate < '2000-01-01';


--List all Songs that are performed by more than one Artist

SELECT SONG.*
FROM SONG
         JOIN PERFORMS ON SONG.SongID = PERFORMS.SongID
GROUP BY SONG.SongID
HAVING COUNT(PERFORMS.ArtistID) > 1;


--List all Artists that created an Album produced by Republic Records

SELECT DISTINCT ARTIST.*
FROM ARTIST
         JOIN CREATES ON ARTIST.ArtistID = CREATES.ArtistID
         JOIN PUBLISHES ON CREATES.AlbumID = PUBLISHES.AlbumID
         JOIN LABEL ON PUBLISHES.LabelID = LABEL.LabelID
WHERE LABEL.Name = 'Republic Records';


--Select all songs that are on Albums produced by Big Machine Records

SELECT DISTINCT SONG.*
FROM SONG
         JOIN CONTAINS ON SONG.SongID = CONTAINS.SongID
         JOIN ALBUM ON CONTAINS.AlbumID = ALBUM.AlbumID
         JOIN PUBLISHES ON ALBUM.AlbumID = PUBLISHES.AlbumID
         JOIN LABEL ON PUBLISHES.LabelID = LABEL.LabelID
WHERE LABEL.Name = 'Big Machine Records';


--Find the genres with the most albums, ordered by album count

SELECT GENRE.Name, GENRE.Description, COUNT(BELONGS_TO.AlbumID) as AlbumCount
FROM GENRE
         JOIN BELONGS_TO ON GENRE.GenreID = BELONGS_TO.GenreID
GROUP BY GENRE.GenreID, GENRE.Name, GENRE.Description
ORDER BY AlbumCount DESC;


--List albums released in the last decade with their total duration in minutes

SELECT ALBUM.Title,
       ALBUM.ReleaseDate,
       ROUND(SUM(SONG.Duration) / 60.0, 2) as TotalDurationMinutes,
       COUNT(SONG.SongID)                  as TrackCount
FROM ALBUM
         JOIN CONTAINS ON ALBUM.AlbumID = CONTAINS.AlbumID
         JOIN SONG ON CONTAINS.SongID = SONG.SongID
WHERE ALBUM.ReleaseDate >= '2014-01-01'
GROUP BY ALBUM.AlbumID, ALBUM.Title, ALBUM.ReleaseDate
ORDER BY ALBUM.ReleaseDate DESC;


--Find artists who have released albums in multiple genres

SELECT ARTIST.Name,
       COUNT(DISTINCT BELONGS_TO.GenreID) as GenreCount,
       GROUP_CONCAT(DISTINCT GENRE.Name)  as Genres
FROM ARTIST
         JOIN CREATES ON ARTIST.ArtistID = CREATES.ArtistID
         JOIN BELONGS_TO ON CREATES.AlbumID = BELONGS_TO.AlbumID
         JOIN GENRE ON BELONGS_TO.GenreID = GENRE.GenreID
GROUP BY ARTIST.ArtistID, ARTIST.Name
HAVING COUNT(DISTINCT BELONGS_TO.GenreID) > 1
ORDER BY GenreCount DESC;

--List labels with their founding countries and total number of albums published

SELECT LABEL.Name               as LabelName,
       LABEL.Country,
       LABEL.FoundedYear,
       COUNT(PUBLISHES.AlbumID) as AlbumsPublished
FROM LABEL
         LEFT JOIN PUBLISHES ON LABEL.LabelID = PUBLISHES.LabelID
GROUP BY LABEL.LabelID, LABEL.Name, LABEL.Country, LABEL.FoundedYear
ORDER BY AlbumsPublished DESC, LABEL.FoundedYear ASC;


--Find all songs shorter than 2 minutes

SELECT SONG.Title                     as SongTitle,
       SONG.Duration                  as DurationSeconds,
       ROUND(SONG.Duration / 60.0, 2) as DurationMinutes,
       ALBUM.Title                    as AlbumTitle,
       ARTIST.Name                    as ArtistName
FROM SONG
         JOIN CONTAINS ON SONG.SongID = CONTAINS.SongID
         JOIN ALBUM ON CONTAINS.AlbumID = ALBUM.AlbumID
         JOIN CREATES ON ALBUM.AlbumID = CREATES.AlbumID
         JOIN ARTIST ON CREATES.ArtistID = ARTIST.ArtistID
WHERE SONG.Duration < 120
ORDER BY SONG.Duration ASC;


--List artists who haven't released any albums yet

SELECT ARTIST.Name, ARTIST.Bio, ARTIST.EstablishedDate
FROM ARTIST
         LEFT JOIN CREATES ON ARTIST.ArtistID = CREATES.ArtistID
WHERE CREATES.AlbumID IS NULL
ORDER BY ARTIST.EstablishedDate DESC;


--Show average song duration by genre with song counts

SELECT GENRE.Name                          as GenreName,
       ROUND(AVG(SONG.Duration), 2)        as AvgDurationSeconds,
       ROUND(AVG(SONG.Duration) / 60.0, 2) as AvgDurationMinutes,
       COUNT(SONG.SongID)                  as TotalSongs,
       MIN(SONG.Duration)                  as ShortestSong,
       MAX(SONG.Duration)                  as LongestSong
FROM GENRE
         JOIN BELONGS_TO ON GENRE.GenreID = BELONGS_TO.GenreID
         JOIN ALBUM ON BELONGS_TO.AlbumID = ALBUM.AlbumID
         JOIN CONTAINS ON ALBUM.AlbumID = CONTAINS.AlbumID
         JOIN SONG ON CONTAINS.SongID = SONG.SongID
GROUP BY GENRE.GenreID, GENRE.Name
ORDER BY AvgDurationSeconds DESC;


