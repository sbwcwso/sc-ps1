/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * SocialNetwork provides methods that operate on a social network.
 * 
 * A social network is represented by a Map<String, Set<String>> where map[A] is
 * the set of people that person A follows on Twitter, and all people are
 * represented by their Twitter usernames. Users can't follow themselves. If A
 * doesn't follow anybody, then map[A] may be the empty set, or A may not even exist
 * as a key in the map; this is true even if A is followed by other people in the network.
 * Twitter usernames are not case sensitive, so "ernie" is the same as "ERNie".
 * A username should appear at most once as a key in the map or in any given
 * map[A] set.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class SocialNetwork {
    private static final java.util.regex.Pattern HASHTAG_PATTERN = java.util.regex.Pattern.compile("(?<!\\w)#(?<hashtag>\\w+)");
    /**
     * Guess who might follow whom, from evidence found in tweets.
     * 
     * @param tweets
     *            a list of tweets providing the evidence, not modified by this
     *            method.
     * @return a social network (as defined above) in which Ernie follows Bert
     *         if and only if there is evidence for it in the given list of
     *         tweets.
     *         One kind of evidence that Ernie follows Bert is if Ernie
     *         @-mentions Bert in a tweet. This must be implemented. Other kinds
     *         of evidence may be used at the implementor's discretion.
     *         All the Twitter usernames in the returned social network must be
     *         either authors or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        Map<String, Set<String>> hashTagUsers = new HashMap<>();

        // - Basic kind of evidence
        // - Common hashtags evidence.
        // -- People who share the same hashtag, will mutually follow each other.
        // -- The hashtag is case-insensitive and can only consist of letters, numbers, and underscores.
        // -- A hashtag begins with #, and its beginning and end should not include other
        //    valid characters in the hashtag
        for (Tweet tweet: tweets) {
            String username = tweet.getAuthor().toLowerCase();
            Set<String> values = followsGraph.computeIfAbsent(username, key -> new HashSet<>());
            for (String mentionedUser: Extract.getMentionedUsers(Arrays.asList(tweet))) {
                String lowercaseMentionedUser = mentionedUser.toLowerCase();
                if (!lowercaseMentionedUser.equals(username)) {
                    values.add(lowercaseMentionedUser);
                }
            }

            String text = tweet.getText();
            java.util.regex.Matcher matcher = HASHTAG_PATTERN.matcher(text);
            while (matcher.find()) {
                String hashtag = matcher.group("hashtag").toLowerCase();
                Set<String> users = hashTagUsers.computeIfAbsent(hashtag, key -> new HashSet<>());
                users.add(username);
            }
        }

        for (Set<String> usernames: hashTagUsers.values()) {
            for (String firstUser: usernames) {
                for (String secondUser: usernames) {
                    if (!firstUser.equals(secondUser)) {
                        followsGraph.computeIfAbsent(firstUser, key -> new HashSet<>()).add(secondUser);
                        followsGraph.computeIfAbsent(secondUser, key -> new HashSet<>()).add(firstUser);
                    }
                }
            }
        }
       

        return followsGraph;
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     * 
     * @param followsGraph
     *            a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        Map<String, Integer> influencersMap = new HashMap<>();

        for (Map.Entry<String, Set<String>> entry: followsGraph.entrySet()) {
            String lowercaseKey = entry.getKey().toLowerCase();
            influencersMap.putIfAbsent(lowercaseKey, 0);

            for (String value: entry.getValue()) {
                String lowercaseValue = value.toLowerCase();
                influencersMap.putIfAbsent(lowercaseValue, 0);
                influencersMap.computeIfPresent(lowercaseValue, (username, followers) -> (followers + 1));
            }
        }

        List<String> influencersList = new ArrayList<>(influencersMap.keySet());
        influencersList.sort((key1, key2) -> influencersMap.get(key2).compareTo(influencersMap.get(key1)));
        return influencersList;
    }

}
