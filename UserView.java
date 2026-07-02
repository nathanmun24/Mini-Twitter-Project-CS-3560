import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Date; // Using this to change the update and creation times to be readable

public class UserView extends JFrame implements Observer{
    
private User user; // User to view
private AdminControlPanel admin; // Used for lookup of user

// Java swing objects
private JTextField tweetsField;
private JTextField followUser;
private JTextArea tweet;
private JPanel mainPanel;
private JTextArea following;

private JLabel creationTimeLabel;
private JLabel updatedTimeLabel;

public UserView(User user, AdminControlPanel admin){
    this.user = user;
    this.admin = admin;
    user.attach(this); // Add this window as an observer to the user

    setTitle(user.getId() + " User View");
    setSize(515, 650);
    setResizable(false);
    setLayout(null);
    initializeBackground();

    // Labels for both time creation and updated times, using the date import to make the time more readable
    creationTimeLabel = new JLabel("Time created - " + new Date(user.getTimeCreated()));
    creationTimeLabel.setBounds(10,580,450,20);
    creationTimeLabel.setForeground(Color.WHITE);
    mainPanel.add(creationTimeLabel);

    updatedTimeLabel = new JLabel("Last Update - " + new Date(user.getLastUpdateTime()));
    updatedTimeLabel.setBounds(10, 560, 450, 20);
    updatedTimeLabel.setForeground(Color.WHITE);
    mainPanel.add(updatedTimeLabel);


    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Closes upon exit of tab
    addWindowListener(new WindowAdapter(){
        @Override
        public void windowClosing(WindowEvent e){ // When the window is closed the user is remove from the observers
            user.detach(UserView.this);
        }
    });

    tweetsField = new JTextField(); // Text area for tweets
    tweetsField.setBounds(10, 275, 400, 40);
    mainPanel.add(tweetsField);

    JLabel postTweet = new JLabel("Enter Tweet Post");
    postTweet.setBounds(10, 250, 180, 20);
    postTweet.setForeground(Color.WHITE);
    mainPanel.add(postTweet);

    JButton post = new JButton("Post Tweet"); // Button to submit post
    post.setBounds(410, 275, 90, 40);
    mainPanel.add(post);

     // Gives functionality to the button
    post.addActionListener(e -> {
        String message = tweetsField.getText().trim();

        if(!message.isEmpty()){
            user.postTweet(message); // Puts tweet in user tweet database
            tweetsField.setText(""); // Clears the input
            refreshTweets(); // Refreshes to update the display
        }
        else{
            JOptionPane.showMessageDialog(this, "Cannot post empty tweet.");
            return;
        }
    });

    JLabel feed = new JLabel("Twitter Feed");
    feed.setBounds(10, 325, 180, 20);
    feed.setForeground(Color.WHITE);
    mainPanel.add(feed);

    tweet = new JTextArea(); // This is where tweets will be displayed
    tweet.setEditable(false); // Cannot be edited

    JScrollPane feedScrollable = new JScrollPane(tweet);
    feedScrollable.setBounds(10,350,475,200);
    mainPanel.add(feedScrollable);

    JLabel followingLabel = new JLabel("Users Following");
    followingLabel.setBounds(10, 95, 180, 20);
    followingLabel.setForeground(Color.WHITE);
    mainPanel.add(followingLabel);

    following = new JTextArea();
    following.setEditable(false);

    JScrollPane followScrollable = new JScrollPane(following);
    followScrollable.setBounds(10,120,475,120);
    mainPanel.add(followScrollable);

    followUser = new JTextField();
    followUser.setBounds(10, 30, 400, 40);
    mainPanel.add(followUser);


    JButton followButton = new JButton("Follow User");
    followButton.setBounds(410, 30, 90, 40);
    mainPanel.add(followButton);

    // Gives the follow button functionality
    followButton.addActionListener(e ->{
        String userId = followUser.getText().trim();

        if(userId.isEmpty()){
            JOptionPane.showMessageDialog(this, "Enter User Id");
            return;
        }

        User userTarget = admin.getUser(userId); // Get the user

        if(userTarget == null){
            JOptionPane.showMessageDialog(this, "No Such User."); // User doesnt exist
            return;
        }

        if(userTarget == user){
            JOptionPane.showMessageDialog(this, "Cannot Follow Yourself.");
            return;
        }

        if(user.getFollowing().contains(userTarget)){
            JOptionPane.showMessageDialog(this, "Already Following.");
            return;
        }

        user.follow(userTarget.getId());

        followUser.setText("");

        refreshFollowing();
    });

    JLabel followId = new JLabel("User ID");
    followId.setBounds(10, 5, 180, 20);
    followId.setForeground(Color.WHITE);
    mainPanel.add(followId);

    refreshTweets();
    refreshFollowing();
    setVisible(true);
}

private void initializeBackground(){
    mainPanel = new JPanel();
    mainPanel.setLayout(null);
    mainPanel.setBackground(Color.BLACK);
    setContentPane(mainPanel);

}

private void refreshTweets(){
    tweet.setText("");

    for(String message : user.getFeed()){
        tweet.append(message + "\n");
    }
}

private void refreshFollowing(){
    following.setText("");

    for(User userFollowed : user.getFollowing()){
        following.append("- " + userFollowed.getId() + "\n");
    }
}

@Override
public void update(){
    updatedTimeLabel.setText("Last Update - " + new Date(user.getLastUpdateTime())); // Update the time
    refreshFollowing();
    refreshTweets();
}

}
