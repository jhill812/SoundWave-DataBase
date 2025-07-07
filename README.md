# SER322 Group 3 Project (SoundWave)

> Created for SER322's group project by:
>
> - Hank Atherton
> - Jonathon Hill
> - Zackery Schaadt
> - Diego Mardian
>
> Summer C 2025

This piece of software was made for SER322's group project, meant to demonstrate database
design and implementation, as well as integration of a MySQL server in a Java application.
It was created over the summer semester, roughly June 2025 to July 7, 2025.

This document goes over the rough description of the project and domain space we designed our
database around, discusses dependencies, installation instructions, use case examples, and then
how to clean this project off of your system.

### Contents

1. [Project Description](#1-project-description)
2. [Dependencies](#2-dependencies)
3. [Installation](#3-installation)
4. [Usage](#4-usage)
5. [Clean Up](#5-clean-up)

## 1. Project Description

What is this software about?

[Return to top](#ser322-group-3-project-soundwave)

---

## 2. Dependencies

The base dependencies are:
- Java 17
- MySQL running on localhost at port 3306

If for some reason `gradlew` does not work, here are the dependencies for the Java project:

- JavaFX (Controls, FXML)
- BootstrapFX 0.4.0
- MySQL Connector for Java 8.0.33

[Return to top](#ser322-group-3-project-soundwave)

---

## 3. Installation

To set up the Soundwave environment, you must run via terminal the following from 
the root directory (where this README file is):

`./gradlew initDB -Pusername=<my-sql-username> -Ppassword=<my-sql-password>`

This sets up the database, creates the tables, and populates the tables with 
standard data.

After that is complete, you just need to run the application from gradlew!

`./gradlew run`

[Return to top](#ser322-group-3-project-soundwave)

---

## 4. Usage

What is the intended use of this software?  
Demonstrate some use cases

[Return to top](#ser322-group-3-project-soundwave)

---

## 5. Clean Up

To remove SoundWave from your system, you'll need to clean up the database and
then delete the project files.

First, run the cleanup task from the root directory (where this README file is):

`./gradlew deleteDB -Pusername=<my-sql-username> -Ppassword=<my-sql-password>`

This will drop the database and remove all SoundWave data from your MySQL server.

Once that's done, you can simply delete this entire project directory and you're
all set!

[Return to top](#ser322-group-3-project-soundwave)

---