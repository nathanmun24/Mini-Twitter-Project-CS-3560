public abstract class UserControl {
    private String id;

    public UserControl(String id){
        this.id = id;
    }

    public String getId(){
        return id;
    }

    public UserControl getUserObject(){
        return this;
    }

    public abstract void accept(UserControlVisitor visitor);
}
