/*
	This file should contain SQL scripts to create the database (tables, etc)
*/
-- Create ARTIST table
CREATE TABLE ARTIST
(
    ArtistID        INTEGER PRIMARY KEY AUTO_INCREMENT,
    Name            TEXT NOT NULL CHECK (LENGTH(Name) > 0),
    Bio             TEXT,
    EstablishedYear INTEGER CHECK (EstablishedYear BETWEEN 1920 AND 2030)
);

-- Create ALBUM table
CREATE TABLE ALBUM
(
    AlbumID     INTEGER PRIMARY KEY AUTO_INCREMENT,
    Title       TEXT NOT NULL CHECK (LENGTH(Title) > 0),
    ReleaseDate DATE
);

-- Create SONG table
CREATE TABLE SONG
(
    SongID   INTEGER PRIMARY KEY AUTO_INCREMENT,
    Title    TEXT NOT NULL CHECK (LENGTH(Title) > 0),
    Duration INTEGER CHECK (Duration > 0)
);

-- Create LABEL table
CREATE TABLE LABEL
(
    LabelID     INTEGER PRIMARY KEY AUTO_INCREMENT,
    Name        TEXT NOT NULL CHECK (LENGTH(Name) > 0),
    Country     TEXT CHECK (LENGTH(Country) <= 58), -- ISO max length
    FoundedYear INTEGER CHECK (FoundedYear BETWEEN 1920 AND 2030)
);

-- Create GENRE table
CREATE TABLE GENRE
(
    GenreID     INTEGER PRIMARY KEY AUTO_INCREMENT,
    Name        TEXT NOT NULL CHECK (LENGTH(Name) > 0),
    Description TEXT
);

-- Create CREATES relationship
CREATE TABLE CREATES
(
    ArtistID INTEGER,
    AlbumID  INTEGER,
    PRIMARY KEY (ArtistID, AlbumID),
    FOREIGN KEY (ArtistID) REFERENCES ARTIST (ArtistID),
    FOREIGN KEY (AlbumID) REFERENCES ALBUM (AlbumID)
);

-- Create PERFORMS relationship
CREATE TABLE PERFORMS
(
    ArtistID INTEGER,
    SongID   INTEGER,
    PRIMARY KEY (ArtistID, SongID),
    FOREIGN KEY (ArtistID) REFERENCES ARTIST (ArtistID),
    FOREIGN KEY (SongID) REFERENCES SONG (SongID)
);

-- Create CONTAINS relationship
CREATE TABLE CONTAINS
(
    AlbumID  INTEGER,
    SongID   INTEGER,
    TrackNum INTEGER CHECK (TrackNum > 0),
    PRIMARY KEY (AlbumID, SongID),
    FOREIGN KEY (AlbumID) REFERENCES ALBUM (AlbumID),
    FOREIGN KEY (SongID) REFERENCES SONG (SongID)
);

-- Create PUBLISHES relationship
CREATE TABLE PUBLISHES
(
    AlbumID INTEGER,
    LabelID INTEGER,
    PRIMARY KEY (AlbumID, LabelID),
    FOREIGN KEY (AlbumID) REFERENCES ALBUM (AlbumID),
    FOREIGN KEY (LabelID) REFERENCES LABEL (LabelID)
);

-- Create BELONGS_TO relationship
CREATE TABLE BELONGS_TO
(
    AlbumID INTEGER,
    GenreID INTEGER,
    PRIMARY KEY (AlbumID, GenreID),
    FOREIGN KEY (AlbumID) REFERENCES ALBUM (AlbumID),
    FOREIGN KEY (GenreID) REFERENCES GENRE (GenreID)
);
