//Group7
//Members: Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143)
//April 20, 2025
// ISTE 330 Project - Presentation Layer




// The below handles login, registration, admin and client views, item purchases, transfers, and friends
import javax.swing.*;
import java.awt.*;
import java.sql.ResultSet;
import java.util.List;


public class Group7PL extends JFrame {
    private Group7BL bl = new Group7BL();

    //GUI components
    private JPanel profilePanel;
    private JTextField tfUsername = new JTextField(15);
    private JPasswordField pfPassword = new JPasswordField(15);
    private JTextField tfEmail = new JTextField(15);

    private JButton btnConnect = new JButton("Connect"), btnLogin = new JButton("Login");
    private JButton btnDisconnect = new JButton("Disconnect");
    private JButton btnLogout = new JButton("Logout");
    private JButton btnRegister = new JButton("Register");

    private JLabel lblBalance;
    private JLabel lblStatus = new JLabel("");

    //Panels for layout management
    private JPanel loginPanel = new JPanel();
    private JPanel adminPanel = new JPanel();
    private JPanel clientPanel = new JPanel();
    private JPanel statusPanel = new JPanel();

    private String currentUser = null;


    //Constructor, this initializes the interface
    public Group7PL() {
        super("Group7 - ISTE330 In-Game Shop System");
        setSize(500, 500); // Slightly taller for modern layout
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    
        //top status bar
        lblStatus.setFont(new Font("Arial", Font.BOLD, 14));
        lblStatus.setForeground(Color.WHITE);
        statusPanel.setBackground(new Color(44, 62, 80));
        statusPanel.add(lblStatus);
        add(statusPanel, BorderLayout.NORTH);

        //first  screen: connect to DB
        buildConnectPanel(); 

    
        // Button functionality
        // btnConnect.addActionListener(e -> connect());
        // btnDisconnect.addActionListener(e -> bl.disconnect());
        // // btnLogin.addActionListener(e -> login());
        // btnLogout.addActionListener(e -> logout());
        // // btnRegister.addActionListener(e -> register());
    
        setVisible(true);

        
    }
    
    //Handels registration of new clients from GUI
    private void register() {
        String username = tfUsername.getText();
        String password = new String(pfPassword.getPassword());
        String email = tfEmail.getText();
    
        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields for registration");
            return;
        }
    
        boolean success = bl.registerNewClient(username, password, email);
        
        if (success) {
            JOptionPane.showMessageDialog(this, "Registration successful! Welcome, " + username + "!");
            currentUser = username;
            initClientView(currentUser);
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Username might already exist");
        }
    }
    
    // private void connect() {
    //     String url = "jdbc:mariadb://localhost:3306/gameshopdb";
    //     String user = "root";
    //     String pass = "@pass"; // Change as needed
    //     if (bl.connect(url, user, pass)) {
    //         JOptionPane.showMessageDialog(this, "Connected to DB!");
    //     } else {
    //         JOptionPane.showMessageDialog(this, "Connection failed.");
    //     }
    // }

    //Builds the connect screen with a CONNECT button to initiate DB connection
    private void buildConnectPanel() {
        JPanel connectPanel = new JPanel();
        connectPanel.setLayout(new BoxLayout(connectPanel, BoxLayout.Y_AXIS));
        connectPanel.setBackground(Color.WHITE);
        connectPanel.setBorder(BorderFactory.createEmptyBorder(80, 100, 80, 100));

        //Group info label
        JLabel groupInfoLabel = new JLabel("Group 7 - Ahmed Abdulrahman (358007353), Abdalrahman Ali (371000685), Mohammed Mohammedtayib (377004143) - April 20, 2025");
        groupInfoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        groupInfoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        //Title label
        JLabel welcomeLabel = new JLabel("Game Shop");
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 50));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    
        JButton btnStartConnect = new JButton();
        styleButton(btnStartConnect, "CONNECT");
    
        btnStartConnect.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnStartConnect.addActionListener(e -> {
            String url = "jdbc:mariadb://localhost:3306/gameshopdb";
            String user = "root";
            String pass = "@pass";
    
            if (bl.connect(url, user, pass)) {
                JOptionPane.showMessageDialog(this, "Connected to DB!");
                buildLoginPanel();
            } else {
                JOptionPane.showMessageDialog(this, "Connection failed");
            }
        });

        connectPanel.add(groupInfoLabel);
        connectPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        connectPanel.add(welcomeLabel);
        connectPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        connectPanel.add(btnStartConnect);
    
        getContentPane().removeAll();
        add(connectPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    
    //Builds the login interface
    private void buildLoginPanel() {
        //UI layout for login
        loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
    
        JLabel picLabel = new JLabel("Game Shop");
        picLabel.setFont(new Font("Arial", Font.PLAIN, 50));
        picLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(picLabel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        //Username field
        tfUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUsername.setBorder(BorderFactory.createTitledBorder("Username"));
        loginPanel.add(tfUsername);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    
        //Password field
        pfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPassword.setBorder(BorderFactory.createTitledBorder("Password"));
        loginPanel.add(pfPassword);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
    
    
        //Login/signup button
        styleButton(btnLogin, "LOGIN");
        btnLogin.addActionListener(e -> login());


        styleButton(btnRegister, "SIGN UP");
        loginPanel.add(btnLogin);

        JLabel signUpLabel = new JLabel("Don't have an account? Sign up");
        signUpLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        signUpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(signUpLabel);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnGoToRegister = new JButton();
        styleButton(btnGoToRegister, "SIGN UP");
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(btnGoToRegister);
        loginPanel.add(buttonPanel);

    
        btnGoToRegister.addActionListener(e -> buildRegisterPanel());


        getContentPane().removeAll();
        add(statusPanel, BorderLayout.NORTH);
        add(loginPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    
    }

    //Builds the registratioon panel
    private void buildRegisterPanel() {
        loginPanel = new JPanel();
        loginPanel.setLayout(new BoxLayout(loginPanel, BoxLayout.Y_AXIS));
        loginPanel.setBackground(Color.WHITE);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
    
        JLabel registerLabel = new JLabel("Game Shop");
        registerLabel.setFont(new Font("Arial", Font.PLAIN, 50));
        registerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginPanel.add(registerLabel);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
    
        //Email
        tfEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfEmail.setBorder(BorderFactory.createTitledBorder("Email"));
        loginPanel.add(tfEmail);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    
        //Username
        tfUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUsername.setBorder(BorderFactory.createTitledBorder("Username"));
        loginPanel.add(tfUsername);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    
        //Password
        pfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPassword.setBorder(BorderFactory.createTitledBorder("Password"));
        loginPanel.add(pfPassword);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 20)));
    
        //Buttons
        styleButton(btnRegister, "SIGN UP");
        JButton btnBack = new JButton();
        styleButton(btnBack, "BACK TO LOGIN");
    
        loginPanel.add(btnRegister);
        loginPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        loginPanel.add(btnBack);
    
        //Correct actions
        btnRegister.addActionListener(e -> register());
        btnBack.addActionListener(e -> buildLoginPanel());
    
        getContentPane().removeAll();
        add(statusPanel, BorderLayout.NORTH);
        add(loginPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
    
    
    

    private void styleButton(JButton btn, String text) {
        btn.setText(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(new Color(52, 152, 219));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    //Login logic and UI redirection
    private void login() {
        String user = tfUsername.getText();
        String pass = new String(pfPassword.getPassword());
        String type = bl.loginUser(user, pass);
        currentUser = user;
    
        if (type == null) {
            JOptionPane.showMessageDialog(this, "Login failed");
            return;
        }
    
        JOptionPane.showMessageDialog(this, "Logged in as: " + type);
        lblStatus.setText(type.equals("admin") ? "You are a MOD (Admin)" : "You are a PLAYER");
    
        getContentPane().removeAll();
        if (type.equals("admin")) initAdminView();
        else initClientView(user);
        revalidate();
        repaint();
    }
    
    //Clears fields and returns user to login
    private void logout() {
        getContentPane().removeAll();
        tfUsername.setText("");
        pfPassword.setText("");
        lblStatus.setText("");
        add(loginPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    //Populates users profile card with balance, level, and name
    private void updateProfilePanel(JPanel panel) {
        panel.removeAll();
        try {
            ResultSet rs = bl.getUserInfo(currentUser);
            if (rs.next()) {
                String name = rs.getString("username");
                int level = rs.getInt("level");
                double bal = rs.getDouble("balance");
    
                panel.add(new JLabel("Username: " + name));
                panel.add(new JLabel("Level: " + level));
                panel.add(new JLabel("Balance: " + bal + " credits"));
            }
        } catch (Exception e) {
            panel.add(new JLabel("Error loading profile."));
        }
        panel.revalidate();
        panel.repaint();
    }
            
    //Farming feature to gain credits by clicking on screen
    private void enterFarmMode(String username) {
        getContentPane()
        .removeAll();

        JPanel farmPanel = new JPanel(new BorderLayout());
        farmPanel.setBackground(new Color(52, 73, 94));

        JLabel lblCoins = new JLabel("Total Coins Earned: 0", SwingConstants.CENTER);
        lblCoins.setFont(new Font("Arial", Font.BOLD, 16));
        lblCoins.setForeground(Color.WHITE);
        farmPanel.add(lblCoins, BorderLayout.NORTH);

        JButton btnClickEnemy = new JButton(" Click to Farm Coins");
        btnClickEnemy.setFont(new Font("Arial", Font.BOLD, 20));
        farmPanel.add(btnClickEnemy, BorderLayout.CENTER);

        JButton btnReturn = new JButton("Return to Profile");
        farmPanel.add(btnReturn, BorderLayout.SOUTH);

        final int[] totalEarned = { 0 };

        btnClickEnemy.addActionListener(e -> {
            int earned = (int) (Math.random() * 5) + 1; // 1 to 10 coins
            bl.addCoins(username, earned);
            totalEarned[0] += earned;
            lblCoins.setText("Total Coins Earned: " + totalEarned[0]);
        });

        btnReturn.addActionListener(e -> {
            getContentPane().removeAll();
            initClientView(username);
            revalidate();
            repaint();
        });

        add(farmPanel);
        revalidate();
        repaint();
    }

    //Initializes admin dashboard GUI with table view, backup, and user creation
    private void initAdminView() {
        adminPanel.removeAll();
        adminPanel.setLayout(new BorderLayout(10, 10));
        adminPanel.setBackground(Color.WHITE);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    
        //Top bar with status + logout
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        JLabel adminLabel = new JLabel(" Admin Dashboard");
        adminLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topBar.add(adminLabel, BorderLayout.WEST);
    
        JButton btnLogoutAdmin = new JButton();
        styleButton(btnLogoutAdmin, "LOG OUT");
        btnLogoutAdmin.addActionListener(e -> logout());
        topBar.add(btnLogoutAdmin, BorderLayout.EAST);
        adminPanel.add(topBar, BorderLayout.NORTH);
            
        // Sidebar: dropdown + backup + view table
        Box leftPanel = Box.createVerticalBox();
        leftPanel.setBackground(Color.WHITE);

        //Label
        JLabel lblSelect = new JLabel("Select Table:");
        lblSelect.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSelect.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Dropdown
        JComboBox<String> cbTableNames = new JComboBox<>();
        cbTableNames.setMaximumSize(new Dimension(180, 30));
        cbTableNames.setPreferredSize(new Dimension(180, 30));
        cbTableNames.setAlignmentX(Component.LEFT_ALIGNMENT);
        try {
            List<String> tables = bl.getAllTableNames();
            for (String table : tables) cbTableNames.addItem(table);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load table names");
        }

        //BACKUP button
        JButton btnBackup = new JButton();
        styleButton(btnBackup, "BACKUP DATABASE");
        btnBackup.setMaximumSize(new Dimension(180, 40));
        btnBackup.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBackup.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int option = fileChooser.showSaveDialog(this);
            if (option == JFileChooser.APPROVE_OPTION) {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (bl.createBackup(path)) {
                    JOptionPane.showMessageDialog(this, "Backup successful!");
                } else {
                    JOptionPane.showMessageDialog(this, "Backup failed");
                }
            }
        });

        //VIEW button
        JButton btnViewTable = new JButton();
        styleButton(btnViewTable, "VIEW TABLE");
        btnViewTable.setMaximumSize(new Dimension(180, 40));
        btnViewTable.setAlignmentX(Component.LEFT_ALIGNMENT);

        //Add all to left panel
        leftPanel.add(lblSelect);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        leftPanel.add(cbTableNames);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        leftPanel.add(btnBackup);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        leftPanel.add(btnViewTable);

        adminPanel.add(leftPanel, BorderLayout.WEST);

        JPanel tableViewPanel = new JPanel(new BorderLayout());
        tableViewPanel.setBackground(Color.WHITE);
        adminPanel.add(tableViewPanel, BorderLayout.CENTER);
    
        btnViewTable.addActionListener(e -> {
            String selectedTable = (String) cbTableNames.getSelectedItem();
            JTable table = bl.getTableAsJTable(selectedTable);
            if (table != null) {
                tableViewPanel.removeAll();
                JScrollPane scroll = new JScrollPane(table);
                tableViewPanel.add(scroll, BorderLayout.CENTER);
                tableViewPanel.revalidate();
                tableViewPanel.repaint();
            } else {
                tableViewPanel.removeAll();
                tableViewPanel.revalidate();
                tableViewPanel.repaint();
                JOptionPane.showMessageDialog(this, "Failed to fetch table");
            }
        });


        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New User"));
    
        JTextField tfNewUser = new JTextField();
        JTextField tfNewPass = new JTextField();
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"client", "admin"});
        JButton btnAddUser = new JButton();
        styleButton(btnAddUser, "ADD USER");
    
        formPanel.add(new JLabel("Username:"));
        formPanel.add(tfNewUser);
        formPanel.add(new JLabel("Password:"));
        formPanel.add(tfNewPass);
        formPanel.add(new JLabel("Role:"));
        formPanel.add(cbRole);
        formPanel.add(new JLabel()); // spacer
        formPanel.add(btnAddUser);
    
        btnAddUser.addActionListener(e -> {
            String username = tfNewUser.getText().trim();
            String password = tfNewPass.getText().trim();
            String role = (String) cbRole.getSelectedItem();
    
            if (bl.registerUser(username, password, role))
                JOptionPane.showMessageDialog(this, "User added");
            else
                JOptionPane.showMessageDialog(this, "Error adding user");
        });
    
        adminPanel.add(formPanel, BorderLayout.SOUTH);


        getContentPane().removeAll();
        add(adminPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }


    
    
        
    private void loadInventory(DefaultListModel<String> model, String username) {
        model.clear();
        try {
            ResultSet inv = bl.getInventory(username);
            while (inv != null && inv.next()) {
                String name = inv.getString("name");
                String desc = inv.getString("description");
                String time = inv.getString("purchase_date");
                model.addElement(name + " - " + desc + " (Bought: " + time + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
            
    //Initializes client dashboard with profile, inventory, shop, and friend list
    private void initClientView(String username) {
        clientPanel.removeAll();
        clientPanel.setLayout(new BorderLayout(10, 10));
        clientPanel.setBackground(Color.WHITE);
        clientPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel infoPanel = new JPanel(new GridLayout(4, 1));

    

            
        //  Friend Panel
        DefaultListModel<String> friendListModel = new DefaultListModel<>();
        try {
            ResultSet friends = bl.getFriendList(username);
            while (friends != null && friends.next()) {
                String name = friends.getString("username");
                int lvl = friends.getInt("level");
                friendListModel.addElement(name + " (Level " + lvl + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    
        JList<String> friendList = new JList<>(friendListModel);
        JScrollPane friendScroll = new JScrollPane(friendList);
        friendScroll.setBorder(BorderFactory.createTitledBorder("Friends"));
    
        JTextField tfFriendName = new JTextField();
        JButton btnAddFriend = new JButton();
        styleButton(btnAddFriend, "ADD");
    
        btnAddFriend.addActionListener(e -> {
            String friendName = tfFriendName.getText().trim();
            if (bl.addFriend(username, friendName)) {
                JOptionPane.showMessageDialog(this, "Friend added!");
                friendListModel.addElement(friendName + " (Level " + bl.getUserLevel(friendName) + ")");
                tfFriendName.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Could not add friend");
            }
        });
    
        JPanel friendBottom = new JPanel(new BorderLayout(10, 5));
        friendBottom.setBackground(Color.WHITE);
        friendBottom.add(tfFriendName, BorderLayout.CENTER);
        friendBottom.add(btnAddFriend, BorderLayout.EAST);
    
        JPanel friendPanel = new JPanel(new BorderLayout(10, 10));
        friendPanel.setBackground(Color.WHITE);
        friendPanel.setBorder(BorderFactory.createTitledBorder("Friends"));
        friendPanel.add(friendScroll, BorderLayout.CENTER);
        friendPanel.add(friendBottom, BorderLayout.SOUTH);
        friendPanel.setPreferredSize(new Dimension(200, 0)); // or 220, adjust as needed

    
        // Farm Mode Button
        JButton btnFarm = new JButton();
        styleButton(btnFarm, "FARM MODE");
        btnFarm.addActionListener(e -> enterFarmMode(username));

        // Left Sidebar (Friends + Farm)
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.add(friendPanel);
        leftPanel.add(Box.createRigidArea(new Dimension(10, 10)));
        leftPanel.add(btnFarm);


        // Inventory Panel
        DefaultListModel<String> inventoryModel = new DefaultListModel<>();
        loadInventory(inventoryModel, username);
        JList<String> inventoryList = new JList<>(inventoryModel);
        JScrollPane inventoryScroll = new JScrollPane(inventoryList);
        inventoryScroll.setBorder(BorderFactory.createTitledBorder("Inventory"));
    
        JButton btnRefresh = new JButton();
        styleButton(btnRefresh, "REFRESH");
        btnRefresh.addActionListener(e -> {
            loadInventory(inventoryModel, username);
            // lblBalance.setText("Current Balance: " + bl.getBalance(username) + " credits");
        });
    
        JPanel inventoryPanel = new JPanel(new BorderLayout(5, 5));
        inventoryPanel.setBackground(Color.WHITE);
        inventoryPanel.add(inventoryScroll, BorderLayout.CENTER);
        inventoryPanel.add(btnRefresh, BorderLayout.SOUTH);
    
        // Shop Panel
        DefaultListModel<String> itemListModel = new DefaultListModel<>();
        JList<String> itemList = new JList<>(itemListModel);
        JScrollPane shopScroll = new JScrollPane(itemList);
        shopScroll.setBorder(BorderFactory.createTitledBorder("Shop"));
    
        try {
            ResultSet rs = bl.getItems();
            while (rs != null && rs.next()) {
                int id = rs.getInt("item_id");
                String name = rs.getString("name");
                int cost = rs.getInt("price");
                String desc = rs.getString("description");
                itemListModel.addElement(id + " - " + name + " ($" + cost + "): " + desc);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JButton btnBuy = new JButton();
        styleButton(btnBuy, "BUY SELECTED");
        btnBuy.addActionListener(e -> {
            String selected = itemList.getSelectedValue();
            if (selected != null) {
                try {
                    int itemId = Integer.parseInt(selected.split(" - ")[0].trim());
                    int cost = Integer.parseInt(selected.split("\\$")[1].split("\\)")[0].trim());
                    
                    boolean success = bl.buyItem(username, itemId, cost);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Purchase successful!");
                        loadInventory(inventoryModel, username);
                        // lblBalance.setText("Current Balance: " + bl.getBalance(username) + " credits");
                        updateProfilePanel(infoPanel);
                    } else {
                        JOptionPane.showMessageDialog(this, "Insufficient balance to purchase item");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error processing purchase");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item to buy");
            }
        });
        
    
        JPanel shopPanel = new JPanel(new BorderLayout());
        shopPanel.setBackground(Color.WHITE);
        shopPanel.add(shopScroll, BorderLayout.CENTER);
        shopPanel.add(btnBuy, BorderLayout.SOUTH);
    

            

        profilePanel = new JPanel(new BorderLayout());
        profilePanel.setBackground(Color.WHITE);


        infoPanel.setBackground(Color.WHITE);
        updateProfilePanel(infoPanel);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);


        JButton btnOpenTransfer = new JButton();
        styleButton(btnOpenTransfer, "CREDIT TRANSFER");
        btnOpenTransfer.addActionListener(e -> {
            JTextField tfDest = new JTextField();
            JTextField tfAmount = new JTextField();

            JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
            panel.add(new JLabel("Recipient Username:"));
            panel.add(tfDest);
            panel.add(new JLabel("Amount:"));
            panel.add(tfAmount);

            int result = JOptionPane.showConfirmDialog(this, panel, "Transfer Credits", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    String dest = tfDest.getText().trim();
                    double amt = Double.parseDouble(tfAmount.getText());
                    boolean success = bl.transfer(username, dest, amt);
                    JOptionPane.showMessageDialog(this, success ? "Transfer successful!" : "Transfer failed");
                    updateProfilePanel(infoPanel);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Invalid input");
                }
            }
        });

        // Logout Button
        JButton btnLogoutTop = new JButton();
        styleButton(btnLogoutTop, "LOG OUT");
        btnLogoutTop.addActionListener(e -> logout());

        buttonPanel.add(btnOpenTransfer);
        buttonPanel.add(btnLogoutTop);


        profilePanel.add(infoPanel, BorderLayout.WEST);
        profilePanel.add(buttonPanel, BorderLayout.EAST);
        clientPanel.add(profilePanel, BorderLayout.NORTH);


        clientPanel.add(leftPanel, BorderLayout.WEST);
        clientPanel.add(shopPanel, BorderLayout.CENTER);
        clientPanel.add(inventoryPanel, BorderLayout.EAST);

        getContentPane().removeAll();
        add(clientPanel, BorderLayout.CENTER);
        revalidate();
        repaint();




    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(Group7PL::new);
    }
}
