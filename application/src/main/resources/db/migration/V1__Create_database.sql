-- Create database if it doesn't exist
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = N'bookmarkdb')
BEGIN
    CREATE DATABASE [bookmarkdb];
END
GO