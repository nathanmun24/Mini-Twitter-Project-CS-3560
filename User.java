import java.util.HashSet;
import java.util.ArrayList;
public class User extends UserControl implements Subject {
    private HashSet<User> followers; // Chose hashset as it doesnt allow duplicates
    private HashSet<User> following;
    private ArrayList<String> posts; // This is for posts
    private ArrayList<String> feed;
    private ArrayList<Observer> observers;

    public User(String id){ // Instantiates the list of followers and following
        super(id);
        followers = new HashSet<>();
        following = new HashSet<>();
        posts = new ArrayList<>();
        feed = new ArrayList<>();
        observers = new ArrayList<>();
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
        notifyObserver();
    }

    public void postTweet(String tweet){ // To post a tweet to feed
        posts.add(tweet);

        String post = getId() + "- " + tweet;
        feed.add(post);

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
