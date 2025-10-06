package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for Extract.getTimespan() and Extract.getMentionedUsers().
 */
public class ExtractTest {

    @Test
    public void testGetTimespan_twoTweetsOrdered() {
        Instant t1 = Instant.parse("2016-02-17T10:00:00Z");
        Instant t2 = Instant.parse("2016-02-17T11:00:00Z");
        Tweet tweet1 = new Tweet(1, "alice", "first", t1);
        Tweet tweet2 = new Tweet(2, "bob", "second", t2);

        List<Tweet> tweets = Arrays.asList(tweet1, tweet2);

        Timespan span = Extract.getTimespan(tweets);

        assertEquals("start must be earliest time", t1, span.getStart());
        assertEquals("end must be latest time", t2, span.getEnd());
    }

    @Test
    public void testGetTimespan_unorderedList() {
        Instant earlier = Instant.parse("2016-02-17T08:00:00Z");
        Instant later = Instant.parse("2016-02-17T20:00:00Z");
        Tweet a = new Tweet(11, "u1", "a", later);
        Tweet b = new Tweet(12, "u2", "b", earlier);

        List<Tweet> tweets = Arrays.asList(a, b);

        Timespan span = Extract.getTimespan(tweets);

        assertEquals(earlier, span.getStart());
        assertEquals(later, span.getEnd());
    }

    @Test
    public void testGetTimespan_singleTweet() {
        Instant t = Instant.parse("2016-02-17T12:34:56Z");
        Tweet tweet = new Tweet(5, "solo", "only", t);

        Timespan span = Extract.getTimespan(Collections.singletonList(tweet));

        assertEquals(t, span.getStart());
        assertEquals(t, span.getEnd());
    }

    /* ---------- Tests for mentions ---------- */

    @Test
    public void testGetMentionedUsers_none() {
        Tweet t = new Tweet(1, "a", "no mention here", Instant.parse("2016-02-17T10:00:00Z"));
        Set<String> mentions = Extract.getMentionedUsers(Collections.singletonList(t));
        assertTrue("should be empty", mentions.isEmpty());
    }

    @Test
    public void testGetMentionedUsers_simpleAndCaseInsensitive() {
        Tweet t = new Tweet(2, "a", "Hello @Bob and @ALICE", Instant.parse("2016-02-17T10:05:00Z"));
        Set<String> mentions = Extract.getMentionedUsers(Collections.singletonList(t));
        Set<String> expected = new HashSet<>(Arrays.asList("bob", "alice"));
        assertEquals(expected, mentions);
    }

    @Test
    public void testGetMentionedUsers_punctuationAndUnderscoreAndDigits() {
        Tweet t = new Tweet(3, "a", "@user_1, meet @User2.", Instant.parse("2016-02-17T10:10:00Z"));
        Set<String> mentions = Extract.getMentionedUsers(Collections.singletonList(t));
        Set<String> expected = new HashSet<>(Arrays.asList("user_1", "user2"));
        assertEquals(expected, mentions);
    }

    @Test
    public void testGetMentionedUsers_notEmailAnd_noPrecedingUsernameChar() {
        // Email should not count. Also "a@bob" should not count because preceding char 'a' is username-char.
        Tweet t1 = new Tweet(4, "a", "contact me at bitdiddle@mit.edu", Instant.parse("2016-02-17T10:20:00Z"));
        Tweet t2 = new Tweet(5, "a", "prefixa@carol should not match", Instant.parse("2016-02-17T10:21:00Z"));
        List<Tweet> list = Arrays.asList(t1, t2);
        Set<String> mentions = Extract.getMentionedUsers(list);
        assertTrue("no mentions expected", mentions.isEmpty());
    }

    @Test
    public void testGetMentionedUsers_multipleTweetsAggregate() {
        Tweet t1 = new Tweet(6, "a", "Hi @x", Instant.parse("2016-02-17T10:30:00Z"));
        Tweet t2 = new Tweet(7, "b", "Hello @Y and @x", Instant.parse("2016-02-17T10:40:00Z"));
        Set<String> mentions = Extract.getMentionedUsers(Arrays.asList(t1, t2));
        Set<String> expected = new HashSet<>(Arrays.asList("x", "y"));
        assertEquals(expected, mentions);
    }
}
