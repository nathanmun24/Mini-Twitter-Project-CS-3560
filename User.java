import java.util.HashSet;
import java.util.ArrayList;


public class User extends UserControl implements Subject {
    private HashSet<User> followers; // Chose hashset as it doesnt allow duplicates
    private HashSet<User> following;
    private ArrayList<String> posts; // This is for posts
    private ArrayList<String> feed;
    private ArrayList<Observer> observers;

    private long timeCreated; // Time of user creation
    private long lastUpdate; // Last updated time

    public User(String id){ // Instantiates the list of followers and following
        super(id);
        followers = new HashSet<>();
        following = new HashSet<>();
        posts = new ArrayList<>();
        feed = new ArrayList<>();
        observers = new ArrayList<>();

        timeCreated = System.currentTimeMillis(); // The time the user was created
        lastUpdate = timeCreated; // Start it off at the time it was created
    }

    public long getTimeCreated(){ // Get the time the user was created
        return timeCreated;
    }

    public long getLastUpdateTime(){ // Return the last updated time
        return lastUpdate;
    }

    public void setLastUpdateTime(long time){ // Set a newer update time
        lastUpdate = time;
    }

    public void addFollower(User user){ // Helper method to add a follower to the HashSet
        followers.add(user);
    }

    public void addFollowing(User user){ // Helper method to add to the following HashSet
        following.add(user);
    }

    public void follow(String userToFollow){ // Method to follow anoter user from the database of users
        User user = AdminControlPanel.getInstance().getUser(userToFollow); // Gets the target from the AdminControlPanel data

        if(user == null || user == this){
            return;
        }

        if(user != null && user != this){
            user.addFollower(this);
            addFollowing(user);
        }

        for(String post : user.getPosts()){
            feed.add(user.getId() + ": " + post);
        }

        notifyObserver();
        }

    public ArrayList<String> getPosts(){
        return posts;
    }

    public HashSet<User> getFollowing(){
        return following;
    }

    public void recieveTweet(String message){
        feed.add(message);
        lastUpdate = System.currentTimeMillis(); // Update the time updated

        notifyObserver();
    }

    public void postTweet(String tweet){ // To post a tweet to feed
        posts.add(tweet);

        String post = getId() + "- " + tweet;
        feed.add(post);

        lastUpdate = System.currentTimeMillis(); // Update the time updated

        for(User follower : followers){
            follower.recieveTweet(post);
        }

        notifyObserver();
    }

    public ArrayList<String> getFeed(){
        return feed;
    }

    @Override
    public void accept(UserControlVisitor visitor){ // Visit itself for the Visitor pattern
        visitor.visitUser(this);
    }

    @Override
    public String toString(){
        return getId(); // Printing the object shows the ID
    }

    @Override
    public void attach(Observer observer){
        observers.add(observer);
    }

    @Override
    public void detach(Observer observer){
        observers.remove(observer);
    }
    
    @Override
    public void notifyObserver(){ // This is to notify all the UserView windows so the UI can get refreshed
        for(Observer observer : observers){
            observer.update();
        }
    }



    }
