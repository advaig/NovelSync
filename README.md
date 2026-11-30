
# NovelSync

NovelSync is a Java command-line application that imports reading progress from NovelPhoenix, tracks web novels locally, and exports reading information to a Goodreads-style CSV file.

## The Problem

Web novels can have hundreds or thousands of chapters, and keeping track of reading progress across different websites can get annoying. Readers might follow multiple novels at once and have trouble remembering their current chapters or how close they are to finishing.

NovelSync solves this by letting users keep their novels and reading progress in one place. It can import progress from a saved NovelPhoenix library page, track chapters locally, and export the information for use with Goodreads.

## How It Works

NovelSync runs in the terminal using an interactive menu.

When the application starts, it loads any previously saved novels from a local CSV file. Users can add novels manually or import their library from a saved NovelPhoenix HTML page.

The importer extracts each novel's title, current chapter, and total chapters. The program then calculates reading progress and stores the information locally.

Users can update their chapters, view their library, check reading statistics, and generate a Goodreads-style CSV export.

### System Diagram

![NovelSync System Diagram](docs/system-diagram.png)

The original HW9 system diagram is also available in [System_Diagram.pdf](System_Diagram.pdf).

The architecture changed slightly during development. The original plan used jsoup and Apache Commons CSV, but the finished implementation uses Java's built-in regex and file I/O tools instead. This made the project simpler to set up and run without external dependencies.

## Features

### Core MVP

- Import novel titles and chapter progress from saved NovelPhoenix HTML pages
- Add novels manually
- View saved novels and their reading progress
- Calculate reading completion percentages
- Update the current chapter of a novel
- Save and reload the library using CSV files
- Export reading information to a Goodreads-style CSV file
- Handle invalid inputs, missing files, and duplicate novels

### Additional Feature

Reading Statistics was implemented after the MVP on a separate feature branch.

The statistics feature displays:

- Total novels in the library
- Total chapters read
- Total chapters remaining
- Number of completed novels
- Average reading progress across all novels

## Tech Stack

- Language: Java 21
- Libraries: Java Standard Library
- HTML Parsing: Java regex and string processing
- Data Storage: Local CSV files
- Development Tools: Git, GitHub, PowerShell
- External Website: NovelPhoenix
- Export Target: Goodreads-style CSV

No external Java libraries are required.

## Project Structure

```text
NovelSync/
|-- src/
|   |-- Main.java
|   |-- Novel.java
|   |-- NovelStorage.java
|   |-- NovelPhoenixImporter.java
|   |-- GoodreadsExporter.java
|   |-- ReadingStats.java
|
|-- tests/
|   |-- NovelTest.java
|   |-- NovelStorageTest.java
|   |-- NovelPhoenixImporterTest.java
|   |-- GoodreadsExporterTest.java
|   |-- ReadingStatsTest.java
|
|-- docs/
|   |-- system-diagram.png
|
|-- README.md
|-- Eisenhower_Matrix.pdf
|-- System_Diagram.pdf
```

## Installation and Setup

### Requirements

You will need:

- Java JDK 21
- Git
- A terminal such as PowerShell, Command Prompt, or a Linux/macOS terminal

First, verify Java is installed:

```powershell
java -version
javac -version
```

### Step 1: Clone the Repository

Open a terminal and run:

```powershell
git clone https://github.com/advaig/NovelSync.git
cd NovelSync
```

### Step 2: Compile the Program

On Windows PowerShell:

```powershell
javac src\*.java
```

On macOS or Linux:

```bash
javac src/*.java
```

### Step 3: Run NovelSync

Run:

```powershell
java -cp src Main
```

The program should display:

```text
Welcome to NovelSync!

=== NovelSync ===
1. Add a novel
2. View my library
3. Update reading progress
4. Save library
5. Export to Goodreads CSV
6. Import from NovelPhoenix
7. View Reading Statistics
8. Exit
Choose an option:
```

The application works without a NovelPhoenix account when adding novels manually.

## Example Usage

### Adding a Novel

Select option 1 and enter the following:

```text
Novel title: Lord of the Mysteries
Total chapters: 1432
Current chapter: 1250

Novel added!
Library saved!
```

### Viewing Reading Progress

Select option 2:

```text
=== Your Library ===
1. Lord of the Mysteries - Chapter 1250/1432 (87.3%)
```

### Updating Reading Progress

Select option 3, choose the novel, and enter the new chapter number.

NovelSync updates the reading percentage and automatically saves the new progress.

The library is stored in `novels.csv`, allowing reading progress to persist between sessions.

## Importing from NovelPhoenix

NovelSync can import reading information directly from a saved NovelPhoenix library page.

### Step 1: Save the Library Page

1. Open NovelPhoenix in your browser.
2. Sign in and navigate to your Library page.
3. Press Ctrl + S.
4. Select "Webpage, HTML Only" as the save type.
5. Save the file somewhere accessible on your computer.

For example:

```text
novelphoenix-library.html
```

### Step 2: Import the File

Start NovelSync and select option 6.

Enter the full path to your saved HTML file when prompted.

For example:

```text
Path to NovelPhoenix HTML file: C:\Users\YourName\Downloads\novelphoenix-library.html
```

NovelSync reads each novel's title, current chapter, and total chapters from the HTML.

An example successful import:

```text
NovelPhoenix import successful!
New novels: 4
Updated novels: 1
Total in library: 5
Library saved!
```

Example imported novel:

```text
Lord of the Mysteries - Chapter 1339/1432 (93.5%)
```

If a novel already exists, the importer updates its reading information instead of creating a duplicate.

The importer uses the NovelPhoenix HTML structure that was available during development. Changes to the website could require updates to the parser.

The program currently imports saved pages rather than automatically connecting to a live NovelPhoenix account.

## Goodreads CSV Export

Select option 5 from the main menu to export your library.

NovelSync generates:

```text
goodreads_export.csv
```

Example exported information:

```text
Title: Lord of the Mysteries
Reading Status: currently-reading
Private Notes: Chapter 1339/1432 (93.5%)
```

The CSV contains Goodreads-style fields such as Title, Author, ISBN, Exclusive Shelf, and Private Notes.

Goodreads tracks books rather than individual chapters, so NovelSync preserves chapter progress in the Private Notes field.

The export does not automatically synchronize with Goodreads. Author and ISBN fields are currently blank, so book identifiers may need to be added before Goodreads can accept the file.

## Reading Statistics

The reading statistics feature was implemented after completing the MVP.

Select option 7 from the menu to display a summary of your library.

Example:

```text
=== Reading Statistics ===
Total novels: 3
Chapters read: 150
Chapters remaining: 250
Completed novels: 1
Average progress: 50.0%
```

Statistics are calculated using the currently saved novel information.

## Testing

The project includes standalone Java tests for the main components.

On Windows PowerShell, compile the source files and tests:

```powershell
javac src\*.java
javac -cp src -d tests tests\*.java
```

Run the tests:

```powershell
java -cp "src;tests" NovelTest
java -cp "src;tests" NovelStorageTest
java -cp "src;tests" GoodreadsExporterTest
java -cp "src;tests" ReadingStatsTest
```

To test the NovelPhoenix importer, provide the path to a saved library HTML file:

```powershell
java -cp "src;tests" NovelPhoenixImporterTest "C:\path\to\novelphoenix-library.html"
```

On macOS and Linux, use `:` instead of `;` in Java classpaths.

Testing covered:

- Reading progress calculations
- Updating chapter numbers
- Invalid chapter inputs
- Saving and loading CSV data
- Missing files
- Novel titles containing special characters
- Goodreads CSV generation
- NovelPhoenix HTML importing
- Reading statistics calculations

The application was also manually tested by importing five novels from a NovelPhoenix library page, updating reading progress, saving the library, and restarting the program.

## Development Process

The project was developed in separate components rather than writing the entire application in one file.

Development began with the Novel model and progress calculations, followed by CSV storage and an interactive command-line menu.

The Goodreads exporter and NovelPhoenix HTML importer were added afterward.

Each major component was tested before being integrated into the main application.

The Reading Statistics feature was developed on the `feature/reading-stats` branch. After testing the feature and confirming that the original MVP still worked, it was merged into `main`.

The Git commit history contains the individual development milestones and implementation changes.

### Changes from the Original Plan

The original project planned to use jsoup for HTML parsing and Apache Commons CSV for exporting.

During implementation, these were replaced with standard Java tools to reduce dependencies and simplify installation.

The original idea also involved more automatic synchronization between NovelPhoenix and Goodreads. The current MVP instead uses saved NovelPhoenix HTML files and locally generated CSV exports.

This approach keeps the application functional without needing account authentication, external APIs, or additional libraries.

## Roadmap

### Completed

- [x] Create GitHub repository
- [x] Write the original project plan and Eisenhower Matrix
- [x] Create the system diagram
- [x] Implement the Novel class
- [x] Calculate reading progress percentages
- [x] Add local CSV storage
- [x] Build an interactive command-line menu
- [x] Add manual novel tracking
- [x] Add chapter updates
- [x] Handle invalid inputs
- [x] Implement Goodreads-style CSV exporting
- [x] Implement NovelPhoenix HTML importing
- [x] Prevent duplicate novels during importing
- [x] Add tests for the main components
- [x] Add Reading Statistics on a feature branch
- [x] Test and merge the statistics feature into main

### Future Features

- [ ] Automatically retrieve updated chapters from NovelPhoenix
- [ ] Support additional web novel websites
- [ ] Improve Goodreads book matching using ISBNs
- [ ] Add more complete Goodreads integration
- [ ] Track reading history over time
- [ ] Add charts and visual progress graphs
- [ ] Build a graphical user interface

## Demo

A 3-4 minute video walkthrough demonstrates the NovelSync application, its main features, the implementation, and possible future improvements.

Video walkthrough: [Watch the NovelSync Demo](https://youtu.be/sOjMWa44KZM)

## Project Documentation

- [Original Eisenhower Matrix](Eisenhower_Matrix.pdf)
- [Original System Diagram](System_Diagram.pdf)
- [Updated System Diagram](docs/system-diagram.png)

## Limitations

NovelSync currently requires users to save their NovelPhoenix library page as HTML before importing it.

Changes to NovelPhoenix's HTML layout could break the importer.

The Goodreads export is a CSV draft rather than a direct account synchronization.

These limitations are planned areas for future development.
