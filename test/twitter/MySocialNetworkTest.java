/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;
import static twitter.SocialNetworkTest.*;

import java.time.Instant;

import static java.util.Collections.unmodifiableList;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import org.junit.Test;


public class MySocialNetworkTest {

    /*
     * - Test strategy for commonHashTagsEvidence:
     * -- partition on the maximum number of the same hashtags between two users
     * --- 1, >1
     * -- partition on the maxinmu number of users share one hashtag.
     * --- 2, >2
     * -- Special cases:
     * --- There exist the same hashtag with different cases in the tweet texts, and it
     *     will affect the socialNetwork according to the common hash tags evidence
     */


    private static final Instant d = Instant.parse("2016-02-17T10:00:00Z");
    private static final Tweet tweet1 = new Tweet(1, "pig", "Onik, #run #sleep Onik", d);
    private static final Tweet tweet2 = new Tweet(2, "rabbit", "Squeak #run  Sequeak", d);
    private static final Tweet tweet3 = new Tweet(3, "ox", "Low Low", d);
    private static final Tweet tweet4 = new Tweet(4, "pig", "Onik, #RuN Onik", d);
    private static final Tweet tweet5 = new Tweet(5, "rabbit", "Squeak #sleep  Sequeak", d);
    private static final Tweet tweet6 = new Tweet(6, "ox", "Low #run  Low", d);


    // Test commonHashTagsEvidence:
    // the maximum number of the same hashtags between two users: 1
    // the maxinmu number of users share one hashtag : 2
    // Special cases: None
    @Test
    public void testCommonHashTagsEvidence_00() {

        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet3)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "ox")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
    }

    // Test commonHashTagsEvidence:
    // the maximum number of the same hashtags between two users: 1
    // the maxinmu number of users share one hashtag : 2
    // Special cases: There exist the same hashtag with different cases in the tweet texts, and it
    //                will affect the socialNetwork according to the common hash tags evidence
    @Test
    public void testCommonHashTagsEvidence_01() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet4, tweet2, tweet3)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "ox")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
    }
    
    // Test commonHashTagsEvidence:
    // the maximum number of the same hashtags between two users: >1
    // the maxinmu number of users share one hashtag : 2
    // Special cases: None
    @Test
    public void testCommonHashTagsEvidence_02() {

        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet3, tweet5)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "ox")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
    }


    // Test commonHashTagsEvidence:
    // the maximum number of the same hashtags between two users: 1
    // the maxinmu number of users share one hashtag : > 2
    // Special cases: None
    @Test
    public void testCommonHashTagsEvidence_03() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet3, tweet6)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "ox")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect pig follows ox", testPairInSocialNetwork(followsGraph, "pig", "ox"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
        assertTrue("expect rabbit follows ox", testPairInSocialNetwork(followsGraph, "rabbit", "ox"));
        assertTrue("expect ox follows pig", testPairInSocialNetwork(followsGraph, "ox", "pig"));
        assertTrue("expect ox follows rabbit", testPairInSocialNetwork(followsGraph, "ox", "rabbit"));
    }

    // Test commonHashTagsEvidence:
    // the maximum number of the same hashtags between two users: >1
    // the maxinmu number of users share one hashtag : > 2
    // Special cases: None
    @Test
    public void testCommonHashTagsEvidence_04() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet3, tweet5, tweet6)));
        assertTrue("expect no empty graph", !followsGraph.isEmpty());
        assertTrue("except there is no duplicate username in all the keys of socialNetwork," +
                   " and there is no duplicate username in each value of the set.",
            testSocialNetworkNoDuplicateUsername(followsGraph));
        assertTrue("expect users don't follow themselves", testUsersNotFollowsThemselves(followsGraph));
        assertTrue("excpet all the Twitter usernames in the returned social network be either authors or @-mentions in the list of tweets.",
            testSocialNetworkUsername(followsGraph, Arrays.asList("pig", "rabbit", "ox")));
        assertTrue("expect pig follows rabbit", testPairInSocialNetwork(followsGraph, "pig", "rabbit"));
        assertTrue("expect pig follows ox", testPairInSocialNetwork(followsGraph, "pig", "ox"));
        assertTrue("expect rabbit follows pig", testPairInSocialNetwork(followsGraph, "rabbit", "pig"));
        assertTrue("expect rabbit follows ox", testPairInSocialNetwork(followsGraph, "rabbit", "ox"));
        assertTrue("expect ox follows pig", testPairInSocialNetwork(followsGraph, "ox", "pig"));
        assertTrue("expect ox follows rabbit", testPairInSocialNetwork(followsGraph, "ox", "rabbit"));
    }

}
