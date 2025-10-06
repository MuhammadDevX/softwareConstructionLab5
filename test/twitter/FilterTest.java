package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

/**
 * Tests for Filter methods.
 * 
 * Partition strategy:
 * 
 * writtenBy:
 *  - 0, 1, many tweets
 *  - username present / not present / case-insensitive
 * 
 * inTimespan:
 *  - tweet before / inside / after
 *  - edge case: tweet exactly at start/end
 * 
 * containing:
 *  - no words
 *  - one word matches / multiple words
 *  - case-insensitive
 *  - word as part of another word
 */
public class FilterTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");

    private static final Tweet tweet1 = new Tweet(1, "alyssa", "talk about data", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "Data rules!", d2);
    private static final Tweet tweet3 = new Tweet(3, "ALYSSA", "Machine learning", d3);

    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2, tweet3);
        List<Tweet> result = Filter.writtenBy(tweets, "alyssa");

        assertEquals(2, result.size());
        assertTrue(result.contains(tweet1));
        assertTrue(result.contains(tweet3));
    }

    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> result = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "charlie");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testInTimespanWithinRange() {
        Timespan tspan = new Timespan(d1, d3);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), tspan);
        assertEquals(3, result.size());
    }

    @Test
    public void testInTimespanBoundaryInclusive() {
        Timespan tspan = new Timespan(d1, d2);
        List<Tweet> result = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), tspan);

        // tweet3 is outside, tweet1 and tweet2 are inside
        assertEquals(2, result.size());
        assertTrue(result.contains(tweet1));
        assertTrue(result.contains(tweet2));
    }

    @Test
    public void testContainingSingleWordMatch() {
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2, tweet3);
        List<Tweet> result = Filter.containing(tweets, Arrays.asList("data"));

        assertEquals(2, result.size());
        assertTrue(result.contains(tweet1));
        assertTrue(result.contains(tweet2));
    }

    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("DATA"));
        assertEquals(2, result.size());
    }

    @Test
    public void testContainingPartialWordNotMatch() {
        Tweet t = new Tweet(9, "a", "I love database design", d1);
        List<Tweet> result = Filter.containing(Collections.singletonList(t), Arrays.asList("data"));
        // should not match because "data" is part of "database"
        assertTrue(result.isEmpty());
    }

    @Test
    public void testContainingNoWordsList() {
        List<Tweet> result = Filter.containing(Arrays.asList(tweet1, tweet2), Collections.emptyList());
        assertTrue(result.isEmpty());
    }
}
