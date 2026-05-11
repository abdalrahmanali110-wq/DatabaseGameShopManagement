--Group7
--Members: Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143)
--April 20, 2025
--ISTE 330 Project - SQL Database


CREATE DATABASE IF NOT EXISTS `gameshopdb`;
USE `gameshopdb`;

-- Users table: stores login credentials and profile info
CREATE TABLE IF NOT EXISTS `users` (
    `user_id` int(11) NOT NULL AUTO_INCREMENT, --user id
    `username` varchar(50) NOT NULL, --login username (unique)
    `password_hash` char(40) NOT NULL, --SHA-1 hashed password
    `user_type` enum('admin','client') NOT NULL, --defines role: role/client
    `level` int(11) DEFAULT 1, --users level
    `email` varchar(100) DEFAULT NULL, --optional email
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `username` (`username`)
    ) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

INSERT INTO `users` (`user_id`, `username`, `password_hash`, `user_type`, `level`, `email`) VALUES
    (1, 'admin1', '74913f5cd5f61ec0bcfdb775414c2fb3d161b620', 'admin', 1, 'admin@gmail.com'),
    (2, 'player1', 'aafdc23870ecbcd3d557b6423a8982134e17927e', 'client', 2, 'player1@gmail.com'),
    (3, 'player2', '7b3adfecdc540c3e5231fde6521836809aefe32a', 'client', 3, 'player2@gmail.com'),
    (4, 'player3', 'aafdc23870ecbcd3d557b6423a8982134e17927e', 'client', 1, 'player3@gmail.com'),
    (5, 'player4', 'aafdc23870ecbcd3d557b6423a8982134e17927e', 'client', 1, 'player4@gmail.com');


--Accounts table: links users to their balance
CREATE TABLE IF NOT EXISTS `accounts` (
    `account_id` int(11) NOT NULL AUTO_INCREMENT,
    `user_id` int(11) NOT NULL,     --FK linking to users
    `balance` decimal(10,2) DEFAULT 0.00,       --current account balance
    PRIMARY KEY (`account_id`),
    KEY `user_id` (`user_id`),
    CONSTRAINT `accounts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
    ) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

INSERT INTO `accounts` (`account_id`, `user_id`, `balance`) VALUES
    (1, 2, 258.00),
    (2, 3, 303.00),
    (4, 4, 100.00),
    (5, 5, 118.00),
    (8, 15, 147.00);


--Items table: all items available for purchase
CREATE TABLE IF NOT EXISTS `items` (
    `item_id` int(11) NOT NULL AUTO_INCREMENT,
    `name` varchar(50) NOT NULL,      --item name
    `price` decimal(10,2) NOT NULL,   --item price
    `description` text DEFAULT NULL,  --item description
    PRIMARY KEY (`item_id`)
    ) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

INSERT INTO `items` (`item_id`, `name`, `price`, `description`) VALUES
    (1, 'Sword of Fire', 25.00, 'A powerful sword with flame damage.'),
    (2, 'Shield of Light', 30.00, 'A magical shield that protects against dark spells.'),
    (3, 'Health Potion', 5.00, 'Restores 50 HP.'),
    (4, 'Magic Wand', 40.00, 'Casts powerful spells'),
    (5, 'Iron Sword', 25.00, 'A sharp blade'),
    (6, 'Healing Potion', 10.00, 'Restores health'),
    (7, 'Fire Staff', 50.00, 'Burns enemies with fire'),
    (8, 'Ice Amulet', 45.00, 'Freezes targets on contact'),
    (9, 'Speed Boots', 35.00, 'Boosts player speed'),
    (10, 'Golden Shield', 60.00, 'Blocks all attacks'),
    (11, 'Energy Drink', 15.00, 'Temporarily increases energy'),
    (12, 'Stealth Cloak', 55.00, 'Makes you invisible for 10s'),
    (13, 'Teleport Stone', 70.00, 'Teleports you to a safe zone');



--Purchases table: logs all item purchases
CREATE TABLE IF NOT EXISTS `purchases` (
    `purchase_id` int(11) NOT NULL AUTO_INCREMENT,
    `user_id` int(11) NOT NULL,     --buyer
    `item_id` int(11) NOT NULL,     --item purchased
    `purchase_date` datetime DEFAULT current_timestamp(),
    PRIMARY KEY (`purchase_id`),
    KEY `user_id` (`user_id`),
    KEY `item_id` (`item_id`),
    CONSTRAINT `purchases_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
    CONSTRAINT `purchases_ibfk_2` FOREIGN KEY (`item_id`) REFERENCES `items` (`item_id`)
    ) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;


--Friends table: stores player friendships
CREATE TABLE IF NOT EXISTS `friends` (
    `user_id` int(11) NOT NULL,     --the main user
    `friend_id` int(11) NOT NULL,   --friends user_id
    PRIMARY KEY (`user_id`,`friend_id`),
    KEY `friend_id` (`friend_id`),
    CONSTRAINT `friends_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE,
    CONSTRAINT `friends_ibfk_2` FOREIGN KEY (`friend_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

INSERT INTO `friends` (`user_id`, `friend_id`) VALUES
    (15, 2);


--Transfers table: logs credit transfers between users
CREATE TABLE IF NOT EXISTS `transfers` (
    `transfer_id` int(11) NOT NULL AUTO_INCREMENT,
    `source_account_id` int(11) NOT NULL,       --sender
    `destination_account_id` int(11) NOT NULL,  --receiver
    `amount` decimal(10,2) NOT NULL,            --amount transferred
    `transfer_date` datetime DEFAULT current_timestamp(),
    PRIMARY KEY (`transfer_id`),
    KEY `source_account_id` (`source_account_id`),
    KEY `destination_account_id` (`destination_account_id`),
    CONSTRAINT `transfers_ibfk_1` FOREIGN KEY (`source_account_id`) REFERENCES `accounts` (`account_id`),
    CONSTRAINT `transfers_ibfk_2` FOREIGN KEY (`destination_account_id`) REFERENCES `accounts` (`account_id`)
    ) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;


--Records of transfers made in-game
INSERT INTO `transfers` (`transfer_id`, `source_account_id`, `destination_account_id`, `amount`, `transfer_date`) VALUES
    (1, 1, 2, 50.00, '2025-04-17 00:06:33'),
    (2, 1, 2, 10.00, '2025-04-17 00:58:52'),
    (3, 1, 2, 50.00, '2025-04-17 17:56:40'),
    (4, 1, 1, 10.00, '2025-04-17 18:29:56'),
    (5, 1, 1, 10.00, '2025-04-17 18:30:09'),
    (6, 1, 1, 5.00, '2025-04-17 18:30:19'),
    (7, 1, 2, 5.00, '2025-04-17 18:43:02'),
    (8, 1, 2, 50.00, '2025-04-17 18:43:19'),
    (9, 1, 2, 4.00, '2025-04-17 19:40:15'),
    (10, 1, 2, 5.00, '2025-04-17 20:52:53'),
    (11, 1, 2, 5.00, '2025-04-17 21:35:42'),
    (12, 1, 2, 10.00, '2025-04-18 16:53:56'),
    (13, 8, 1, 100.00, '2025-04-19 17:52:31'),
    (14, 8, 1, 10.00, '2025-04-19 18:05:20'),
    (15, 8, 1, 10.00, '2025-04-19 18:05:35'),
    (16, 8, 2, 14.00, '2025-04-19 18:05:48');
