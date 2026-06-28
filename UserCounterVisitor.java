public class UserCounterVisitor implements UserControlVisitor{
    private int userCount = 0;

    @Override
    public void visitUser(User user){ // Increment the user count for each user
        userCount++;
    }

    @Override
    public void visitGroup(UserGroup group){ // Send the users of each group to the vistUser method
        for(UserControl groupMember : group.getMembers()){
            groupMember.accept(this);
        }
    }

    public int getUserCount(){ // Return total count
        return userCount;
    }
    
}
