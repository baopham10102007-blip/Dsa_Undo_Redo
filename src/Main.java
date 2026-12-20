import cli.CommandLineUI;
import command.HistoryManager;
import datastructure.LineDoublyLinkedList;
import java.nio.file.Path;
import java.nio.file.Paths;
import service.DocumentService;

public class Main {
    // Gioi han RAM uoc luong cho lich su Undo/Redo (VD: 512 KB)
    private static final long DEFAULT_HISTORY_MEMORY_BYTES = 512L * 1024L;

    public static void main(String[] args) {
        LineDoublyLinkedList document = new LineDoublyLinkedList();
        HistoryManager historyManager = new HistoryManager(DEFAULT_HISTORY_MEMORY_BYTES);
        DocumentService service = new DocumentService(document, historyManager);

        // Tuy chon: mo san file neu nguoi dung truyen duong dan qua tham so dong lenh
        if (args != null && args.length > 0 && !args[0].isBlank()) {
            Path initialFile = Paths.get(args[0].trim());
            try {
                service.openFile(initialFile);
                System.out.println("[OK] Da mo tep khoi tao: " + initialFile);
            } catch (Exception e) {
                System.out.println("[WARN] Khong mo duoc tep khoi tao '" + initialFile + "': " + e.getMessage());
            }
        }

        CommandLineUI ui = new CommandLineUI(service);
        ui.start();
    }
}