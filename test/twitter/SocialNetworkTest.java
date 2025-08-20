/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import org.junit.Test;
import java.time.Instant;

public class SocialNetworkTest {

    /*
     * TODO: your testing strategies for these methods should go here.
     * See the ic03-testing exercise for examples of what a testing strategy comment looks like.
     * Make sure you have partitions.
     */
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    private static final Instant t1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant t2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant t3 = Instant.parse("2016-02-17T12:00:00Z");

    @Test
    public void testGuessFollowsGraphNoMentions() {
        Tweet a = new Tweet(1, "alyssa", "no mentions here", t1);
        Tweet b = new Tweet(2, "bbitdiddle", "still no @ mention", t2);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a, b));

        assertTrue("expected graph to contain alyssa", graph.containsKey("alyssa"));
        assertTrue("expected graph to contain bbitdiddle", graph.containsKey("bbitdiddle"));
        assertTrue("expected alyssa to follow nobody", graph.get("alyssa").isEmpty());
        assertTrue("expected bbitdiddle to follow nobody", graph.get("bbitdiddle").isEmpty());
    }

    @Test
    public void testGuessFollowsGraphSingleMention() {
        Tweet a = new Tweet(1, "alyssa", "hi @bbitdiddle", t1);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a));

        assertTrue(graph.containsKey("alyssa"));
        assertEquals(Set.of("bbitdiddle"), graph.get("alyssa"));
    }

    @Test
    public void testGuessFollowsGraphMultipleMentionsInOneTweet() {
        Tweet a = new Tweet(1, "martin", "thanks (@Bob) and @Julie for help", t1);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a));

        assertEquals(Set.of("bob", "julie"), graph.get("martin"));
    }

    @Test
    public void testGuessFollowsGraphAggregatesAcrossTweetsSameAuthor() {
        Tweet a = new Tweet(1, "martin", "ping @alice", t1);
        Tweet b = new Tweet(2, "martin", "and also @bob", t2);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a, b));

        assertEquals(Set.of("alice", "bob"), graph.get("martin"));
    }

    @Test
    public void testGuessFollowsGraphMultipleAuthors() {
        Tweet a = new Tweet(1, "alyssa", "cc @bob", t1);
        Tweet b = new Tweet(2, "bob", "replying to @alyssa", t2);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a, b));

        assertEquals(Set.of("bob"), graph.get("alyssa"));
        assertEquals(Set.of("alyssa"), graph.get("bob"));
    }

    @Test
    public void testGuessFollowsGraphDeduplicatesMentions() {
        Tweet a = new Tweet(1, "susan", "@alice @alice @ALICE", t1);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a));

        assertEquals("mention should appear once", 1, graph.get("susan").size());
        assertTrue(graph.get("susan").contains("alice"));
    }

    @Test
    public void testGuessFollowsGraphIgnoresEmailLikeText() {
        Tweet a = new Tweet(1, "david", "contact: bitdiddle@mit.edu", t1);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a));

        // No evidence of following from email-like token
        assertTrue(graph.isEmpty() || !graph.getOrDefault("david", Set.of()).contains("mit"));
    }

    @Test
    public void testGuessFollowsGraphCaseInsensitivity() {
        Tweet a = new Tweet(1, "MARTIN", "thanks @Alice", t1);
        Tweet b = new Tweet(2, "martin", "also @ALICE again", t2);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a, b));

        // Keys and mentions should be normalized to lowercase per assignment conventions
        assertTrue(graph.containsKey("martin"));              // author normalized
        assertEquals(Set.of("alice"), graph.get("martin"));   // mention normalized
    }

    @Test
    public void testGuessFollowsGraphNoSelfFollow() {
        Tweet a = new Tweet(1, "alyssa", "I, @alyssa, approve this message", t1);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a));

        // Typical expectation: do not infer self-follow
        assertTrue("no self-follow expected",
            !graph.containsKey("alyssa") ||
            !graph.get("alyssa").contains("alyssa"));
    }

    @Test
    public void testGuessFollowsGraphAllUsersAreAuthorsOrMentions() {
        Tweet a = new Tweet(1, "anne", "shoutout @bob", t1);
        Tweet b = new Tweet(2, "bob", "nothing to see", t2);
        Tweet c = new Tweet(3, "carol", "hey @anne", t3);

        Map<String, Set<String>> graph =
            SocialNetwork.guessFollowsGraph(Arrays.asList(a, b, c));

        // Every key in the graph must be an author from the list
        for (String follower : graph.keySet()) {
            assertTrue(Set.of("anne", "bob", "carol").contains(follower));
        }
        // Every followee must be an author or a mentioned user in the list
        Set<String> allowed = Set.of("anne", "bob", "carol"); // authors
        for (Set<String> followees : graph.values()) {
            for (String user : followees) {
                assertTrue(allowed.contains(user));
            }
        }
    }

    @Test
    public void testGuessFollowsGraphInputListNotModified() {
        Tweet a = new Tweet(1, "anne", "hi @bob", t1);
        Tweet b = new Tweet(2, "bob", "hi @anne", t2);

        List<Tweet> input = new ArrayList<>(Arrays.asList(a, b));
        List<Tweet> snapshot = new ArrayList<>(input);

        SocialNetwork.guessFollowsGraph(input);

        assertEquals("input list must not be modified", snapshot, input);
    }

    
   
      
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }
    
    @Test
    public void testInfluencersSingleFollower() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob"));   // alice follows bob
        graph.put("charlie", Set.of());      // charlie follows no one

        List<String> influencers = SocialNetwork.influencers(graph);

        // bob should appear before anyone else because bob has 1 follower
        assertEquals("bob", influencers.get(0));
        assertTrue("should contain alice too", influencers.contains("alice"));
        assertTrue("should contain charlie too", influencers.contains("charlie"));
    }

    @Test
    public void testInfluencersTieCounts() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob"));     // bob has 1 follower
        graph.put("charlie", Set.of("dave"));  // dave has 1 follower too

        List<String> influencers = SocialNetwork.influencers(graph);

        // bob and dave both should come before alice/charlie since each has 1 follower
        assertTrue("bob should be in list", influencers.contains("bob"));
        assertTrue("dave should be in list", influencers.contains("dave"));
        // order between bob and dave doesn't matter, but they must come before others
        int idxBob = influencers.indexOf("bob");
        int idxDave = influencers.indexOf("dave");
        int idxAlice = influencers.indexOf("alice");
        int idxCharlie = influencers.indexOf("charlie");

        assertTrue("bob should precede alice", idxBob < idxAlice);
        assertTrue("dave should precede charlie", idxDave < idxCharlie);
    }

    @Test
    public void testInfluencersDistinctCountsDescendingOrder() {
        Map<String, Set<String>> graph = new HashMap<>();
        graph.put("alice", Set.of("bob", "charlie"));  // alice follows bob & charlie
        graph.put("dave", Set.of("bob"));              // dave follows bob
        graph.put("eve", Set.of("charlie"));           // eve follows charlie

        // follower counts:
        // bob -> 2 (alice, dave)
        // charlie -> 2 (alice, eve)
        // alice, dave, eve -> 0

        List<String> influencers = SocialNetwork.influencers(graph);

        // bob and charlie tied with 2 followers, should come before the rest
        int idxBob = influencers.indexOf("bob");
        int idxCharlie = influencers.indexOf("charlie");
        int idxAlice = influencers.indexOf("alice");
        int idxDave = influencers.indexOf("dave");
        int idxEve = influencers.indexOf("eve");

        assertTrue("bob and charlie must come first in descending order",
            idxBob < idxAlice && idxCharlie < idxAlice);

        // the 0-follower group can be in any order among themselves
        assertTrue("alice, dave, eve must appear after bob/charlie",
            idxAlice > idxBob && idxDave > idxBob && idxEve > idxBob);
    }

    @Test
    public void testInfluencersEmptyGraph() {
        Map<String, Set<String>> graph = new HashMap<>();

        List<String> influencers = SocialNetwork.influencers(graph);

        assertTrue("empty graph should return empty list", influencers.isEmpty());
    }
}

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */


