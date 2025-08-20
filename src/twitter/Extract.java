/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.util.List;
import java.util.Set;
import java.time.Instant;
import java.util.HashSet;

/**
 * Extract consists of methods that extract information from a list of tweets.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
    	if (tweets.size() == 1) {
    		Instant time = tweets.get(0).getTimestamp();
    		return new Timespan(time, time);
    	}
    	Instant start = Instant.MAX;
    	Instant end = Instant.MIN;
    	
        for (Tweet tweet: tweets) {
        	Instant time = tweet.getTimestamp();
        	if(time.isBefore(start)) {
        		start = time;	
        	}
        	if(time.isAfter(end)) {
        		end = time;
        	}
        }
        Timespan t = new Timespan(start, end);
        return t;
    }

    /**
     * Get usernames mentioned in a list of tweets.
     * 
     * @param tweets
     *            list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets.
     *         A username-mention is "@" followed by a Twitter username (as
     *         defined by Tweet.getAuthor()'s spec).
     *         The username-mention cannot be immediately preceded or followed by any
     *         character valid in a Twitter username.
     *         For this reason, an email address like bitdiddle@mit.edu does NOT 
     *         contain a mention of the username mit.
     *         Twitter usernames are case-insensitive, and the returned set may
     *         include a username at most once.
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
    	Set<String> result = new HashSet<>();
    	for(Tweet tweet: tweets) {
    		String text = tweet.getText();
    		int n = text.length();
    		for (int i = 0; i < n; i++) {
    			if(text.charAt(i) == '@') {
    				if(i > 0  && isValidTweetChar(text.charAt(i - 1))){
    					continue;    					
    				}		
    				int j = i + 1;
    				StringBuilder sb = new StringBuilder();
    				while(j < n && isValidTweetChar(text.charAt(j))) {
    					sb.append(text.charAt(j));
    					j++;
    				}
    				if(sb.length() > 0) {
    					result.add(sb.toString().toLowerCase());
    				}
    				i = j - 1;
    			}
    		}
    		}
    	return result;	
    	}	
   
    
    
    public static boolean isValidTweetChar(char c) {
    	if(Character.isLetter(c) || Character.isDigit(c) || c == '_' || c == '@') {
    		return true;
    	}
    	return false;
    	
    }
    
    

}
