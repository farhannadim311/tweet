/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Set;

import org.junit.Test;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;

public class ExtractTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2025-08-18T12:00:00Z");
    private static final Instant d4 = Instant.parse("2025-08-18T11:00:00Z");
    private static final Instant d5 = Instant.parse("2025-08-18T11:00:00Z");
    private static final Instant d6 = Instant.parse("2025-08-18T09:00:00Z"); 
    private static final Instant d7 = Instant.parse("2025-08-18T15:00:00Z"); 
    private static final Instant d8 = Instant.parse("2025-08-18T15:00:00Z"); 
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alice", "Lunch time update!", d3);
    private static final Tweet tweet4 = new Tweet(4, "bob", "Morning standup starting now.", d4);
    private static final Tweet tweet5 = new Tweet(5, "carol", "Also at the morning standup.", d5);
    private static final Tweet tweet6 = new Tweet(6, "dan", "early bird check-in", d6);
    private static final Tweet tweet7 = new Tweet(7, "erin", "wrapping up the day", d7);
    private static final Tweet tweet8 = new Tweet(8, "frank", "same time as erin", d8);
    private static final Tweet tweet9 = new Tweet(9, "gina", "all same time", d8);
    private static final Tweet tweet10 = new Tweet(10, "hank", "still same time", d8);
    private static final Tweet tweet11 = new Tweet(11, "ivy", "yep, same time", d8);
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        
        
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanTwoTweetsUnsorted() {
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet1));
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end", d2, timespan.getEnd());	
    	}
    
    @Test
    public void testGetTimespanOneTweet() {
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
    	
    	assertEquals("expected start", d1, timespan.getStart());
    	assertEquals("expected end" , d1, timespan.getEnd());
    }
    
    @Test
    public void testGetTimeSpanUnsorted() {
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet3, tweet4, tweet5));
    	
    	assertEquals("expected start", d4, timespan.getStart());
    	assertEquals("expected end" , d3, timespan.getEnd());
    }
   
    @Test
    public void testGetTimespanDuplicateLatest() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet6, tweet7, tweet8));

        assertEquals("expected start", d6, timespan.getStart());
        assertEquals("expected end", d7, timespan.getEnd());
    }
    
    
    @Test
    public void testTimeSpanUnchanged() {
    	List<Tweet> original = Arrays.asList(tweet1, tweet2, tweet3);
    	List<Tweet> copy = new ArrayList<>(original);
    	Timespan timespan = Extract.getTimespan(original);
    	assertEquals("list should not be modified", copy, original);
    }
    
    @Test
    public void testTimeSpanSame() {
    	Timespan timespan = Extract.getTimespan(Arrays.asList(tweet9, tweet10, tweet11));
    	assertEquals("expected start", d8, timespan.getStart());
    	assertEquals("expected end", d8, timespan.getEnd());
    }
    
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
    
    private static final Tweet tw1 = new Tweet(12, "martin", "Shoutout to (@Bob) for fixing the build", d1);
    private static final Tweet tw2 = new Tweet(13, "pocket", "Thanks @Alice and (@Julie)!", d1);
    private static final Tweet tw3 = new Tweet(14, "david", "Contact us at bitdiddle@mit.edu for info", d1);
    private static final Tweet tw4 = new Tweet(15, "susan", "Big thanks to @Alice for the help. Also, @Alice saved the day again!", d1);
    
    @Test
    public void testGetMentionedUsersBaseCase() {
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tw1));
    	Set<String> result = new HashSet<>();
    	result.add("bob");
    	assertEquals(result, mentionedUsers);	
    }
    @Test
    public void testGetMentionedMultipleUsers() {
    	Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tw1, tw2));
    	Set<String> result = new HashSet<>();
    	result.add("bob");
    	result.add("alice");
    	result.add("julie");
    	assertEquals(result, mentionedUsers);
    }
    @Test
    public void testGetMentionedUsersEmailAddress() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tw3));
        Set<String> result = new HashSet<>(); // expect empty, no mentions
        assertEquals(result, mentionedUsers);
    }
    @Test
    public void testGetMentionedUsersDuplicateMentions() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tw4));
        Set<String> result = Set.of("alice");
        assertEquals(result, mentionedUsers);
    }
    
    
    
    /*
     * Warning: all the tests you write here must be runnable against any
     * Extract class that follows the spec. It will be run against several staff
     * implementations of Extract, which will be done by overwriting
     * (temporarily) your version of Extract with the staff's version.
     * DO NOT strengthen the spec of Extract or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Extract, because that means you're testing a
     * stronger spec than Extract says. If you need such helper methods, define
     * them in a different class. If you only need them in this test class, then
     * keep them in this test class.
     */

}
