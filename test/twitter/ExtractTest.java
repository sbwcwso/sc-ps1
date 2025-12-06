/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.emptyList;

import java.time.Instant;
import java.util.List;
import java.util.Arrays;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    /*
     * - Testing strategy for getTimespan
     * -- cover the Cartesian product of these partitions
     * --- partition on tweets.size():
     * ---- 0, 1, 2 and >2
     * --- partition on indexOfEarlistTweet:
     * ---- null, 0, >0 and < tweets.size() -1, tweets.size() - 1
     * --- partition on indexOfLatestTweet:
     * ---- null, 0, >0 and < tweets.size() -1, tweets.size() - 1
     * --- partition on maxNumberOfSameInstantOfTweets:
     * ---- 0, 1, > 1 and < tweet.size(), tweet.size()
     *
     * - Testing strategy for getMentionedUsers
     * -- cover each part of these partitions:
     * --- partition on tweets.size():
     * ---- 0, 1, >1
     * --- partition on totalNumbersOfMentionedUsers:
     * ---- 0, 1, >1
     * --- partition on maxNumberOfMentionedUsersInOneText:
     * ---- 0, 1, >1
     * --- partition on maxNumberOfSameMentionedUsers:
     * ---- 0, >1
     * --- specialCases:
     * ---- None
     * ---- There exists same mentioned users but in different case.
     * ---- The username-mention is immediately preceded or followed by some
     * character valid in a Twitter username.
     * ---- The username-mention is immediately preceded or followed by some
     * character invalid in a Twitter username.
     * ---- There is no character valid in a Twitter username after '@'
     * ---- Special legal combination of usernames
     */

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2018-04-17T11:00:00Z");
    private static final Instant d4 = Instant.parse("2019-01-17T08:55:00Z");
    private static final Instant d5 = Instant.now();

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype @mouse", d2);
    private static final Tweet tweet21 = new Tweet(3, "pig", " @snake oink @sheep oink @sheep1 oink @snake oink", d2);
    private static final Tweet tweet22 = new Tweet(4, "mouse", "squeak @snake-1 @snake_2", d2);
    private static final Tweet tweet23 = new Tweet(5, "sheep", "@SNAKE @SnaKE", d2);
    private static final Tweet tweet3 = new Tweet(6, "dog", "woof@mit.god", d3);
    private static final Tweet tweet4 = new Tweet(7, "cat", "memow @^_^ @.babyblue", d4);
    private static final Tweet tweet5 = new Tweet(8, "snake", "hisss +@dog+ ^@pig @sheep&", d5);
    private static final Tweet tweet51 = new Tweet(9, "snake", "hisss @- @-- @_ @___ @1 @233 @-_-233white-pink", d5);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() = 0
    // *** indexOfEarlistTweet = null
    // *** indexOfLatestTweet = null
    // *** maxNumberOfSameInstantOfTweets = 0
    @Test
    public void testGetTimespanZeroTweets() {
        Timespan timespan = Extract.getTimespan(emptyList());
        assertEquals("expected start equals end", timespan.getStart(), timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() = 1
    // *** indexOfEarlistTweet = 0
    // *** indexOfLatestTweet = 0(tweets.size() - 1)
    // *** maxNumberOfSameInstantOfTweets = 1 (tweets.size())
    @Test
    public void testGetTimespanOneTweets() {
        Timespan timespan = Extract.getTimespan(unmodifiableList(Arrays.asList(tweet1)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d1, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() = 2
    // *** indexOfEarlistTweet = 0,
    // *** indexOfLatestTweet = tweets.size() - 1
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanTwoTweets_00() {
        Timespan timespan = Extract.getTimespan(unmodifiableList(Arrays.asList(tweet1, tweet2)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() = 2
    // *** indexOfEarlistTweet = tweets.size() - 1
    // *** indexOfLatestTweet = 0
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanTwoTweets_01() {
        Timespan timespan = Extract.getTimespan(unmodifiableList(Arrays.asList(tweet2, tweet1)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() = 2
    // *** indexOfEarlistTweet = 0 (tweets.size() - 1)
    // *** indexOfLatestTweet = 0(tweets.size() - 1)
    // *** maxNumberOfSameInstantOfTweets = tweet.size()
    @Test
    public void testGetTimespanTwoTweets_02() {
        Timespan timespan = Extract.getTimespan(unmodifiableList(Arrays.asList(tweet2, tweet21)));

        assertEquals("expected start", d2, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = 0
    // *** 0 < indexOfLatestTweet < tweets.size() - 1
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanMoreThanTwoTweets_00() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet5, tweet3, tweet4)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = 0
    // *** indexOfLatestTweet = tweets.size() - 1
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanMoreThanTwoTweets_01() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet4, tweet3, tweet5)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** 0 < indexOfEarlistTweet < tweets.size() - 1
    // *** indexOfLatestTweet = 0
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanMoreThanTwoTweets_02() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet5, tweet2, tweet1, tweet3, tweet4)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = tweets.size() - 1
    // *** indexOfLatestTweet = 0
    // *** maxNumberOfSameInstantOfTweets = 1
    @Test
    public void testGetTimespanMoreThanTwoTweets_03() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet5, tweet4, tweet2, tweet3, tweet1)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = 0
    // *** 0 < indexOfLatestTweet < tweets.size() - 1
    // *** 1 < maxNumberOfSameInstantOfTweets < tweets.size()
    @Test
    public void testGetTimespanMoreThanTwoTweets_04() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet5, tweet21, tweet4)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = 0
    // *** indexOfLatestTweet = tweets.size() - 1
    // *** 1 < maxNumberOfSameInstantOfTweets < tweets.size()
    @Test
    public void testGetTimespanMoreThanTwoTweets_05() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet1, tweet21, tweet2, tweet22, tweet5)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** 0 < indexOfEarlistTweet < tweets.size() - 1
    // *** indexOfLatestTweet = 0
    // *** 1 < maxNumberOfSameInstantOfTweets < tweets.size()
    @Test
    public void testGetTimespanMoreThanTwoTweets_06() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet2, tweet21, tweet1, tweet22, tweet23)));

        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet = tweets.size() - 1
    // *** indexOfLatestTweet = 0
    // *** 1 < maxNumberOfSameInstantOfTweets < tweets.size()
    @Test
    public void testGetTimespanMoreThanTwoTweets_07() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet5, tweet23, tweet2, tweet21, tweet22)));

        assertEquals("expected start", d2, timespan.getStart());
        assertEquals("expected end", d5, timespan.getEnd());
    }

    // * Test getTimespan
    // ** covers
    // *** tweets.size() > 2
    // *** indexOfEarlistTweet != null
    // *** indexOfLatestTweet != null
    // *** maxNumberOfSameInstantOfTweets = tweets.size()
    @Test
    public void testGetTimespanMoreThanTwoTweets_08() {
        Timespan timespan = Extract
                .getTimespan(unmodifiableList(Arrays.asList(tweet23, tweet2, tweet21, tweet22)));

        assertEquals("expected start", d2, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }

    /**
     * Helper method for test getMentionedUsers
     */
    private static void testSetEqualsListIgnoreCase(Set<String> set, List<String> items) {
        for (String item : items) {
            assertTrue("except \"" + item + "\" in set",
                    set.stream().anyMatch(str -> str.equalsIgnoreCase(item)));
        }
        assertTrue("except set size equal " + items.size(), set.size() == items.size());
    }

    // * Test getMentionedUsers
    // ** covers
    // *** tweets.size() = 0 and tweets.size() = 1
    // *** totalNumbersOfMentionedUsers = 0
    // *** maxNumberOfMentionedUsersInOneText = 0
    // *** maxNumberOfSameMentionedUsers = 0
    // *** specialCases: None
    //
    @Test
    public void testGetMentionedUsersNoMention() {
        // tweets.size() = 0
        Set<String> mentionedUsers0 = Extract.getMentionedUsers(emptyList());
        assertTrue("expected empty set", mentionedUsers0.isEmpty());

        // tweets.size() = 1
        Set<String> mentionedUsers1 = Extract.getMentionedUsers(unmodifiableList(Arrays.asList(tweet1)));
        assertTrue("expected empty set", mentionedUsers1.isEmpty());
    }

    // * Test getMentionedUsers
    // ** covers
    // *** tweets.size() > 1
    // *** totalNumbersOfMentionedUsers = 1
    // *** maxNumberOfMentionedUsersInOneText = 1
    // *** maxNumberOfSameMentionedUsers = 0
    // *** specialCases: None
    //
    @Test
    public void testGetMentionedUsersOneMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(unmodifiableList(Arrays.asList(tweet1, tweet2)));
        testSetEqualsListIgnoreCase(mentionedUsers, Arrays.asList("mouse"));
    }

    // * Test getMentionedUsers
    // ** covers
    // *** tweets.size() > 1
    // *** totalNumbersOfMentionedUsers > 1
    // *** maxNumberOfMentionedUsersInOneText > 1
    // *** maxNumberOfSameMentionedUsers > 1
    // *** specialCases:
    // **** There exists same mentioned users but in different case
    //
    @Test
    public void testGetMentionedUsersMoreThanOneMention() {
        Set<String> mentionedUsers = Extract
                .getMentionedUsers(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet21, tweet22, tweet23)));
        testSetEqualsListIgnoreCase(mentionedUsers,
                Arrays.asList("mouse", "snake", "sheep", "sheep1", "snake-1", "snake_2"));
    }

    // * Test getMentionedUsers
    // ** covers
    // *** specialCases:
    // **** The username-mention is immediately preceded or followed by some
    // character valid in a Twitter username.
    //
    @Test
    public void testGetMentionedUsersSpecialCase_00() {
        Set<String> mentionedUsers = Extract
                .getMentionedUsers(unmodifiableList(Arrays.asList(tweet3)));

        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    // * Test getMentionedUsers
    // ** covers
    // *** specialCases:
    // **** There is no character valid in a Twitter username after '@'
    //
    @Test
    public void testGetMentionedUsersSpecialCase_01() {
        Set<String> mentionedUsers = Extract
                .getMentionedUsers(unmodifiableList(Arrays.asList(tweet4)));

        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }

    // * Test getMentionedUsers
    // ** covers
    // *** specialCases:
    // **** Special legal combination of usernames
    //
    @Test
    public void testGetMentionedUsersSpecialCase_02() {
        Set<String> mentionedUsers = Extract
                .getMentionedUsers(unmodifiableList(Arrays.asList(tweet5)));

        testSetEqualsListIgnoreCase(mentionedUsers, Arrays.asList("dog", "pig", "sheep"));
    }

    // * Test getMentionedUsers
    // ** covers
    // *** specialCases:
    // **** Special legal combination of usernames
    //
    @Test
    public void testGetMentionedUsersSpecialCase_03() {
        Set<String> mentionedUsers = Extract
                .getMentionedUsers(unmodifiableList(Arrays.asList(tweet51)));

        testSetEqualsListIgnoreCase(mentionedUsers, Arrays.asList("-", "--", "_", "___", "1", "233", "-_-233white-pink"));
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
