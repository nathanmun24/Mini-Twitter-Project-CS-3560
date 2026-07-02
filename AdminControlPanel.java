import java.util.HashSet;
import javax.swing.*;
import java.awt.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AdminControlPanel extends JFrame{ // Implements Singelton and manages all users and groups
    private static AdminControlPanel admin;
    protected HashSet<User> users; // Database of users
    protected HashSet<UserGroup> groups; // Database of groups
    private UserGroup root;

    // Variables for java swing gui
    private JTextField userIDField;
    private JTextField groupIDField;
    private JButton addUserButton;
    private JButton addGroupButton;
    private JButton userViewButton;
    private JButton userTotalButton;
    private JButton groupTotalButton;
    private JButton tweetTotalButton;
    private JButton positiveButton;
    private JButton verifyUsersId; // Verify the IDs of users if there meet specified criteria
    private JButton lastUpdatedButton; // Finds the user who made the last update

    private JTree tree;

    private DefaultMutableTreeNode rootNode;
    private DefaultTreeModel treeModel;
    private JPanel mainPanel;
    private JLabel title;



    private AdminControlPanel(){ // To incorporate the Singleton design pattern, initializes the GUI
        users = new HashSet<>();
        groups = new HashSet<>();
        root = new UserGroup("Root");

        initializeFrame(); // Helper method to not clutter up the constructor too much
        setBackground();
        initializeButtons();
        setVisible(true);

    }

    private void initializeFrame(){

        setTitle("Admin Control Panel"); // Title of the JFrame
        setSize(1000, 700); // The size of the JFrame
        setResizable(false); // Don't allow resize to make background less complicated
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close when the application is exited

        ImageIcon image = new ImageIcon("FakeTwitterLogo.jpg"); // Fake twitter logo I thought would be cool
        setIconImage(image.getImage()); // Sets the icon to the fake twitter logo I chose
    }

    private void setBackground(){ // Setting the background as black using a label
       
       mainPanel = new JPanel(); // The main panel for the admin gui
       mainPanel.setLayout(null);
       mainPanel.setBackground(Color.BLACK); // Make the background of the panel black
       title = new JLabel("Admin Control Panel");
       title.setBounds(300,0,500,70);
       title.setForeground(Color.WHITE); // Make the text white
       title.setFont(new Font("MV Boli", Font.PLAIN, 40)); // Set the font and size of text
       mainPanel.add(title);

       setContentPane(mainPanel);
       
    }

    private void initializeButtons(){ // Initial the buttons and functions of the admin control panel
        rootNode = new DefaultMutableTreeNode(root);
        treeModel = new DefaultTreeModel(rootNode);

        tree = new JTree(treeModel); // Initialize the tree with treeModel

        JScrollPane treeScroll = new JScrollPane(tree); // Add scrolling for the tree
        treeScroll.setBounds(20, 90, 500, 550);

        mainPanel.add(treeScroll);

        JLabel userLabel = new JLabel("User ID"); // Text for the Add User button
        userLabel.setBounds(555, 90, 180, 20);
        userLabel.setForeground(Color.WHITE); // The color of the text
        mainPanel.add(userLabel);

        userIDField = new JTextField(); // Text field for the Add User button
        userIDField.setBounds(550, 110, 180, 30);
        mainPanel.add(userIDField);

        addUserButton = new JButton("Add User");
        addUserButton.setBounds(730, 110, 180, 30);
        mainPanel.add(addUserButton);

        // Gives functionality to the addUserButton, handles the creation of a new User and puts into selected group
        addUserButton.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent event){

                String id = userIDField.getText().trim(); // This gets the text from the text box and removes the spaces

                if(id.isEmpty()){
                    JOptionPane.showMessageDialog(null, "Enter a User ID."); // This displays if nothing was entered
                    return; // Stops the rest of the code
                }

                if(getUser(id) != null){
                    JOptionPane.showMessageDialog(null, "ID is taken."); // Shown if the ID already exists
                    return;
                }

                // This gets the selected node from the JTree
                DefaultMutableTreeNode selected = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent(); // This holds the object selected in the group, so a user can be added to an existing group if needed

                if(selected == null){ // If no gorup is selected then just add the user to the root
                    selected = rootNode;
                }

                // Gets UserControl object from the tree node
                UserControl selectedObject = (UserControl) selected.getUserObject();

                if(!(selectedObject instanceof UserGroup)){ // Only allows a group to be selected
                    return;
                }

                User user = new User(id); // Creates the new user
                users.add(user);
                ((UserGroup) selectedObject).add(user);
                rebuildTree(); // Updates the tree so the new user can appear

                userIDField.setText(""); // Clears the text field
            }
        });

        JLabel groupLabel = new JLabel("Group ID"); // Text prompt for the add group button
        groupLabel.setBounds(555, 145, 180, 20);
        groupLabel.setForeground(Color.WHITE);
        mainPanel.add(groupLabel);

        addGroupButton = new JButton("Add Group");
        addGroupButton.setBounds(730, 165, 180, 30);
        mainPanel.add(addGroupButton);

        addGroupButton.addActionListener(new ActionListener(){ // Creates a new group and can add into other groups
            @Override
            public void actionPerformed(ActionEvent event){
                DefaultMutableTreeNode selected = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent(); // Doesnt matter if it is a group or user

                String id = groupIDField.getText().trim(); // This gets the text from the text box and removes the spaces

                if(selected == null){
                    selected = rootNode;
                }

                // Gets the UserControl object from the tree
                UserControl selectedObject = (UserControl) selected.getUserObject();

                if(!(selectedObject instanceof UserGroup)){
                    JOptionPane.showMessageDialog(null, "Select a group.");
                    return;
                }

                UserGroup parentNode = (UserGroup) selectedObject; // Either a selected group or the root

                UserGroup group = new UserGroup(id); // Create the group object
                groups.add(group); // Add to group data base

                parentNode.add(group); // Add the group to the parent node
                rebuildTree(); // Rebuilds the tree
                groupIDField.setText(""); // Clears the text box
            }
        });

        groupIDField = new JTextField();
        groupIDField.setBounds(550, 165, 180, 30);
        mainPanel.add(groupIDField);


        userTotalButton = new JButton("Show User Total");
        userTotalButton.setBounds(550, 430, 180, 50);
        mainPanel.add(userTotalButton);

        // Shows the total amount of users in root
        userTotalButton.addActionListener(e ->{
            UserCounterVisitor visitor = new UserCounterVisitor();

            root.accept(visitor);

            JOptionPane.showMessageDialog(null, "Total Users - " + visitor.getUserCount());
        });

        groupTotalButton = new JButton("Show Group Total");
        groupTotalButton.setBounds(730, 430, 180, 50);
        mainPanel.add(groupTotalButton);

        groupTotalButton.addActionListener(e ->{
            GroupCounterVisitor visitor = new GroupCounterVisitor();

            root.accept(visitor);

            JOptionPane.showMessageDialog(null, "Total Groups - " + visitor.getGroupCount());
        });

        tweetTotalButton = new JButton("Show Message Total");
        tweetTotalButton.setBounds(550, 565, 180, 50);
        mainPanel.add(tweetTotalButton);

        // Displays the amount of tweets
        tweetTotalButton.addActionListener(e ->{
            TweetCounterVisitor visitor = new TweetCounterVisitor();

            root.accept(visitor);

            JOptionPane.showMessageDialog(null, "Total Tweets: " + visitor.getTweetCount());
        });

        positiveButton = new JButton("Show Positive Percentage");
        positiveButton.setBounds(730, 565, 180, 50);
        mainPanel.add(positiveButton);

        // Displays the percentage of positive tweets
        positiveButton.addActionListener(e ->{
            PositiveCounterVisitor visitor = new PositiveCounterVisitor();

            root.accept(visitor);

            JOptionPane.showMessageDialog(null, "Positive Tweets Percentage: " + visitor.positiveTweetPercentage() + "%");
        });

        userViewButton = new JButton("User View");
        userViewButton.setBounds(550, 360, 360, 50);
        mainPanel.add(userViewButton);
        userViewButton.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent event){
                DefaultMutableTreeNode selected = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent(); // The last user selected in the user root page

                if(selected == null){
                    JOptionPane.showMessageDialog(null, "No user selected");
                    return;
                }

                Object user = selected.getUserObject(); // The stored object

                if(!(user instanceof User)){ // Must be a user to go to user view
                    JOptionPane.showMessageDialog(null, "Must be a user not group");
                    return;
                }

                
                User selectedUser = (User) user;
                // Opens the user view
                new UserView(selectedUser, AdminControlPanel.getInstance());
            }
        });

        verifyUsersId = new JButton("Verify User IDs");
        verifyUsersId.setBounds(550, 500, 180,50);
        mainPanel.add(verifyUsersId);

        verifyUsersId.addActionListener(e ->{
            boolean validId = true;
            String message;

            HashSet<String> ids = new HashSet<>(); // This is to check duplciates

            for(User user : users){
                if(user.getId().contains(" ") || !ids.add(user.getId())){ // If there is a space or duplicate ID then it is not valid
                    validId = false;
                }
            }

            for(UserGroup group : groups){
                if(group.getId().contains(" ") || !ids.add(group.getId())){ // If there is a space or duplicate ID then it is not valid
                    validId = false;
                }
            }

            if(validId){
                message = "Valid Ids";
            }
            else{
                message = "Invalid Ids";
            }
            

            JOptionPane.showMessageDialog(null, message);

        });

        lastUpdatedButton = new JButton("Last Updated User");
        lastUpdatedButton.setBounds(730, 500, 180, 50);
        mainPanel.add(lastUpdatedButton);

        lastUpdatedButton.addActionListener(e ->{
            User lastUpdated = null;

            for(User user : users){
                if(lastUpdated == null || user.getLastUpdateTime() > lastUpdated.getLastUpdateTime()){ // Replace the lastUpdated until the most recent is found
                    lastUpdated = user;
                }
            }

            if(lastUpdated != null){
                JOptionPane.showMessageDialog(null, "Last Updated User - " + lastUpdated.getId());
            }
        });
    }

    public static AdminControlPanel getInstance(){ // This method is so only one AdminControlPanel object is created and used
        if(admin == null){
            admin = new AdminControlPanel();
        }

        return admin; // The AdminControlPanel object to be used
    }

    public void addUser(User user){
        users.add(user); // Add user to the database of users
        root.add(user); // Add user to the root
    }

    public void addGroup(UserGroup userGroup){
        groups.add(userGroup); // Add group  to the data base of groups
        root.add(userGroup); // Add group to the root
    }

    public User getUser(String userID){
        User user = null;

        for(User eachUser : users){ // Search through the database of users and return the user if found
            if(eachUser.getId().equals(userID)){
                user = eachUser;
            }
        }

        return user;
    }

    public UserGroup getUserGroup(String userID){
        UserGroup user = null;

        for(UserGroup eachUser : groups){ // Search through the database of users and return the user if found
            if(eachUser.getId().equals(userID)){
                user = eachUser;
            }
        }

        return user;
    }

    public UserGroup getRoot(){
        return root;
    }

    public void rebuildTree(){
        rootNode.removeAllChildren(); // Removes all the children of the root

        buildTree(root, rootNode);

        treeModel.reload();
    }

    // Helper method to rebuild the tree
    private void buildTree(UserControl user, DefaultMutableTreeNode node){
        if(user instanceof UserGroup){ // Goes deeper if the user is a group
            UserGroup group = (UserGroup) user;

            for(UserControl member : group.getMembers()){
            DefaultMutableTreeNode child = new DefaultMutableTreeNode(member);
            node.add(child); // Attaches the child node to the current node

            buildTree(member, child); // Recursive call
            }

        }
    }

}
