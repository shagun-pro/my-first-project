-- Run this in your MySQL Workbench to set up the database for Clear Agenda

CREATE DATABASE clearagenda;

USE clearagenda;

CREATE TABLE tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    task_name VARCHAR(255) NOT NULL
);
