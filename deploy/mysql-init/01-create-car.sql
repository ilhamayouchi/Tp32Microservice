-- Exécuté par l'image MySQL au premier démarrage du volume.
-- clientservicedb et tp_app sont déjà créés par MYSQL_DATABASE / MYSQL_USER.
CREATE DATABASE IF NOT EXISTS carservicedb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON carservicedb.* TO 'tp_app'@'%';
