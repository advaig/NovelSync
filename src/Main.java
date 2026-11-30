
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String SAVE_FILE = "novels.csv";
    private static final String EXPORT_FILE = "goodreads_export.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Novel> novels;

        try {
            novels = NovelStorage.load(SAVE_FILE);
        } catch (IOException e) {
            System.out.println("Could not load your library: " + e.getMessage());
            return;
        }

        System.out.println("Welcome to NovelSync!");

        boolean running = true;

        while (running) {
            System.out.println("\n=== NovelSync ===");
            System.out.println("1. Add a novel");
            System.out.println("2. View my library");
            System.out.println("3. Update reading progress");
            System.out.println("4. Save library");
            System.out.println("5. Export to Goodreads CSV");
            System.out.println("6. Import from NovelPhoenix");
            System.out.println("7. View Reading Statistics");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addNovel(scanner, novels);
                    break;
                case "2":
                    viewLibrary(novels);
                    break;
                case "3":
                    updateProgress(scanner, novels);
                    break;
                case "4":
                    saveLibrary(novels);
                    break;
                case "5":
                    exportGoodreads(novels);
                    break;
                case "6":
                    importNovelPhoenix(scanner, novels);
                    break;
                case "7":
                    ReadingStats.showStats(novels);
                    break;
                case "8":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option, try again.");
            }
        }

        System.out.println("Goodbye!");
        scanner.close();
    }

    private static void addNovel(Scanner scanner, List<Novel> novels) {
        System.out.print("Novel title: ");

        if (!scanner.hasNextLine()) {
            return;
        }

        String title = scanner.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Title cannot be empty.");
            return;
        }

        for (Novel novel : novels) {
            if (novel.getTitle().equalsIgnoreCase(title)) {
                System.out.println("That novel is already in your library.");
                return;
            }
        }

        Integer total = readNumber(scanner, "Total chapters: ",
                1, Integer.MAX_VALUE);

        if (total == null) {
            return;
        }

        Integer current = readNumber(scanner, "Current chapter: ",
                0, total);

        if (current == null) {
            return;
        }

        novels.add(new Novel(title, current, total));
        System.out.println("Novel added!");
        saveLibrary(novels);
    }

    private static void viewLibrary(List<Novel> novels) {
        if (novels.isEmpty()) {
            System.out.println("Your library is empty.");
            return;
        }

        System.out.println("\n=== Your Library ===");

        for (int i = 0; i < novels.size(); i++) {
            System.out.println((i + 1) + ". " + novels.get(i));
        }
    }

    private static void updateProgress(Scanner scanner, List<Novel> novels) {
        if (novels.isEmpty()) {
            System.out.println("Add a novel first.");
            return;
        }

        viewLibrary(novels);

        Integer selection = readNumber(scanner, "Select novel number: ",
                1, novels.size());

        if (selection == null) {
            return;
        }

        Novel selected = novels.get(selection - 1);

        Integer chapter = readNumber(scanner, "New chapter: ",
                0, selected.getTotalChapters());

        if (chapter == null) {
            return;
        }

        selected.updateChapter(chapter);
        System.out.println("Progress updated!");
        saveLibrary(novels);
    }

    private static void importNovelPhoenix(Scanner scanner,
                                            List<Novel> novels) {
        System.out.print("Path to NovelPhoenix HTML file: ");

        if (!scanner.hasNextLine()) {
            return;
        }

        String filename = scanner.nextLine().trim();

        // Windows may include quotes around copied file paths.
        if (filename.length() >= 2
                && filename.startsWith("\"")
                && filename.endsWith("\"")) {
            filename = filename.substring(1, filename.length() - 1);
        }

        if (filename.isEmpty()) {
            System.out.println("Please enter a file path.");
            return;
        }

        try {
            List<Novel> imported = NovelPhoenixImporter.importFile(filename);

            int added = 0;
            int updated = 0;

            for (Novel newNovel : imported) {
                int existingIndex = -1;

                for (int i = 0; i < novels.size(); i++) {
                    if (novels.get(i).getTitle()
                            .equalsIgnoreCase(newNovel.getTitle())) {
                        existingIndex = i;
                        break;
                    }
                }

                if (existingIndex == -1) {
                    novels.add(newNovel);
                    added++;
                } else {
                    // Replace the entry so changes to total chapter counts
                    // are saved alongside the latest reading progress.
                    novels.set(existingIndex, newNovel);
                    updated++;
                }
            }

            System.out.println("NovelPhoenix import successful!");
            System.out.println("New novels: " + added);
            System.out.println("Updated novels: " + updated);
            System.out.println("Total in library: " + novels.size());

            saveLibrary(novels);

        } catch (IOException | InvalidPathException e) {
            System.out.println("Import failed: " + e.getMessage());
            System.out.println("Check that the HTML file exists and is valid.");
        }
    }

    private static void exportGoodreads(List<Novel> novels) {
        if (novels.isEmpty()) {
            System.out.println("Your library is empty. Add a novel first.");
            return;
        }

        try {
            GoodreadsExporter.export(EXPORT_FILE, novels);
            System.out.println("Goodreads CSV exported successfully!");
            System.out.println("File saved as: " + EXPORT_FILE);
            System.out.println("Note: Add book identifiers before attempting");
            System.out.println("to import this CSV into Goodreads.");
        } catch (IOException e) {
            System.out.println("Could not export CSV: " + e.getMessage());
        }
    }

    private static Integer readNumber(Scanner scanner, String prompt,
                                      int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                return null;
            }

            String input = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(input);

                if (number >= minimum && number <= maximum) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Invalid input and out-of-range numbers share a retry prompt.
            }

            System.out.println("Enter a valid number between "
                    + minimum + " and " + maximum + ".");
        }
    }

    private static void saveLibrary(List<Novel> novels) {
        try {
            NovelStorage.save(SAVE_FILE, novels);
            System.out.println("Library saved!");
        } catch (IOException e) {
            System.out.println("Could not save library: " + e.getMessage());
        }
    }
}
