CREATE DATABASE IF NOT EXISTS lb2db;
USE lb2db;

CREATE TABLE users (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       login VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       full_name VARCHAR(100) NOT NULL,
                       role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER'
);

CREATE TABLE teams (
                       id INT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_teams (
                            user_id INT NOT NULL,
                            team_id INT NOT NULL,
                            PRIMARY KEY (user_id, team_id),

                            FOREIGN KEY (user_id) REFERENCES users(id)
                                ON DELETE CASCADE ON UPDATE CASCADE,

                            FOREIGN KEY (team_id) REFERENCES teams(id)
                                ON DELETE CASCADE ON UPDATE CASCADE
);