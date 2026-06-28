public interface UserControlVisitor {
    public void visitUser(User user); // Visit for the User objects
    public void visitGroup(UserGroup group); // Visit for the UserGroup objects
}
