/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static java.util.Collections.unmodifiableList;
import static java.util.Collections.emptyList;

import org.junit.Test;

public class FilterTest {

    /*
     * - Test strategy for wirttenBy:
     * -- partition on returnList.size():
     * --- 0, 1, >1
     * -- partition on tweets.size():
     * --- 0, 1, >1
     * -- partition on the target tweet's position in the input tweets
     * --- 0, tweets.size() - 1, >0 and < tweet.size() - 1, mixed, all
     * -- partition on specialCases
     * --- There exists tweets with the same username in different case
     * 
     * - Test strategy for inTimespan:
     * -- partition on returnList.size():
     * --- 0, 1, >1
     * -- partition on tweets.size():
     * --- 0, 1, >1
     * -- partition on the target tweet's position in the input tweets
     * --- 0, tweets.size() - 1, >0 and < tweet.size() - 1, mixed, all
     * -- partition on specialCases
     * --- timespan.start == timespan.end
     *
     * - Test strategy for containing:
     * -- partition on returnList.size():
     * --- 0, 1, >1
     * -- partition on tweets.size():
     * --- 0, 1, >1
     * -- partition on words.size():
     * --- 0, 1, >1
     * -- partition on the target tweet's position in the input tweets:
     * --- 0, tweets.size() - 1, >0 and < tweet.size() - 1, mixed, all
     * -- partition on the word's position in the target tweet's text position:
     * --- 0, text.size() - 1, >0 and < text.size() - 1, mixed, all
     * -- partition on specialCases
     * --- The text of a tweet in tweets contains a word in words, but the case of the two is different
     * --- A word in the words is the subset the text in a tweet, and the tweet is not at the target
     * --- There exists the same word in words
     * 
    */

    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2018-04-17T11:00:00Z");
    private static final Instant d4 = Instant.parse("2019-01-17T08:55:00Z");
    private static final Instant d5 = Instant.now();

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype @mouse", d2);
    private static final Tweet tweet21 = new Tweet(3, "pig", " @snake oink @sheep oink @sheep1 oink @snake oink", d2);
    private static final Tweet tweet22 = new Tweet(4, "PIG", "squeak @snake-1 @snake_2", d2);
    private static final Tweet tweet23 = new Tweet(5, "Pig", "@SNAKE @SnaKE", d2);
    private static final Tweet tweet24 = new Tweet(11, "Pig", "run run run", d2);
    private static final Tweet tweet3 = new Tweet(6, "dog", "woof@mit.god", d3);
    private static final Tweet tweet4 = new Tweet(7, "cat", "memow @^_^ @.babyblue", d4);
    private static final Tweet tweet5 = new Tweet(8, "snake", "hisss +@dog+ ^@pig @sheep&", d5);
    private static final Tweet tweet51 = new Tweet(9, "snake", "hisss @- @-- @_ @___ @1 @233 @-_-233white-pink", d5);
    private static final Tweet tweet52 = new Tweet(10, "rabbit", "hope is the key, for with hope, anything is possible, and possible is hope.", d5);
    private static final Tweet tweet53 = new Tweet(12, "rabbit", "Nothing is a good thing.", d5);

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    @Test
    public void testWrittenByNoResult_00() {
        List<Tweet> writtenBy = Filter.writtenBy(emptyList(), "pig");
        assertEquals("expected empty list", 0, writtenBy.size());
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenByNoResult_01() {
        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet2)), "tiger");
        assertEquals("expected empty list", 0, writtenBy.size());
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenByNoResult_02() {
        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet2, tweet21, tweet22)), "snake");
        assertEquals("expected empty list", 0, writtenBy.size());

    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() = 1
    // --- the target tweet's position in the input tweets: all
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenBySingleResult_00() {
        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet1)), "alyssa");
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // ---- the target tweet's position in the input tweets: 0
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenBySingleResult_01() {

        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet22)), "alyssa");
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: tweets.size() - 1
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenBySingleResult_02() {
        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet22)), "PIG");
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet22));
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: >0 and <tweets.size() - 1
    // --- specialCases
    // ----- None
    @Test
    public void testWrittenBySingleResult_03() {
        List<Tweet> writtenBy = Filter.writtenBy(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet22)), "bbitdiddle");
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet2));

    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets
    // ---- mixed
    // --- specialCases
    // ---- There exists tweets with the same username in different case
    @Test
    public void testWrittenByMultipleResults_00() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet21, tweet2, tweet22, tweet1, tweet23), "pig");
        assertEquals("expected list size equals 3", 3, writtenBy.size());
        assertEquals("First item in the list is not right", writtenBy.get(0), tweet21);
        assertEquals("Second item in the list is not right", writtenBy.get(1), tweet22);
        assertEquals("Third item in the list is not right", writtenBy.get(2), tweet23);
    }

    // - Test writtenBy
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets
    // ---- all
    // --- specialCases
    // ---- There exists tweets with the same username in different case
    @Test
    public void testWrittenByMultipleResults_01() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet23, tweet22, tweet21), "pig");
        assertEquals("expected list size equals 3", 3, writtenBy.size());
        assertEquals("First item in the list is not right", writtenBy.get(0), tweet23);
        assertEquals("Second item in the list is not right", writtenBy.get(1), tweet22);
        assertEquals("Third item in the list is not right", writtenBy.get(2), tweet21);
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    // --- specialCases: None
    @Test
    public void testInTimespanNoResult_00() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(emptyList(), timespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    // --- specialCases: timespan.start == timespan.end
    @Test
    public void testInTimespanNoResult_01() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Timespan sameTimespan = new Timespan(testStart, testStart);

        List<Tweet> inTimespan = Filter.inTimespan(emptyList(), sameTimespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- specialCases: None
    @Test
    public void testInTimespanNoResult_02() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3)), timespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- specialCases: timespan.start == timespan.end
    @Test
    public void testInTimespanNoResult_03() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Timespan sameTimespan = new Timespan(testStart, testStart);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet4)), sameTimespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- specialCases: None
    @Test
    public void testInTimespanNoResult_04() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3, tweet5)), timespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- specialCases: timespan.start == timespan.end
    @Test
    public void testInTimespanNoResult_05() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Timespan sameTimespan = new Timespan(testStart, testStart);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet4, tweet51)), sameTimespan);
        assertEquals("expected empty list", 0, inTimespan.size());
    }

    // - Test inTimespan
    // - covers
    // --- resultList.size() = 1
    // --- tweets.size() = 1
    // --- specialCases: None
    // --- the target tweet's position in the input tweets: all
    @Test
    public void testInTimespanSingleResult_00() {
        Timespan sameTimespan = new Timespan(d1, d1);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet1)), sameTimespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() = 1
    // --- specialCases: timespan.start == timespan.end
    // --- the target tweet's position in the input tweets: all
    @Test
    public void testInTimespanSingleResult_01() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet1)), timespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- specialCases: None
    // --- the target tweet's position in the input tweets: 0
    @Test
    public void testInTimespanSingleResult_02() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet1, tweet3)), timespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- specialCases: timespan.start == timespan.end
    // --- the target tweet's position in the input tweets: 0
    @Test
    public void testInTimespanSingleResult_03() {
        Timespan sameTimespan = new Timespan(d1, d1);
        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet1, tweet3)), sameTimespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- specialCases: None
    // --- the target tweet's position in the input tweets: tweets.size() - 1
    @Test
    public void testInTimespanSingleResult_04() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3, tweet1)), timespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- specialCases: timespan.start == timespan.end
    // --- the target tweet's position in the input tweets: tweets.size() - 1
    @Test
    public void testInTimespanSingleResult_05() {
        Timespan sameTimespan = new Timespan(d1, d1);


        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3, tweet1)), sameTimespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- specialCases: None
    // --- the target tweet's position in the input tweets: >0 and < tweets.size() - 1
    @Test
    public void testInTimespanSingleResult_06() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3, tweet1, tweet4)), timespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- specialCases: timespan.start == timespan.end
    // --- the target tweet's position in the input tweets: tweets.size() - 1
    @Test
    public void testInTimespanSingleResult_07() {
        Timespan sameTimespan = new Timespan(d1, d1);

        List<Tweet> inTimespan = Filter.inTimespan(unmodifiableList(Arrays.asList(tweet3, tweet1, tweet4)), sameTimespan);
        assertEquals("expected singleton list", 1, inTimespan.size());
        assertTrue("expected list to contain tweet", inTimespan.contains(tweet1));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: all
    // --- specialCases: None
    @Test
    public void testInTimespanMultipleResults_00() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2018-12-19T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), timespan);
        assertEquals("expected list size equals 2", 2, inTimespan.size());
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
        assertEquals("expected same order", 1, inTimespan.indexOf(tweet2));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: all
    // --- specialCases: timespan.start == timespan.end
    @Test
    public void testInTimespanMultipleResults_01() {
        Timespan sameTimespan = new Timespan(d2, d2);

        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet21, tweet2), sameTimespan);
        assertEquals("expected list size equals 2", 2, inTimespan.size());
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet21));
        assertEquals("expected same order", 1, inTimespan.indexOf(tweet2));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: mixed
    // --- specialCases: None
    @Test
    public void testInTimespanMultipleResults_02() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2018-12-19T12:00:00Z");
        Timespan timespan = new Timespan(testStart, testEnd);

        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet3, tweet1, tweet4, tweet2), timespan);
        assertEquals("expected list size equals 3", 3, inTimespan.size());
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet3));
        assertEquals("expected same order", 1, inTimespan.indexOf(tweet1));
        assertEquals("expected same order", 2, inTimespan.indexOf(tweet2));
    }

    // - Test inTimespan
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- the target tweet's position in the input tweets: mixed 
    // --- specialCases: timespan.start == timespan.end
    @Test
    public void testInTimespanMultipleResults_03() {
        Timespan sameTimespan = new Timespan(d2, d2);

        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet21, tweet2, tweet4, tweet23), sameTimespan);
        assertEquals("expected list size equals 3", 3, inTimespan.size());
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet21));
        assertEquals("expected same order", 1, inTimespan.indexOf(tweet2));
        assertEquals("expected same order", 2, inTimespan.indexOf(tweet23));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    // --- words.size() = 0
    @Test
    public void testContainingNoResults_00() {

        List<Tweet> containing = Filter.containing(emptyList(), emptyList());
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    // --- words.size() = 1
    @Test
    public void testContainingNoResults_01() {
        List<Tweet> containing = Filter.containing(emptyList(), unmodifiableList(Arrays.asList("easy")));
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 0
    // --- words.size() > 1
    @Test
    public void testContainingNoResults_02() {
        List<Tweet> containing = Filter.containing(emptyList(), unmodifiableList(Arrays.asList("easy", "normal")));
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- words.size() = 0
    @Test
    public void testContainingNoResults_03() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)), emptyList());
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- words.size() = 1
    @Test
    public void testContainingNoResults_04() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)),
            unmodifiableList(Arrays.asList("easy")));
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() = 1
    // --- words.size() > 1
    @Test
    public void testContainingNoResults_05() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)),
            unmodifiableList(Arrays.asList("easy", "normal")));
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- words.size() = 0
    @Test
    public void testContainingNoResults_06() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), emptyList());
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- words.size() = 1
    @Test
    public void testContainingNoResults_07() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), unmodifiableList(Arrays.asList("easy")));
        assertTrue("expected empty list", containing.isEmpty());

    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 0
    // --- tweets.size() > 1
    // --- words.size() > 1
    @Test
    public void testContainingNoResults_08() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), unmodifiableList(Arrays.asList("easy", "normal")));
        assertTrue("expected empty list", containing.isEmpty());
    }

    // - Test containing
    // - covers
    // --- resultList.size() = 1
    // --- tweets.size() = 1
    // --- words.size() = 1
    // --- The target tweet's position in the input tweets: 0 and tweets.size() - 1 and all
    // --- The word's position in the target tweet's text position: 0
    // --- specialCases: The text of a tweet in tweets contains a word in words, but the case of the two is different
    @Test
    public void testContainingSingleResult_00() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)), unmodifiableList(Arrays.asList("IS")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- words.size() = 1
    // --- The target tweet's position in the input tweets: 0 and tweets.size() - 1 and all
    // --- The word's position in the target tweet's text position: text.size() - 1
    // --- specialCases: None
    @Test
    public void testContainingSingleResult_01() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)), unmodifiableList(Arrays.asList("much?")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- words.size() = 1
    // --- The target tweet's position in the input tweets: 0 and tweets.size() - 1 and all
    // --- The word's position in the target tweet's text position: > 0 and < text.size() - 1
    // --- specialCases: None
    @Test
    public void testContainingSingleResult_02() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1)), unmodifiableList(Arrays.asList("about")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- The word's position in the target tweet's text position: mixed
    // --- specialCases: None
    @Test
    public void testContainingSingleResult_03() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet52)), unmodifiableList(Arrays.asList("hope")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet52));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- The word's position in the target tweet's text position: all
    // --- specialCases: None
    @Test
    public void testContainingSingleResult_04() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet24)), unmodifiableList(Arrays.asList("run")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet24));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- words.size() = 1
    // --- specialCases: None
    // --- The target tweet's position in the input tweets: 0
    @Test
    public void testContainingSingleResult_05() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), unmodifiableList(Arrays.asList("reasonable")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- words.size() = 1
    // --- specialCases: None
    // --- The target tweet's position in the input tweets: tweets.size() - 1
    @Test
    public void testContainingSingleResult_06() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), unmodifiableList(Arrays.asList("30")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet2));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- words.size() = 1
    // --- specialCases: None
    // --- The target tweet's position in the input tweets: >0 and <tweets.size() - 1
    @Test
    public void testContainingSingleResult_07() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2, tweet3)), unmodifiableList(Arrays.asList("@mouse")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet2));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() = 1
    // --- words.size() > 1
    // --- specialCases: There exists the same word in words
    @Test
    public void testContainingSingleResult_08() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet24)), unmodifiableList(Arrays.asList("run", "pig", "run")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet24));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() = 1
    // --- tweets.size() > 1
    // --- words.size() > 1
    // --- specialCases: The text of a tweet in tweets contains a word in words, but the case of the two is different
    @Test
    public void testContainingSingleResult_09() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet2)), unmodifiableList(Arrays.asList("ReasoNabLe", "Minions")));
        assertEquals("expected list size equals 1", 1, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- The target tweet's position in the input tweets: mixed
    // --- words.size() = 1
    // --- specialCases: The text of a tweet in tweets contains a word in words, but the case of the two is different
    @Test
    public void testContainingMultipleResults_00() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet21, tweet53, tweet22, tweet52)), unmodifiableList(Arrays.asList("IS")));
        assertEquals("expected list size equals 3", 3, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
        assertEquals("expected same order", 1, containing.indexOf(tweet53));
        assertEquals("expected same order", 2, containing.indexOf(tweet52));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- The target tweet's position in the input tweets: mixed
    // --- words.size() > 1
    // --- specialCases: A word in the words is the subset the text in a tweet, and the tweet is not at the target
    @Test
    public void testContainingMultipleResults_01() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet21, tweet53, tweet22, tweet52)), unmodifiableList(Arrays.asList("is", "@snake")));
        assertFalse("Except tweet22 not in the result", containing.contains(tweet22));
        assertEquals("expected list size equals 4", 4, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
        assertEquals("expected same order", 1, containing.indexOf(tweet21));
        assertEquals("expected same order", 2, containing.indexOf(tweet53));
        assertEquals("expected same order", 3, containing.indexOf(tweet52));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- The target tweet's position in the input tweets: all
    // --- words.size() = 1
    @Test
    public void testContainingMultipleResults_02() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet52, tweet53)), unmodifiableList(Arrays.asList("is")));
        assertEquals("expected list size equals 3", 3, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
        assertEquals("expected same order", 1, containing.indexOf(tweet52));
        assertEquals("expected same order", 2, containing.indexOf(tweet53));
    }

    // - Test containing
    // -- covers
    // --- resultList.size() > 1
    // --- tweets.size() > 1
    // --- The target tweet's position in the input tweets: all
    // --- words.size() > 1
    // --- specialCases: The text of a tweet in tweets contains a word in words, but the case of the two is different
    @Test
    public void testContainingMultipleResults_03() {
        List<Tweet> containing = Filter.containing(unmodifiableList(Arrays.asList(tweet1, tweet21, tweet53, tweet23, tweet52)), unmodifiableList(Arrays.asList("is", "@snake")));
        assertEquals("expected list size equals 5", 5, containing.size());
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
        assertEquals("expected same order", 1, containing.indexOf(tweet21));
        assertEquals("expected same order", 2, containing.indexOf(tweet53));
        assertEquals("expected same order", 3, containing.indexOf(tweet23));
        assertEquals("expected same order", 4, containing.indexOf(tweet52));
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
