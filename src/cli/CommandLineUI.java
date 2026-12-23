package cli;

import command.*;
import datastructure.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import service.DocumentService;

public class CommandLineUI {
    private static final int VIEW_RADIUS = 8; // Hien thi toi da ~17 dong quanh con tro de gon man hinh
    private final DocumentService service;
    private final Scanner scanner;

    public CommandLineUI(DocumentService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner(); //In ten chu de
        printHelpCompact(); //in cac lenh ho tro
        boolean running = true;
        while (running) {
            renderEditorScreen(); // Chay giao dien
            System.out.print("\nCMD> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String rawInput = scanner.nextLine().trim();
            if (rawInput.isEmpty()) {
                continue;
            }
            running = handleCommand(rawInput);
        }
        System.out.println("Da thoat trinh soan thao. Tam biet!");
    }

    private void printBanner() {
        System.out.println("        CHU DE 6: TRINH SOAN THAO VAN BAN DONG LENH (UNDO / REDO)         ");
        System.out.println("==========================================================================");
    }


    private void printHelpCompact() {
        System.out.println("Lenh dieu huong : up | down | goto <line> | viewall");
        System.out.println("Lenh bien tap   : insert <text> | edit <text> | delete");
        System.out.println("Tim & Thay the  : find <kw> | replace <old> <new> | replaceall <old> <new>");
        System.out.println("Lich su & Tep   : undo | redo | stats | open <path> | save <path> | help | exit");
    }


    private void renderEditorScreen() {
    LineDoublyLinkedList doc = service.getDocument();
    HistoryManager history = service.getHistoryManager();

    System.out.println("\n--------------------------------------------------");
    System.out.println("File: " + service.getCurrentFileName() + " | Tong so dong: " + doc.size());
    System.out.println("--------------------------------------------------");

    if (doc.isEmpty()) {
        System.out.println("(Van ban dang rong - dung 'insert <noi dung>' de them dong)");
    } else {
        LineNode curr = doc.getHead();
        LineNode cursorNode = doc.getCursor();
        int lineNum = 1;
        while (curr != null) {
            String marker = (curr == cursorNode) ? ">" : " ";
            System.out.println(marker + lineNum + " | " + curr.content);
            curr = curr.next;
            lineNum++;
        }
    }

    System.out.println("--------------------------------------------------");
    System.out.println("Cursor: " + (doc.isEmpty() ? 0 : doc.getCursorIndex()) + "/" + doc.size()
            + " | Undo: " + history.undoSize()
            + " | Redo: " + history.redoSize());
    System.out.println("--------------------------------------------------");
}


    private boolean handleCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        String arg = (parts.length > 1) ? parts[1] : "";
        LineDoublyLinkedList doc = service.getDocument();
        HistoryManager history = service.getHistoryManager();
        switch (cmd) {
            case "help" -> printHelpCompact();
            case "exit", "quit" -> {
                return false;
            }
            case "up" -> {
                if (!doc.moveUp()) {
                    System.out.println("[INFO] Dang o dong dau tien hoac van ban rong.");
                } else {
                    history.breakMerge();
                }
            }
            case "down" -> {
                if (!doc.moveDown()) {
                    System.out.println("[INFO] Dang o dong cuoi cung hoac van ban rong.");
                } else {
                    history.breakMerge();
                }
            }
            case "goto" -> {
                if (arg.isBlank()) {
                    System.out.println("[ERR] Thieu so dong. Vi du: goto 3");
                    break;
                }
                try {
                    int target = Integer.parseInt(arg.trim());
                    if (!doc.goToLine(target)) {
                        System.out.println("[ERR] So dong khong hop le (1.." + doc.size() + ").");
                    } else {
                        history.breakMerge();
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[ERR] So dong phai la so nguyen. Vi du: goto 2");
                }
            }
            case "insert" -> {
                if (parts.length < 2) {
                    System.out.println("[ERR] Thieu noi dung. Vi du: insert Dong moi");
                    break;
                }
                history.executeCommand(new InsertLineCommand(doc, arg));
            }
            case "edit" -> {
                if (doc.isEmpty() || doc.getCursor() == null) {
                    System.out.println("[ERR] Van ban rong, khong co dong de sua.");
                    break;
                }
                if (parts.length < 2) {
                    System.out.println("[ERR] Thieu noi dung moi. Vi du: edit Noi dung moi");
                    break;
                }
                LineNode cur = doc.getCursor();
                if (arg.equals(cur.content)) {
                    System.out.println("[INFO] Noi dung khong thay doi.");
                    break;
                }
                int lineIndex = doc.getCursorIndex(); // hoặc biến đếm dòng hiện tại nếu có
                history.executeCommand(new EditLineCommand(doc, cur, lineIndex, cur.content, arg));
            }
            case "delete", "del" -> {
                if (doc.isEmpty() || doc.getCursor() == null) {
                    System.out.println("[ERR] Van ban rong, khong co dong de xoa.");
                    break;
                }
                history.executeCommand(new DeleteLineCommand(doc, doc.getCursor()));
            }
            case "undo" -> {
                if (!history.undo()) {
                    System.out.println("[INFO] Khong con thao tac nao de Undo.");
                }
            }
            case "redo" -> {
                if (!history.redo()) {
                    System.out.println("[INFO] Khong con thao tac nao de Redo.");
                }
            }
            case "find" -> {
                if (arg.isBlank()) {
                    System.out.println("[ERR] Thieu tu khoa. Vi du: find java");
                    break;
                }
                List<Integer> lines = service.findLines(arg);
                if (lines.isEmpty()) {
                    System.out.println("[INFO] Khong tim thay tu khoa: \"" + arg + "\"");
                } else {
                    System.out.println("[RESULT] Tim thay tai cac dong: " + lines);
                }
            }
            case "replace", "replaceall" -> {
                String[] pair = parseTwoQuotedOrSpacedArgs(arg);
                if (pair == null) {
                    System.out.println("[ERR] Cu phap: " + cmd + " <tu_cu> <tu_moi>");
                    break;
                }
                if (pair[0].isEmpty()) {
                    System.out.println("[ERR] Tu khoa tim kiem khong duoc rong.");
                    break;
                }
                if ("replaceall".equals(cmd)) {
                    int count = service.replaceAll(pair[0], pair[1]);
                    System.out.println("[OK] Da thay the tren " + count + " dong.");
                } else {
                    int count = service.replaceFirstMatch(pair[0], pair[1]);
                    System.out.println(count > 0 ? "[OK] Da thay the 1 lan." : "[INFO] Khong tim thay tu khoa.");
                }
            }
            case "open" -> {
                if (arg.isBlank()) {
                    System.out.println("[ERR] Thieu duong dan tep. Vi du: open sample.txt");
                    break;
                }
                try {
                    Path path = Paths.get(arg.trim());
                    service.openFile(path);
                    System.out.println("[OK] Da mo tep: " + path);
                } catch (IOException e) {
                    System.out.println("[ERR] Khong mo duoc tep: " + e.getMessage());
                }
            }
            case "save" -> {
                if (arg.isBlank()) {
                    System.out.println("[ERR] Thieu duong dan tep. Vi du: save output.txt");
                    break;
                }
                try {
                    Path path = Paths.get(arg.trim());
                    service.saveFile(path);
                    System.out.println("[OK] Da luu tep: " + path);
                } catch (IOException e) {
                    System.out.println("[ERR] Khong luu duoc tep: " + e.getMessage());
                }
            }
            case "stats" -> {
                double usedKb = history.getCurrentMemoryBytes() / 1024.0;
                double maxKb = history.getMaxMemoryBytes() / 1024.0;
                System.out.println(String.format(Locale.US,
                        "[STATS] Lines=%d | UndoStack=%d | RedoStack=%d | HistoryRAM=%.2f / %.2f KB",
                        doc.size(), history.undoSize(), history.redoSize(), usedKb, maxKb));
            }
            default -> System.out.println("[ERR] Lenh khong hop le: \"" + cmd + "\". Go 'help' de xem danh sach lenh.");
        }
        return true;
    }

    // Ho tro ca dang: replace foo bar hoac replace "foo bar" "baz"
    private String[] parseTwoQuotedOrSpacedArgs(String arg) {
        String s = arg.trim();
        if (s.isEmpty()) return null;
        if (s.startsWith("\"")) {
            int endFirst = s.indexOf('"', 1);
            if (endFirst < 0) return null;
            String first = s.substring(1, endFirst);
            String rest = s.substring(endFirst + 1).trim();
            if (rest.isEmpty()) return null;
            if (rest.startsWith("\"")) {
                int endSecond = rest.indexOf('"', 1);
                if (endSecond < 0) return null;
                return new String[]{first, rest.substring(1, endSecond)};
            }
            String[] secondParts = rest.split("\\s+", 2);
            return new String[]{first, secondParts[0]};
        }
        String[] parts = s.split("\\s+", 2);
        if (parts.length < 2) return null;
        return new String[]{parts[0], parts[1]};
    }
}