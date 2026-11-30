
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NovelPhoenixImporter {
    private static final Pattern ROW = Pattern.compile(
            "(?is)<li\\b[^>]*class\\s*=\\s*[\"'][^\"']*\\btrow\\b[^\"']*[\"'][^>]*>(.*?)</li>");

    private static final Pattern TITLE = Pattern.compile(
            "(?is)<div\\b[^>]*class\\s*=\\s*[\"'][^\"']*\\bnovel-title\\b[^\"']*[\"'][^>]*>.*?<span\\b[^>]*class\\s*=\\s*[\"'][^\"']*\\btext1row\\b[^\"']*[\"'][^>]*>(.*?)</span>");

    private static final Pattern PROGRESS = Pattern.compile(
            "(?is)<span\\b[^>]*class\\s*=\\s*[\"'][^\"']*\\bchprog\\b[^\"']*[\"'][^>]*>");

    private static final Pattern CHAPTERS = Pattern.compile(
            "(\\d+)\\s*/\\s*(\\d+)");

    public static List<Novel> importFile(String filename)
            throws IOException {
        String html = Files.readString(
                Path.of(filename), StandardCharsets.UTF_8);

        List<Novel> novels = new ArrayList<>();
        Set<String> seenTitles = new HashSet<>();
        Matcher rows = ROW.matcher(html);

        while (rows.find()) {
            String row = rows.group(1);

            Matcher titleMatch = TITLE.matcher(row);
            Matcher progressMatch = PROGRESS.matcher(row);

            // Skip incomplete entries instead of importing incorrect progress.
            if (!titleMatch.find() || !progressMatch.find()) {
                continue;
            }

            String title = decodeHtml(titleMatch.group(1)).trim();

            int start = progressMatch.end();
            int end = row.indexOf("</div>", start);
            String progressSection = row.substring(
                    start, end >= 0 ? end : row.length());

            Matcher chapters = CHAPTERS.matcher(progressSection);

            if (!chapters.find() || title.isEmpty()) {
                continue;
            }

            try {
                int current = Integer.parseInt(chapters.group(1));
                int total = Integer.parseInt(chapters.group(2));

                if (total <= 0 || current < 0 || current > total) {
                    continue;
                }

                if (seenTitles.add(title.toLowerCase(java.util.Locale.ROOT))) {
                    novels.add(new Novel(title, current, total));
                }
            } catch (NumberFormatException e) {
                // Ignore chapter values too large to fit in an integer.
            }
        }

        if (novels.isEmpty()) {
            throw new IOException(
                    "No valid novels found. Check the saved NovelPhoenix HTML.");
        }

        return novels;
    }

    private static String decodeHtml(String text) {
        // Decode common HTML entities used in novel titles.
        return text.replaceAll("(?s)<[^>]*>", "")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replaceAll("\\s+", " ");
    }
}
