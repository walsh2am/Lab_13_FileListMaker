import javax.swing.*;
import java.io.*;
import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.Scanner;

public class fileListMaker {
    private static ArrayList<String> list = new ArrayList<>();
    private static boolean needsToBeSaved = false;
    private static File currentFile = null;

    public static void main(String[] args) {

        boolean done = false;

        Scanner in = new Scanner(System.in);

        String cmdRegEx = "[AaDdIiPpQqMmOoSsCcVv]"; //RegEx for menu commands
//        A – Add an item to the list
//        D – Delete an item from the list
//        I – Insert an item into the list
//        P – Print (i.e. display) the list
//        Q – Quit the program
//        M – Move an item (THIS IS A NEW EDITING OPTION)
//        O – Open a list file from disk
//        S – Save the current list file to disk
//        C – Clear removes all the elements from the current list
//        V - CHANGE THE P Print OPTION to V for View

        System.out.println("Prompts:\nA – Add an item to the list\nD – Delete an item from the list\nI – Insert an item into the list\nP – Print (i.e. display) the list\nQ – Quit the program");
        try {
            do {
                showList();
                String cmd = SafeInput.getRegExString(in, "Enter a command (A, D, I, V, M, C, O, S, Q)", cmdRegEx);
                switch (cmd.toUpperCase()) {
                    case "A":
                        addItem(in);
                        break;
                    case "D":
                        deleteItem(in);
                        break;
                    case "I":
                        insertItem(in);
                        break;
                    case "V":
                        viewList();
                        break;
                    case "M":
                        moveItem(in);
                        break;
                    case "C":
                        clearList();
                        break;
                    case "O":
                        openFile(in);   // throws IOException — caught in main's try/catch
                        break;
                    case "S":
                        saveFileAs(in); // throws IOException — caught in main's try/catch
                        break;
                    case "Q":
                        done = quitProgram(in); // throws IOException — caught in main's try/catch
                        break;
                }
            } while (!done);

        } catch (IOException e) {
            System.out.println("A file error occurred: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Program exited.");
    }

    // === Methods for each case ===

    public static void showList() {
        System.out.println("\n=======================================");

        if (list.isEmpty()) {
            System.out.println();
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.println((i + 1) + ": " + list.get(i));
            }
        }

        System.out.println("=======================================");
    }

    private static void addItem(Scanner in) {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to add");
        list.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem(Scanner in) {

        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }

        int index = SafeInput.getRangedInt(in, "Enter item number to delete", 1, list.size());
        System.out.println("Removed: " + list.remove(index - 1));

        needsToBeSaved = true;
    }

    private static void insertItem(Scanner in) {

        String item = SafeInput.getNonZeroLenString(in, "Enter item to insert");
        int index = SafeInput.getRangedInt(in, "Enter position", 1, list.size() + 1);

        list.add(index - 1, item);
        needsToBeSaved = true;
    }

    private static void moveItem(Scanner in) {

        if (list.isEmpty()) {
            System.out.println("List is empty.");
            return;
        }
        int from = SafeInput.getRangedInt(in, "Item to move", 1, list.size());
        int to = SafeInput.getRangedInt(in, "Move to position", 1, list.size());

        String item = list.remove(from - 1);
        list.add(to - 1, item);

        needsToBeSaved = true;
    }

    private static void viewList() {
        showList();
    }

    private static void clearList() {
        if (list.isEmpty()) {
            System.out.println("List is already empty.");
            return;
        }
        list.clear();
        needsToBeSaved = true;
        System.out.println("List cleared.");
    }

    private static void openFile(Scanner in) throws IOException {
        if (needsToBeSaved && !list.isEmpty()) {
            boolean save = SafeInput.getYNConfirm(in, "Save current list before opening a new one?");
            if (save) {
                saveFile();
            }
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setCurrentDirectory(new File(System.getProperty("user.dir") + "/src"));

        int result = chooser.showOpenDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            currentFile = chooser.getSelectedFile();
            loadFile(currentFile);
            System.out.println("Loaded: " + currentFile.getName());
        } else {
            System.out.println("Open cancelled.");
        }
    }

    private static void saveFileAs(Scanner in) {

        try {
            if (currentFile == null) {
                String name = SafeInput.getNonZeroLenString(in, "Enter file name");
                currentFile = new File(System.getProperty("user.dir") + "/src/" + name + ".txt");
            }
            saveFile();
        } catch (IOException e) {
            System.out.println("Error saving file.");
            e.printStackTrace();
        }
    }

    private static void saveFile() throws IOException {
        if (currentFile == null) {
            throw new IOException("No file name set — cannot save.");
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(currentFile));
        for (String item : list) {
            writer.write(item);
            writer.newLine();
        }
        writer.close();
        needsToBeSaved = false;
        System.out.println("Saved: " + currentFile.getName());
    }

    private static void loadFile(File file) throws IOException {
        list.clear();
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            list.add(line);
        }
        reader.close();
        needsToBeSaved = false;
    }


    private static boolean quitProgram(Scanner in) throws IOException {
        if (needsToBeSaved) {
            boolean save = SafeInput.getYNConfirm(in, "You have unsaved changes. Save before quitting?");
            if (save) {
                if (currentFile == null) {
                    String name = SafeInput.getNonZeroLenString(in, "Enter file name to save as");
                    currentFile = new File(System.getProperty("user.dir") + "/src/" + name + ".txt");
                }
                saveFile();
            } else {
                // BUG 4 FIX: give user a chance to cancel the quit
                boolean abandon = SafeInput.getYNConfirm(in, "Quit without saving? Changes will be lost.");
                if (!abandon) {
                    System.out.println("Quit cancelled — returning to menu.");
                    return false;
                }
            }
        }
        System.out.println("Goodbye!");
        return true;
    }
}