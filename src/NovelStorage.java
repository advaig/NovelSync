
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NovelStorage {
    private static final Pattern CSV_ROW = Pattern.compile(
            "^\"((?:[^\"]|\"\")*)\",(\\d+),(\\d+)$");

    public static void save(String filename, List<Novel> novels)
            throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("title,currentChapter,totalChapters");

        for (Novel novel : novels) {
            // Escape quotes so titles containing commas or quotes remain valid CSV.
            String title = novel.getTitle().replace("\"", "\"\"");
            lines.add("\"" + title + "\"," + novel.getCurrentChapter()
                    + "," + novel.getTotalChapters());
        }

        Files.write(Path.of(filename), lines, StandardCharsets.UTF_8);
    }

    public static List<Novel> load(String filename) throws IOException {
        List<Novel> novels = new ArrayList<>();
        Path path = Path.of(filename);

        // A missing file is normal when someone runs NovelSync for the first time.
        if (!Files.exists(path)) {
            return novels;
        }

        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();

            if (line.isEmpty()
                    || (i == 0 && line.equals("title,currentChapter,totalChapters"))) {
                continue;
            }

            Matcher match = CSV_ROW.matcher(line);

            if (!match.matches()) {
                System.err.println("Skipping invalid row " + (i + 1));
                continue;
            }

            try {
                String title = match.group(1).replace("\"\"", "\"");
                int current = Integer.parseInt(match.group(2));
                int total = Integer.parseInt(match.group(3));

                if (title.isBlank() || current < 0 || total < 0
                        || current > total) {
                    System.err.println("Skipping invalid row " + (i + 1));
                    continue;
                }

                novels.add(new Novel(title, current, total));
            } catch (NumberFormatException e) {
                System.err.println("Skipping invalid numbers on row " + (i + 1));
            }
        }

        return novels;
    }
}
