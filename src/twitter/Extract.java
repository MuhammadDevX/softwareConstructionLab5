package twitter;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extract consists of methods that extract information from a list of tweets.
 */
public class Extract {

    /**
     * Get the time period spanned by tweets.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return a minimum-length time interval that contains the timestamp of
     *         every tweet in the list.
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        // Why: The spec allows freedom for empty lists, but tests should provide at least one tweet.
        if (tweets == null || tweets.isEmpty()) {
            throw new IllegalArgumentException("tweets must not be null or empty");
        }

        // Start with the first tweet's time.
        Instant start = tweets.get(0).getTimestamp(); // Why: use first item as initial min.
        Instant end = start; // Why: set end equal to start initially.

        // Loop to find min and max.
        for (Tweet t : tweets) {
            Instant ts = t.getTimestamp();              // Why: get time of this tweet.
            if (ts.isBefore(start)) {                   // Why: check if this time is earlier.
                start = ts;                             // Why: update earliest time.
            }
            if (ts.isAfter(end)) {                      // Why: check if this time is later.
                end = ts;                               // Why: update latest time.
            }
        }

        // Return a Timespan from earliest to latest.
        return new Timespan(start, end);               // Why: Timespan holds start and end instants.
    }

    /**
     * Get usernames mentioned in a list of tweets.
     *
     * @param tweets list of tweets with distinct ids, not modified by this method.
     * @return the set of usernames who are mentioned in the text of the tweets.
     *         Usernames are returned in lowercase and appear at most once.
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        Set<String> mentions = new HashSet<>();          // Why: use a set to avoid duplicates.
        if (tweets == null) {
            return mentions;                             // Why: return empty set for null input.
        }

        /*
         * Regex explanation:
         *  (?:^|[^A-Za-z0-9_])   -> start of string OR a char that is not username-char
         *  @([A-Za-z0-9_]+)      -> '@' followed by one or more username chars; capture username
         *  (?![A-Za-z0-9_])      -> negative lookahead: next char must NOT be a username char
         *
         * This follows the spec: mention cannot be immediately preceded or followed by
         * a username-valid character. Pattern is case-insensitive because Twitter
         * usernames are case-insensitive.
         */
        Pattern p = Pattern.compile(
            "(?:^|[^A-Za-z0-9_])@([A-Za-z0-9_]+)(?![A-Za-z0-9_])",
            Pattern.CASE_INSENSITIVE
        );

        for (Tweet t : tweets) {
            String text = t.getText();                    // Why: get tweet text.
            Matcher m = p.matcher(text);                  // Why: create matcher for this text.
            while (m.find()) {                            // Why: find all matches.
                String user = m.group(1).toLowerCase();  // Why: group(1) is the username; lowercase it.
                mentions.add(user);                      // Why: add to set (no duplicates).
            }
        }

        return mentions;                                 // Why: return the final set.
    }
}
