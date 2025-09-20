-- Create bookmarks table
CREATE TABLE bookmarks (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id NVARCHAR(255) NOT NULL,
    title NVARCHAR(255) NOT NULL,
    url NVARCHAR(2048) NOT NULL,
    description NVARCHAR(4000),
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

-- Create index for user_id for faster queries
CREATE INDEX idx_bookmarks_user_id ON bookmarks(user_id);