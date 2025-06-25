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
