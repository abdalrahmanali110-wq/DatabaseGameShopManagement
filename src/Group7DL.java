//Group7
//Members: Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143)
//April 20, 2025
// ISTE 330 Project - Data Layer


//This handles all database operations including transactions, stored procedures, data retrieval, login/registration, password security, and database backup
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public class Group7DL {
    private Connection conn;

    //Connects to the DB
    public boolean connectDB(String url, String user, String pass) {
        try {
            System.out.println("Trying to connect with:");
            System.out.println("URL: " + url);
            System.out.println("User: " + user);
            System.out.println("Password: " + pass);

            conn = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected to DB - Group 7, Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143) - April 20, 2025");
            return true;
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
            e.printStackTrace(); // <--- This is key
            return false;
        }
    }

    //Disconnects from the DB
    public void disconnectDB() {
        try {
            if (conn != null && !conn.isClosed())
                conn.close();
            System.out.println("Group7 disconnected from DB");
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    //Retrieves all shop items
    public ResultSet getShopItems() {
        try {
            String sql = "SELECT * FROM Items";
            PreparedStatement ps = conn.prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error fetching items: " + e.getMessage());
            return null;
        }
    }

    //Responsible for purchasing an item using the transaction
    public boolean purchaseItem(int userId, int itemId, int cost) {
        try {
            conn.setAutoCommit(false);

            PreparedStatement checkBalance = conn.prepareStatement("SELECT balance FROM Accounts WHERE user_id = ?");
            checkBalance.setInt(1, userId);
            ResultSet rs = checkBalance.executeQuery();

            if (!rs.next() || rs.getInt("balance") < cost) {
                conn.rollback();
                return false;
            }

            //Deduct amount if player buys
            PreparedStatement deduct = conn
                    .prepareStatement("UPDATE Accounts SET balance = balance - ? WHERE user_id = ?");
            deduct.setInt(1, cost);
            deduct.setInt(2, userId);
            deduct.executeUpdate();

            //insert purchase
            PreparedStatement purchase = conn
                    .prepareStatement("INSERT INTO Purchases (user_id, item_id) VALUES (?, ?)");
            purchase.setInt(1, userId);
            purchase.setInt(2, itemId);
            purchase.executeUpdate();

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Purchase error: " + e.getMessage());
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    //Hashes password using SHA-1
    public String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] result = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : result)
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    //Verifies users login
    public String login(String username, String password) {
        String hashed = hashPassword(password);
        try {
            String sql = "SELECT user_type FROM Users WHERE username = ? AND password_hash = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashed);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("user_type");
            } else {
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            return null;
        }
    }

    public boolean addUser(String username, String password, String userType) {
        try {
            String sql = "INSERT INTO Users (username, password_hash, user_type) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, userType);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int newUserId = rs.getInt(1);

                if (userType.equals("client")) {
                    String accSql = "INSERT INTO Accounts (user_id, balance) VALUES (?, ?)";
                    PreparedStatement accStmt = conn.prepareStatement(accSql);
                    accStmt.setInt(1, newUserId);
                    accStmt.setDouble(2, 100.00); // default balance
                    accStmt.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Add user error: " + e.getMessage());
            return false;
        }
    }

    //Transfers credit using stored procedure
    public boolean transferCredits(int sourceAccId, int destAccId, double amount) {
        try {
            CallableStatement cs = conn.prepareCall("CALL transfer_credits(?, ?, ?)");
            cs.setInt(1, sourceAccId);
            cs.setInt(2, destAccId);
            cs.setDouble(3, amount);
            cs.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Transfer failed: " + e.getMessage());
            return false;
        }
    }

    public void showTable(String tableName) {
        try {
            CallableStatement cs = conn.prepareCall("CALL show_table_contents(?)");
            cs.setString(1, tableName);
            ResultSet rs = cs.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    System.out.print(rs.getString(i) + "\t");
                }
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("Show table failed: " + e.getMessage());
        }
    }

    public int getUserId(String username) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT user_id FROM Users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("user_id");
        } catch (SQLException e) {
            System.err.println("Get user_id error: " + e.getMessage());
        }
        return -1;
    }

    public int getAccountId(int userId) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT account_id FROM Accounts WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("account_id");
        } catch (SQLException e) {
            System.err.println("Get account_id error: " + e.getMessage());
        }
        return -1;
    }

    //Returns users current balance
    public int getBalance(int userId) {
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT balance FROM Accounts WHERE user_id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("balance");
        } catch (SQLException e) {
            System.err.println("Balance fetch error: " + e.getMessage());
        }
        return -1;
    }

    //Adds coins to users balance
    public void addBalance(int userId, int amount) {
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE Accounts SET balance = balance + ? WHERE user_id = ?");
            ps.setInt(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error adding coins: " + e.getMessage());
        }
    }

    //Returns users inventory
    public ResultSet getUserInventory(int userId) {
        try {
            String sql = "SELECT i.name, i.description, p.purchase_date " +
                    "FROM Purchases p JOIN Items i ON p.item_id = i.item_id " +
                    "WHERE p.user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error fetching inventory: " + e.getMessage());
            return null;
        }
    }
    public ResultSet getTableData(String tableName) {
        try {
            CallableStatement cs = conn.prepareCall("CALL show_table_contents(?)");
            cs.setString(1, tableName);
            return cs.executeQuery();
        } catch (SQLException e) {
            System.err.println("Show table failed: " + e.getMessage());
            return null;
        }
    }

    //Returns users profile info such as level or balance
    public ResultSet getUserInfo(String username) {
        try {
            String sql = """
                SELECT u.username, COALESCE(a.balance, 0) AS balance, u.level
                FROM Users u
                LEFT JOIN Accounts a ON u.user_id = a.user_id
                WHERE u.username = ?
            """;
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    //Registers a new client with default balance and level
    public boolean registerClient(String username, String password, String email) {
        try {
            String sql = "INSERT INTO Users (username, password_hash, user_type, level, email) VALUES (?, ?, 'client', 1, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, email);
            ps.executeUpdate();
    
            // create associated account
            int userId = getUserId(username);
            PreparedStatement acc = conn.prepareStatement("INSERT INTO Accounts (user_id, balance) VALUES (?, ?)");
            acc.setInt(1, userId);
            acc.setDouble(2, 100.00);
            acc.executeUpdate();
    
            return true;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    
    //Add a friend by username
    public boolean addFriend(String username, String friendUsername) {
        try {
            int userId = getUserId(username);
            int friendId = getUserId(friendUsername);
            if (userId == -1 || friendId == -1 || userId == friendId) return false;

            String sql = "INSERT INTO Friends (user_id, friend_id) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, friendId);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    

    //Fetch friend list with level
    public ResultSet getFriendList(String username) {
        try {
            int userId = getUserId(username);
            String sql = """
                SELECT u.username, u.user_id AS level 
                FROM Friends f
                JOIN Users u ON f.friend_id = u.user_id
                WHERE f.user_id = ?
            """;
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public int getUserLevel(String username) {
        try {
            String sql = "SELECT level FROM Users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("level");
            }
        } catch (SQLException e) {
            System.err.println("Get user level error: " + e.getMessage());
        }
        return -1; // error case
    }

    public ResultSet getInventory(String username) {
        try {
            String sql = "SELECT i.name, i.description, p.purchase_date " +
                         "FROM Purchases p JOIN Items i ON p.item_id = i.item_id " +
                         "WHERE p.user_id = (SELECT user_id FROM Users WHERE username = ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.err.println("Error fetching inventory: " + e.getMessage());
            return null;
        }
    }    
    

    
    public List<String> getAllTableNames() {
        List<String> tables = new ArrayList<>();
        String sql = "SHOW TABLES";
    
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
    
            while (rs.next()) {
                tables.add(rs.getString(1));  // Table name is in column 1
            }
    
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        return tables;
    }

    public boolean createBackup(String filePath) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "C:\\Program Files\\MariaDB 11.6\\bin\\mysqldump.exe",  // 💡 Full path to mysqldump
                "-u", "root",
                "-p@pass",
                "gameshopdb"
            );
            pb.redirectOutput(new java.io.File(filePath));
            Process process = pb.start();
            int result = process.waitFor();
            return result == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
            
                    

}
