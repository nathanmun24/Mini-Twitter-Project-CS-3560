import java.util.ArrayList;

public class UserGroup extends UserControl {
    private ArrayList<UserControl> groupMembers; // List to hold all he group members
    private long timeCreated; // Time group was created

    public UserGroup(String id){
        super(id);
        timeCreated = System.currentTimeMillis(); // Set the time created
        groupMembers = new ArrayList<>();
    }

    public long getTimeCreated(){ // Getter for timeCreated
        return timeCreated;
    }

    public void add(UserControl userOrGroup){ // Add a user to a group, cannot add the same user more than once
        if(groupMembers.contains(userOrGroup)){
            throw new RuntimeException("User alreaded added");
        }

        groupMembers.add(userOrGroup);
    }

    public ArrayList<UserControl> getMembers(){
        return groupMembers;
    }

    @Override
    public void accept(UserControlVisitor visitor){ // Visit itself for the visitor design pattern
        visitor.visitGroup(this);
    }

    @Override
    public String toString(){
        return getId(); // Printing the object shows the id
    }
}
