public class GroupCounterVisitor implements UserControlVisitor{

    private int groupCount = 0;

    @Override
    public void visitUser(User user){ // This method doesn't need to do anything in this case, still want to uphold the visitor pattern for these admin control panel
    }

    @Override
    public void visitGroup(UserGroup group){ // Count each group, if it is a member it will be sent to the other method vistUser which doesnt do anything
        groupCount++;

        for(UserControl groupMember : group.getMembers()){
            groupMember.accept(this);
        }
    }

    public int getGroupCount(){ // Return the amount of groups
        return groupCount;
    }

}
