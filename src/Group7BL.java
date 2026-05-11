//Group7
//Members: Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143)
//April 20, 2025
// ISTE 330 Project - Business Layer


//This contains the business logic that acts as intermediary between th GUI (PL) and the data layer
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.List;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Group7BL {
    private Group7DL dl = new Group7DL();

    //The below connects to the db using user credentials
    public boolean connect(String url, String user, String password) {
        return dl.connectDB(url, user, password);
    }

    //To disconnect from the db
    public void disconnect() {
        dl.disconnectDB();
    }

    //Attempts login and returns user type (admin/client)
    public String loginUser(String username, String password) {
        return dl.login(username, password);
    }

    //Registers a new user with specified role (admin/client)
    public boolean registerUser(String username, String password, String type) {
        return dl.addUser(username, password, type);
    }

    //Returns ResultSet of all shop items
    public ResultSet getItems() {
        return dl.getShopItems();
    }

    //The below handels item purchase logic after fetching user ID
    public boolean buyItem(String username, int itemId, int cost) {
        int userId = dl.getUserId(username);
        return dl.purchaseItem(userId, itemId, cost);
    }

    //Transfers credits between two users after verifying acc IDs
    public boolean transfer(String sourceUsername, String destUsername, double amount) {
        int sourceId = dl.getUserId(sourceUsername);
        int destId = dl.getUserId(destUsername);
        if (sourceId == -1 || destId == -1)
            return false;

        int sourceAcc = dl.getAccountId(sourceId);
        int destAcc = dl.getAccountId(destId);
        if (sourceAcc == -1 || destAcc == -1)
            return false;

        return dl.transferCredits(sourceAcc, destAcc, amount);
    }

    //Converts sql ResultSet into a Jtable for admin table viewing
    public JTable getTableAsJTable(String tableName) {
        ResultSet rs = dl.getTableData(tableName);
        try {
            if (rs == null) return null;
    
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
    
            String[] columnNames = new String[columnCount];
            for (int i = 1; i <= columnCount; i++) {
                columnNames[i - 1] = meta.getColumnName(i);
            }
    
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);
            while (rs.next()) {
                String[] rowData = new String[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    rowData[i - 1] = rs.getString(i);
                }
                model.addRow(rowData);
            }
    
            return new JTable(model);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    

    //Gets the users current balance
    public int getBalance(String username) {
        int userId = dl.getUserId(username);
        return dl.getBalance(userId);
    }

    //Gets the users inventory as a resultset
    public ResultSet getInventory(String username) {
        int userId = dl.getUserId(username);
        return dl.getUserInventory(userId);
    }

    //Add coins to a users balance
    public void addCoins(String username, int amount) {
        int userId = dl.getUserId(username);
        dl.addBalance(userId, amount);
    }

    //Gets users profile info (level, balance, etc)
    public ResultSet getUserInfo(String username) {
        return dl.getUserInfo(username);
    }

    //Registers a new client by email, username, and password
    public boolean registerNewClient(String username, String password, String email) {
        return dl.registerClient(username, password, email);
    }
    
    //Adds another player to current userss friend list
    public boolean addFriend(String username, String friendUsername) {
        return dl.addFriend(username, friendUsername);
    }

    //Gets the current users friend list as a reusltset
    public ResultSet getFriendList(String user) {
        return dl.getFriendList(user);
    }

    //Returns the leevl of a user
    public int getUserLevel(String username) {
        return dl.getUserLevel(username);
    }

    //Admin dropdown
    public List<String> getAllTableNames() {
        return dl.getAllTableNames();
    }

    //Backs up the db to the selected file path accordingly
    public boolean createBackup(String filePath) {
        return dl.createBackup(filePath);
    }
        
    

}
