public class NovelTest {
    public static void main(String[] args) {
        Novel novel = new Novel("Test Novel", 350, 1000);

        if (novel.getProgress() != 35.0) {
            throw new AssertionError("Progress calculation failed");
        }

        novel.updateChapter(400);
        if (novel.getCurrentChapter() != 400) {
            throw new AssertionError("Chapter update failed");
        }

        novel.updateChapter(1001);
        if (novel.getCurrentChapter() != 400) {
            throw new AssertionError("Invalid chapter was accepted");
        }

        Novel empty = new Novel("Empty Novel", 0, 0);
        if (empty.getProgress() != 0.0) {
            throw new AssertionError("Empty novel calculation failed");
        }

        System.out.println("All Novel tests passed!");
    }
}