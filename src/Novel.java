public class Novel {
    private String title;
    private int currentChapter;
    private int totalChapters;

    public Novel(String title, int currentChapter, int totalChapters) {
        this.title = title;
        this.currentChapter = currentChapter;
        this.totalChapters = totalChapters;
    }

    public String getTitle() {
        return title;
    }

    public int getCurrentChapter() {
        return currentChapter;
    }

    public int getTotalChapters() {
        return totalChapters;
    }

    public double getProgress() {
        if (totalChapters == 0) {
            return 0;
        }
        return (double) currentChapter / totalChapters * 100;
    }

    public void updateChapter(int chapter) {
        if (chapter >= 0 && chapter <= totalChapters) {
            currentChapter = chapter;
        }
    }

    @Override
    public String toString() {
        return String.format("%s - Chapter %d/%d (%.1f%%)",
                title, currentChapter, totalChapters, getProgress());
    }
}