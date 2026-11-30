
import java.util.List;

public class ReadingStats {

    public static void showStats(List<Novel> novels) {
        if (novels.isEmpty()) {
            System.out.println("Your library is empty. No statistics yet.");
            return;
        }

        int totalRead = 0;
        int totalChapters = 0;
        int completed = 0;
        double totalProgress = 0;

        for (Novel novel : novels) {
            totalRead += novel.getCurrentChapter();
            totalChapters += novel.getTotalChapters();
            totalProgress += novel.getProgress();

            if (novel.getTotalChapters() > 0
                    && novel.getCurrentChapter() == novel.getTotalChapters()) {
                completed++;
            }
        }

        int remaining = totalChapters - totalRead;
        double averageProgress = totalProgress / novels.size();

        System.out.println("\n=== Reading Statistics ===");
        System.out.println("Total novels: " + novels.size());
        System.out.println("Chapters read: " + totalRead);
        System.out.println("Chapters remaining: " + remaining);
        System.out.println("Completed novels: " + completed);
        System.out.printf("Average progress: %.1f%%%n", averageProgress);
    }
}
