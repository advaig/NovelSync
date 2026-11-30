
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GoodreadsExporterTest {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("goodreads-test-", ".csv");

        try {
            List<Novel> novels = List.of(
                new Novel("Lord of the Mysteries", 1250, 1432),
                new Novel("Test, Novel", 100, 100)
            );

            GoodreadsExporter.export(file.toString(), novels);

            List<String> lines = Files.readAllLines(file);

            if (lines.size() != 3) {
                throw new AssertionError("Incorrect number of CSV rows");
            }

            if (!lines.get(1).contains("currently-reading")
                    || !lines.get(1).contains("Chapter 1250/1432")) {
                throw new AssertionError("Reading progress not exported");
            }

            if (!lines.get(2).contains("\"Test, Novel\"")
                    || !lines.get(2).contains("\"read\"")) {
                throw new AssertionError("CSV formatting incorrect");
            }

            System.out.println("All Goodreads export tests passed!");
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
