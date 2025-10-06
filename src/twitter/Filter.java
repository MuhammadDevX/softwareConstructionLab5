package twitter;
import java.util.regex.Pattern;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Filter consists of methods that filter a list of tweets for those matching a condition.
 */
public class Filter {

    /**
     * Find tweets written by a particular user.
     *
     * @param tweets a list of tweets with distinct ids, not modified by this method.
     * @param username Twitter username, required to be a valid Twitter username.
     * @return all and only the tweets whose author is username (case-insensitive),
     *         in the same order as input.
     */
    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        if (tweets == null || username == null)
            return new ArrayList<>();

        // Why: Twitter usernames are case-insensitive.
        String target = username.toLowerCase(Locale.ROOT);

        return tweets.stream()
                .filter(tweet -> tweet.getAuthor().toLowerCase(Locale.ROOT).equals(target))
                .collect(Collectors.toList());
    }

    /**
     * Find tweets that were sent during a particular timespan.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @param timespan timespan to check.
     * @return all and only the tweets that fall within the start and end time (inclusive),
     *         in the same order as input.
     */
    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        if (tweets == null || timespan == null)
            return new ArrayList<>();

        Instant start = timespan.getStart();
        Instant end = timespan.getEnd();

        return tweets.stream()
                .filter(tweet -> !tweet.getTimestamp().isBefore(start) && !tweet.getTimestamp().isAfter(end))
                .collect(Collectors.toList());
    }

    /**
     * Find tweets that contain certain words.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @param words list of words to search for in the tweets.
     * @return all and only the tweets whose text includes at least one word
     *         from the list (case-insensitive), in same order as input.
     */
    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        if (tweets == null || words == null || words.isEmpty())
            return new ArrayList<>();

        // Lowercase all search words for case-insensitive comparison
        List<String> lowerWords = words.stream()
                .map(w -> w.toLowerCase(Locale.ROOT))
                .collect(Collectors.toList());

        return tweets.stream()
                .filter(tweet -> {
                    String textLower = tweet.getText().toLowerCase(Locale.ROOT);
                    for (String word : lowerWords) {
                        // Check if tweet text contains word as a standalone token
                        if (textLower.matches(".*\\b" + Pattern.quote(word) + "\\b.*")) {
                            return true;
                        }
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }
}
