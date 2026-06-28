
public class TweetCounterVisitor implements UserControlVisitor{
    private int tweetCount = 0;

    @Override
    public void visitUser(User user){
        tweetCount += user.getPosts().size(); // Add the amount of tweets of that user to the tweetCount total
    }

    @Override
    public void visitGroup(UserGroup group){ // If a group is given from the root, then it will send all its member to the visitUser method to count said users amount of tweets
        for(UserControl groupMember : group.getMembers()){
            groupMember.accept(this);
        }
        }

    public int getTweetCount(){
        return tweetCount;
    }

    }
