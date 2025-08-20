/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import org.junit.Test;

public class FilterTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "is it reasonable to talk about so much?", d1);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testWrittenByMultipleTweetsSingleResult() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }
    @Test
    public void testWrittenByMultipleTweetsMultipleResults() {
    	List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
    	assertEquals("size not equal", 2, writtenBy.size());
    	List<Tweet> result = Arrays.asList(tweet1, tweet3);
    	assertEquals("answer is wrong", result, writtenBy);
    }
    
    @Test
    public void testWrittenByNoResults() {
    	List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "David");
    	assertEquals("Expected zero size", 0 , writtenBy.size());
    }
    @Test
    public void testWrittenByPreservesOrderNonAdjacent() {
        // Order should be preserved even when matches are non-adjacent
        List<Tweet> input = Arrays.asList(tweet3, tweet2, tweet1); // alyssa, bbitdiddle, alyssa
        List<Tweet> writtenBy = Filter.writtenBy(input, "alyssa");
        List<Tweet> expected = Arrays.asList(tweet3, tweet1); // same relative order as input
        assertEquals(expected, writtenBy);
    }

    @Test
    public void testWrittenByCaseInsensitiveQuery() {
        // Assuming Tweet.getAuthor() is lowercased, the query should be case-insensitive
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "Alyssa");
        List<Tweet> expected = Arrays.asList(tweet1, tweet3);
        assertEquals(expected, writtenBy);
    }

    @Test
    public void testWrittenByLookalikeUsernamesDoNotMatch() {
        // Similar names (alyssa_, alyssa1) must NOT match "alyssa"
        Tweet t4 = new Tweet(4, "alyssa_", "similar but not same", d1);
        Tweet t5 = new Tweet(5, "alyssa1", "also not same", d1);
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, t4, t5, tweet3), "alyssa");
        List<Tweet> expected = Arrays.asList(tweet1, tweet3);
        assertEquals(expected, writtenBy);
    }

    @Test
    public void testWrittenByInputListNotModified() {
        List<Tweet> original = new ArrayList<>(Arrays.asList(tweet1, tweet2, tweet3));
        List<Tweet> snapshot = new ArrayList<>(original);
        Filter.writtenBy(original, "alyssa");
        assertEquals("input list must not be modified", snapshot, original);
    }

    @Test
    public void testWrittenByEmptyInput() {
        List<Tweet> writtenBy = Filter.writtenBy(new ArrayList<>(), "alyssa");
        assertTrue("expected empty result for empty input", writtenBy.isEmpty());
    }

    @Test
    public void testWrittenByUsernameWithDigitsAndUnderscore() {
        Tweet u1 = new Tweet(6, "user_42", "ping", d1);
        Tweet u2 = new Tweet(7, "user_42", "pong", d2);
        Tweet other = new Tweet(8, "user42", "different user", d1);
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(u1, other, u2), "User_42"); // case-insensitive
        List<Tweet> expected = Arrays.asList(u1, u2);
        assertEquals(expected, writtenBy);
    }
    
    @Test
    public void testInTimespanMultipleTweetsMultipleResults() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
        
        assertFalse("expected non-empty list", inTimespan.isEmpty());
        assertTrue("expected list to contain tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
    }
    
    @Test
    public void testInTimespanNoResults() {
    	Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
    	Instant testEnd = Instant.parse("2016-02-17T09:30:00Z");
    	List <Tweet> inTimeSpan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
    	assertTrue("expected empty list", inTimeSpan.isEmpty());		
    }
    
    @Test
    public void testInTimeMultipleTweetSingleResult() {
        Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
        Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
        Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

        Tweet tweet1 = new Tweet(1, "alyssa", "first tweet", d1);
        Tweet tweet2 = new Tweet(2, "bob", "second tweet", d2);
        Tweet tweet3 = new Tweet(3, "charlie", "third tweet", d3);

        Timespan span = new Timespan(d1, d1);  
        List<Tweet> inTime = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);

        assertEquals("expected 1 tweet in timespan", 1, inTime.size());
        assertTrue("expected tweet1 to be returned", inTime.contains(tweet1));
    }
    
    @Test
    public void testInTimespanIncludesTweetAtEndBoundary() {
        Timespan span = new Timespan(d1, d2); // [10:00, 11:00], inclusive
        List<Tweet> out = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        // tweet1 @ d1, tweet3 @ d1, tweet2 @ d2 => all included
        assertEquals(Arrays.asList(tweet1, tweet2, tweet3).size(), out.size());
        assertTrue(out.containsAll(Arrays.asList(tweet1, tweet2, tweet3)));
    }

    @Test
    public void testInTimespanUnsortedInputPreservesOrder() {
        // Input not chronological; output must preserve input order for matches
        List<Tweet> input = Arrays.asList(tweet2, tweet1, tweet3); // 11:00, 10:00, 10:00
        Timespan span = new Timespan(d1, d2);
        List<Tweet> out = Filter.inTimespan(input, span);
        // All three are within [d1,d2], so order should match input
        assertEquals(input, out);
    }

    @Test
    public void testInTimespanMultipleTweetsSameInstant() {
        // tweet1 and tweet3 share d1; span collapsed to d1 should include both in input order
        Timespan span = new Timespan(d1, d1);
        List<Tweet> out = Filter.inTimespan(Arrays.asList(tweet3, tweet2, tweet1), span);
        assertEquals(Arrays.asList(tweet3, tweet1), out);
    }

    @Test
    public void testInTimespanEmptyInputReturnsEmpty() {
        Timespan span = new Timespan(d1, d2);
        List<Tweet> out = Filter.inTimespan(new ArrayList<>(), span);
        assertTrue(out.isEmpty());
    }

    @Test
    public void testInTimespanInputListNotModified() {
        List<Tweet> original = new ArrayList<>(Arrays.asList(tweet1, tweet2, tweet3));
        List<Tweet> snapshot = new ArrayList<>(original);
        Timespan span = new Timespan(d1, d2);
        Filter.inTimespan(original, span);
        assertEquals(snapshot, original);
    }
    
    @Test
    public void testContaining() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        
        assertFalse("expected non-empty list", containing.isEmpty());
        assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }
    
    @Test
    public void testContainingNoResult() {
    	List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("pocket"));
    	assertTrue("expected empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingIgnoreCase() {
    	List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("TAlk"));
    	assertFalse("expected non-empty list", containing.isEmpty());
        assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }
    
    @Test
    public void testContainingMultipleKeywords() {
        List<Tweet> containing = Filter.containing(
            Arrays.asList(tweet1, tweet2), 
            Arrays.asList("rivest", "minutes")
        );
        assertEquals("expected both tweets to match at least one keyword", 2, containing.size());
        assertTrue(containing.containsAll(Arrays.asList(tweet1, tweet2)));
    }
    
    @Test
    public void testContainingSubstringNotMatch() {
        Tweet tricky = new Tweet(4, "bob", "stalker alert", d1);
        List<Tweet> containing = Filter.containing(
            Arrays.asList(tricky), 
            Arrays.asList("talk")
        );
        assertTrue("substring should not count as match", containing.isEmpty());
    }
    
    @Test
    public void testContainingTweetMatchesMultipleKeywords() {
        Tweet t = new Tweet(5, "alice", "rivest talk about hype", d2);
        List<Tweet> containing = Filter.containing(
            Arrays.asList(t), 
            Arrays.asList("rivest", "talk", "hype")
        );
        assertEquals("tweet should appear once even if multiple keywords match", 1, containing.size());
    }
    
    @Test
    public void testContainingEmptyKeywords() {
        List<Tweet> containing = Filter.containing(
            Arrays.asList(tweet1, tweet2), 
            Arrays.asList()
        );
        assertTrue("no keywords means no matches", containing.isEmpty());
    }
    
    
    @Test
    public void testContainingEmptyInput() {
        List<Tweet> containing = Filter.containing(new ArrayList<>(), Arrays.asList("talk"));
        assertTrue("empty input should return empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingPreservesOrder() {
        Tweet t1 = new Tweet(6, "bob", "first rivest mention", d1);
        Tweet t2 = new Tweet(7, "charlie", "second talk mention", d2);
        List<Tweet> containing = Filter.containing(
            Arrays.asList(t2, t1), 
            Arrays.asList("rivest", "talk")
        );
        assertEquals(Arrays.asList(t2, t1), containing);
    }

    /*
     * Warning: all the tests you write here must be runnable against any Filter
     * class that follows the spec. It will be run against several staff
     * implementations of Filter, which will be done by overwriting
     * (temporarily) your version of Filter with the staff's version.
     * DO NOT strengthen the spec of Filter or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Filter, because that means you're testing a stronger
     * spec than Filter says. If you need such helper methods, define them in a
     * different class. If you only need them in this test class, then keep them
     * in this test class.
     */

}
