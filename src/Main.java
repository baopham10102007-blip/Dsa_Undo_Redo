import cli.CommandLineUI;
import command.HistoryManager;
import datastructure.LineDoublyLinkedList;
import java.nio.file.Path;
import java.nio.file.Paths;
import service.DocumentService;

public class Main {

    private static final long DEFAULT_HISTORY_MEMORY_BYTES = 4L * 1024L;

    public static void main(String[] args) {
        LineDoublyLinkedList document = new LineDoublyLinkedList();
        HistoryManager historyManager = new HistoryManager(DEFAULT_HISTORY_MEMORY_BYTES);
        DocumentService service = new DocumentService(document, historyManager);
        CommandLineUI ui = new CommandLineUI(service);

        ui.start();
    }
}
