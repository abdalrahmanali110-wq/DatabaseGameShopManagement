--Group7
--Members: Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143)
--April 20, 2025
--ISTE 330 Project - SQL Stored Procedures

DELIMITER //
CREATE PROCEDURE `show_table_contents`(IN tableName VARCHAR(50))
BEGIN
    SET @s = CONCAT('SELECT * FROM ', tableName);
PREPARE stmt FROM @s;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
END//
DELIMITER ;

DELIMITER //
CREATE PROCEDURE `transfer_credits`(
    IN source_id INT,
    IN dest_id INT,
    IN amount DECIMAL(10,2)
)
BEGIN
    DECLARE source_balance DECIMAL(10,2);

START TRANSACTION;

--1. Validate that the destination account exists
IF NOT EXISTS (SELECT 1 FROM Accounts WHERE account_id = dest_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Destination account does not exist';
END IF;

--2. Deduct amount from source account
UPDATE Accounts SET balance = balance - amount WHERE account_id = source_id;

--3. Add amount to destination account
UPDATE Accounts SET balance = balance + amount WHERE account_id = dest_id;

--4. Check if the source account has negative balance after transfer
SELECT balance INTO source_balance FROM Accounts WHERE account_id = source_id;
IF source_balance < 0 THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient funds in source account';
ELSE
        --5. Log successful transfer and commit the transaction
        INSERT INTO Transfers (source_account_id, destination_account_id, amount)
        VALUES (source_id, dest_id, amount);
COMMIT;
END IF;
END//
DELIMITER ;
