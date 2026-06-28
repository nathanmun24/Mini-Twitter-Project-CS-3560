public class PositiveCounterVisitor implements UserControlVisitor{
    private int positiveTweetCounter = 0;
    private int amountOfTweets = 0;
    private String[] positiveWords = {"good", "great", "amazing", "happy", "nice", "congratulations", "ate", "fire", "gas", "extraordinary"}; // Few custom positive terms, even added some Gen Z terms in there

    @Override
    public void visitUser(User user){
        for(String tweet : user.getPosts()){
            amountOfTweets++; // Increment the amount of tweets for each tweet

            boolean positiveTweet = false;

            for(String word : positiveWords){ // Look through my list of positive words
                if(tweet.toLowerCase().contains(word)){ // If a positive word exists in the tweet then mark it as a positive tweet
                    positiveTweet = true;
                    break;
                }
            }

            if(positiveTweet){ // If it is a positive tweet then increment the positive tweet counter
                positiveTweetCounter++;
            }
        }
    }

    @Override
    public void visitGroup(UserGroup group){ // Send the group members to the visitUser if the member is a user
        for(UserControl groupMember : group.getMembers()){
            groupMember.accept(this);
        }
    }

    public int positiveTweetPercentage(){ // Send back the percentage of positive tweets
        if(amountOfTweets == 0){
            return 0;
        }
        
        return (int)(((double) positiveTweetCounter / amountOfTweets) * 100);
    }
    
}
