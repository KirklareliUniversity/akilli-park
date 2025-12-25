-- Bu scripti çalıştırmadan önce user_setup.sql'i çalıştırarak DB'yi oluşturun.

USE AkilliOtoparkDB
GO

-- Admin Tablosu
CREATE TABLE admin (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50),
    password NVARCHAR(50)
);
GO

INSERT INTO admin (username, password)
VALUES ('admin', '1234');
GO
