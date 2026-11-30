
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class NovelStorageTest {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("novelsync-test-", ".csv");

        try {
            List<Novel> novels = new ArrayList<>();
            novels.add(new Novel("Lord of the Mysteries", 1200, 1432));
            novels.add(new Novel("Test, \"Novel\"", 50, 100));

            NovelStorage.save(file.toString(), novels);

            List<Novel> loaded = NovelStorage.load(file.toString());

            if (loaded.size() != 2) {
                throw new AssertionError("Incorrect number of novels loaded");
            }

            if (!loaded.get(0).getTitle().equals("Lord of the Mysteries")) {
                throw new AssertionError("First novel title incorrect");
            }

            if (loaded.get(0).getCurrentChapter() != 1200) {
                throw new AssertionError("Reading progress was not saved");
            }

            if (!loaded.get(1).getTitle().equals("Test, \"Novel\"")) {
                throw new AssertionError("Special characters were not preserved");
            }

            Files.delete(file);

            if (!NovelStorage.load(file.toString()).isEmpty()) {
                throw new AssertionError("Missing file was not handled");
            }

            System.out.println("All NovelStorage tests passed!");
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
