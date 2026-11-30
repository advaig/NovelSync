
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GoodreadsExporter {

    public static void export(String filename, List<Novel> novels)
            throws IOException {
        List<String> lines = new ArrayList<>();

        lines.add("Title,Author,ISBN,ISBN13,Bookshelves,"
                + "Exclusive Shelf,Private Notes");

        for (Novel novel : novels) {
            String shelf;

            if (novel.getCurrentChapter() == 0) {
                shelf = "to-read";
            } else if (novel.getCurrentChapter()
                    == novel.getTotalChapters()) {
                shelf = "read";
            } else {
                shelf = "currently-reading";
            }

            // Goodreads tracks books rather than individual chapters,
            // so chapter progress is preserved in the notes field.
            String notes = String.format(
                    "Chapter %d/%d (%.1f%%)",
                    novel.getCurrentChapter(),
                    novel.getTotalChapters(),
                    novel.getProgress());

            String row = csv(novel.getTitle())
                    + ",,,,"
                    + "," + csv(shelf)
                    + "," + csv(notes);

            lines.add(row);
        }

        Files.write(Path.of(filename), lines,
                StandardCharsets.UTF_8);
    }

    private static String csv(String value) {
        // Quoting fields prevents titles containing commas or quotes
        // from breaking the CSV structure.
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
