import java.util.List;

public class NovelPhoenixImporterTest {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Please provide an HTML file.");
            return;
        }

        List<Novel> novels = NovelPhoenixImporter.importFile(args[0]);

        System.out.println("Imported " + novels.size() + " novels:");

        for (Novel novel : novels) {
            System.out.println(novel);
        }
    }
}