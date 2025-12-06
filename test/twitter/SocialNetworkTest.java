/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;

import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableMap;
import static java.util.Collections.unmodifiableSet;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static java.util.Collections.emptyMap;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * - Test strategy for guessFollowsGraph:
     * -- partition on the minimum value of result.size()
     * --- 0, 1, >1
     * -- partition on tweets.size()
     * --- 0, 1, >1
     * -- partition on the maximum number of a person follow on twitter
     * --- 0, 1, >1
     * -- Special cases:
     * --- The user @ mentions themselves.
     * --- There exists no @ mentions in a tweet's text
     * --- There exist the same username with different cases in the tweets
     *     and the username should appear in the social network
     *
     * - Test strategy for influencers:
     * -- partition on result.size()
     * --- 0, 1, >1
     * -- partition on followGraph.size()
     * --- 0, 1, >1
     * -- partition on the maximum number of a person follow on twitter
     * --- 0, 1, >1
     * -- Special cases:
     * --- There exist the same username with different cases in the followGraph
     * --- There exist different usenames have the same follower count in the followGraph
     */


    private static final Instant d = Instant.parse("2016-02-17T10:00:00Z");
    private static final Tweet tweet1 = new Tweet(1, "pig", "Onik, #run Onik @rabbit", d);
    private static final Tweet tweet2 = new Tweet(2, "pig", "Onik #run @pig @rabbit @tiger @sheep Onik", d);
    private static final Tweet tweet3 = new Tweet(3, "pIg", "Onik, @rABBit, Onik", d);
    private static final Tweet tweet4 = new Tweet(4, "rabbit", "Squeak, @pig squeak", d);
    private static final Tweet tweet5 = new Tweet(5, "pig", "Squeak, nobody, #run squeak", d);

    /**
     * Test if there is duplicate usernames in all the keys of socialNetwork
     * and if there is duplicate usernames in each value of the set.
     *
     * @param socialNetwork
     *             a social network (as defined in guessFollowGraph)
     * @return true if there is no duplicate username in all the keys of socialNetwork
     * and there is no duplicate username in each value of the set.
     */
    static boolean testSocialNetworkNoDuplicateUsername(Map<String, Set<String>> socialNetwork) {
        Set<String> keySets = new HashSet<>();

        for (Map.Entry<String, Set<String>> entry: socialNetwork.entrySet()) {

            String lowercaseKey = entry.getKey().toLowerCase();
            if (keySets.contains(lowercaseKey)) {
                return false;
            }
            keySets.add(lowercaseKey);

            Set<String> valueSets = new HashSet<>();
            for (String value: entry.getValue()) {
                String lowercaseValue = value.toLowerCase();
                if (valueSets.contains(lowercaseValue)) {
                    return false;
                }
                valueSets.add(lowercaseValue);
            }
        }

        return true;
    }

    /**
     * Get all username(lowercase) from the socialNetwork
     *
     * @param socialNetwork
     *             a social network (as defined in guessFollowGraph)
     * @return a set of usernames(lowercase) which contains all the username in socialNetwork
     */
    static Set<String> getAllUsernames(Map<String, Set<String>> socialNetwork) {
        Set<String> usernames = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry: socialNetwork.entrySet()) {
            usernames.add(entry.getKey().toLowerCase());
            for (String value: entry.getValue()) {
                usernames.add(value.toLowerCase());
            }
        }
        return usernames;
    }

    /**
     * Test if all the Twitter usernames in the socialNetwork is in usernames
     *
     * @param socialNetwork
     *             a social network (as defined in guessFollowGraph)
     * @param usernames
     *            a list of tweet usernames, all in lowercase
     * @return true is all the Twitter usernames in the socialNetwork is
     * in the list usernames else false
    */
    static boolean testSocialNetworkUsername(Map<String, Set<String>> socialNetwork, List<String> usernames) {
        return usernames.containsAll(getAllUsernames(socialNetwork));
    }

    /**
     * Return true if the given username has the given followee in the socialNetwork else false 
     */
    static boolean testPairInSocialNetwork(Map<String, Set<String>> socialNetwork, String username, String followee) {
        
        for (Map.Entry<String, Set<String>> entry: socialNetwork.entrySet()) {
            if (username.equalsIgnoreCase(entry.getKey())) {
                for (String value: entry.getValue()) {
                    if (value.equalsIgnoreCase(followee)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Test if users in the socialNetwork follow themselves
     *
     * @param socialNetwork
     *             a social network (as defined in guessFollowGraph)
     * @return true if users in the socialNetwork don't follow themselves else false
     */
    static boolean testUsersNotFollowsThemselves(Map<String, Set<String>> socialNetwork) {

        for (Map.Entry<String, Set<String>> entry: socialNetwork.entrySet()) {
            String key = entry.getKey();
            for (String value: entry.getValue()) {
                if (key.equalsIgnoreCase(value)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Convert all the strings in the usernames to lowercase.
     * Modify the list in place without changing the order of elements in the list.
     * @param usernames
     *            a list of tweet usernames
     */
    static void convertToLowerCaseList(List<String> usernames) {
        ListIterator<String> iterator = usernames.listIterator();
        while (iterator.hasNext()) {
            iterator.set(iterator.next().toLowerCase());
        }
    }
    
    /**
     * Test if usernames only contains all distinct usernames from the socialNetwork
     *         
     * @param socialNetwork
     *             a social network (as defined in guessFollowGraph)
     * @param usernames
     *            a list of tweet usernames, all in lowercase
     * @return return true if usernames only contains all distinct usernames
     *         from the socialNetwork else false
     */
    static boolean testUsernamesContainsAllUsersInSocialNetwork(List<String> usernames, Map<String, Set<String>> socialNetwork) {
        Set<String> usernamesInSocialNetwork = getAllUsernames(socialNetwork);
        if (usernames.size() == usernamesInSocialNetwork.size() &&
            usernamesInSocialNetwork.containsAll(usernames)) {
            return true;
        }
        return false;
    }

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // - Test SocialNetwork
    // -- The minimum value of result.size() = 0
    // -- The maximum number of a person follow on twitter = 0
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph;

        // tweets.size() = 0
        // Special cases: None
        followsGraph = SocialNetwork.guessFollowsGraph(emptyList());
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }


    // - Test SocialNetwork
    // -- The minimum value of result.size() = 1
    // -- tweets.size() = 1
    // -- The maximum number of a person follow on twitter = 1
    // -- Special cases: None 
    @Test
    public void testGuessFollowsGraphAtLeastOne_00() {

        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));

        
    }
    
    // - Test SocialNetwork
    // -- The minimum value of result.size() = 1
    // -- tweets.size() = 1
    // -- The maximum number of a person follow on twitter > 1
    // -- Special cases: The user @ mentions themselves.
    @Test
    public void testGuessFollowsGraphAtLeastOne_01() {

        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet2)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "tiger", "sheep")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect pig follows tiger", testPairInSocialNetwork(followsGraph, "pig", "tiger"));
        assertTrue("expect pig follows sheep", testPairInSocialNetwork(followsGraph, "pig", "sheep"));
    }

    // - Test SocialNetwork
    // -- The minimum value of result.size() = 1
    // -- tweets.size() > 1
    // -- The maximum number of a person follow on twitter = 1
    // -- Special cases: there exist the same username with different cases in the tweets and the username should appear in the social network
    @Test
    public void testGuessFollowsGraphAtLeastOne_02() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet3)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
    }
    
    // Test SocialNetwork
    // -- The minimum value of result.size() = 1
    // -- tweets.size() > 1
    // -- The maximum number of a person follow on twitter = 1
    // -- Special cases: There exists no @ mentions in a tweet's text
    @Test
    public void testGuessFollowsGraphAtLeastOne_03() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet5)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
    }

    // Test SocialNetwork
    // -- The minimum value of result.size() > 1
    // -- tweets.size() > 1
    // -- The maximum number of a person follow on twitter > 1
    // -- Special cases: The user @ mentions themselves.
    @Test
    public void testGuessFollowsGraphAtLeastMoreThanOne_00() {

        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet2, tweet4)));
        assertTrue("expect graph size > 1", followsGraph.size() > 1);
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "tiger", "sheep")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect pig follows tiger", testPairInSocialNetwork(followsGraph, "pig", "tiger"));
        assertTrue("expect pig follows sheep", testPairInSocialNetwork(followsGraph, "pig", "sheep"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
    }


    // - Test SocialNetwork
    // -- The minimum value of result.size() > 1
    // -- tweets.size() > 1
    // -- The maximum number of a person follow on twitter = 1
    // -- Special cases: there exist the same username with different cases in the tweets and the username should appear in the social network
    @Test
    public void testGuessFollowsGraphAtLeastMoreThanOne_01() {

       Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet3, tweet4)));
       assertTrue("expect graph size > 1", followsGraph.size() > 1);
       assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
       assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
       assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit")));
       assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
       assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
    }

    // - Test influencers
    // -- the result.size() = 0
    // -- the followsGraph.size() = 0
    // -- the maximum number of a person follow on twitter = 0
    // -- SpecialCases: None
    @Test
    public void testInfluencersEmpty() {
        List<String> influencers = SocialNetwork.influencers(emptyMap());
        
        assertTrue("expected empty list", influencers.isEmpty());
    }

    // - Test influencers
    // -- the result.size() = 1
    // -- the followsGraph.size() = 1
    // -- the maximum number of a person follow on twitter = 0
    // -- SpecialCases: None
    @Test
    public void testInfluencersSingleOne() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("pig", emptySet());
        List<String> influencers = SocialNetwork.influencers(unmodifiableMap(followsGraph));
        
        assertTrue("expected influencers size = 1", influencers.size() == 1);
        convertToLowerCaseList(influencers);
        assertTrue("expected username pig in the List", influencers.contains("pig"));
    }

    // - Test influencers
    // -- the result.size() > 1
    // -- the followsGraph.size() = 1
    // -- the maximum number of a person follow on twitter = 1
    // -- SpecialCases: None
    @Test
    public void testInfluencersMoreThanOne_00() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("pig", unmodifiableSet(new HashSet<>(Arrays.asList("rabbit"))));
        List<String> influencers = SocialNetwork.influencers(unmodifiableMap(followsGraph));
        
        assertTrue("expected influencers size = 2", influencers.size() == 2);
        convertToLowerCaseList(influencers);
        assertTrue("expected username rabbit in influencers' first palce", influencers.indexOf("rabbit") == 0);
        assertTrue("expected username pig in influencers' second place", influencers.indexOf("pig") == 1);
    }

    // - Test influencers
    // -- the result.size() > 1
    // -- the followsGraph.size() = 1
    // -- the maximum number of a person follow on twitter > 1
    // -- SpecialCases:
    // --- There exist different usenames have the same follower count in the followGraph
    @Test
    public void testInfluencersMoreThanOne_01() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("pig", unmodifiableSet(new HashSet<>(Arrays.asList("rabbit", "tigger", "sheep"))));
        List<String> influencers = SocialNetwork.influencers(unmodifiableMap(followsGraph));
        
        assertTrue("expected influencers size = 4", influencers.size() == 4);
        convertToLowerCaseList(influencers);
        assertTrue("expected username pig in influencers' last palce", influencers.indexOf("pig") == 3);
        assertTrue("expected username rabbit, tigger, sheep in influencers",
            influencers.containsAll(Arrays.asList("rabbit", "tigger", "sheep")));
    }

    // - Test influencers
    // -- the result.size() > 1
    // -- the followsGraph.size() > 1
    // -- the maximum number of a person follow on twitter = 1
    // -- SpecialCases:
    // --- There exist different usenames have the same follower count in the followGraph
    @Test
    public void testInfluencersMoreThanOne_02() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("pig", unmodifiableSet(new HashSet<>(Arrays.asList("rabbit"))));
        followsGraph.put("rabbit", unmodifiableSet(new HashSet<>(Arrays.asList("pig"))));
        followsGraph.put("sheep", unmodifiableSet(emptySet()));
        followsGraph.put("tiger", unmodifiableSet(emptySet()));
        List<String> influencers = SocialNetwork.influencers(unmodifiableMap(followsGraph));
        
        assertTrue("expected influencers size = 4", influencers.size() == 4);
        convertToLowerCaseList(influencers);
        assertTrue("expected username sheep's index in influencers greater than 1", influencers.indexOf("sheep") > 1);
        assertTrue("expected username tiger's index in influencers greater than 1", influencers.indexOf("tiger") > 1);
        assertTrue("expected username rabbit's index in influencers not greater than 1", influencers.indexOf("rabbit") <= 1);
        assertTrue("expected username pig's index in influencers not greater than 1", influencers.indexOf("pig") <= 1);
    }

    // - Test influencers
    // -- the result.size() > 1
    // -- the followsGraph.size() > 1
    // -- the maximum number of a person follow on twitter > 1
    // -- SpecialCases:
    // --- There exist different usenames have the same follower count in the followGraph
    // --- There exist the same username with different cases in the followGraph
    @Test
    public void testInfluencersMoreThanOne_03() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("pig", unmodifiableSet(new HashSet<>(Arrays.asList("raBBit"))));
        followsGraph.put("rabbit", unmodifiableSet(new HashSet<>(Arrays.asList("pIG", "sheeP"))));
        followsGraph.put("sheep",  unmodifiableSet(new HashSet<>(Arrays.asList("Pig", "raBBIT"))));
        followsGraph.put("tiger", unmodifiableSet(new HashSet<>(Arrays.asList("piG", "SHEEP"))));
        List<String> influencers = SocialNetwork.influencers(unmodifiableMap(followsGraph));
        
        assertTrue("expected influencers size = 4", influencers.size() == 4);
        convertToLowerCaseList(influencers);
        assertTrue("expected username tiger's index in influencers is 3", influencers.indexOf("tiger") == 3);
        assertTrue("expected username pig's index in influencers is 0", influencers.indexOf("pig") == 0);
        assertTrue("expected username rabbit, sheep in influencers",
            influencers.containsAll(Arrays.asList("rabbit", "sheep")));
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

}
