import cli.CommandLineUI;
import command.HistoryManager;
import datastructure.LineDoublyLinkedList;
import java.nio.file.Path;
import java.nio.file.Paths;
import service.DocumentService;

public class Main {

    public static void main(String[] args) {
        LineDoublyLinkedList document = new LineDoublyLinkedList();
        HistoryManager historyManager = new HistoryManager(HistoryManager.UNLIMITED_MEMORY);
        DocumentService service = new DocumentService(document, historyManager);
        CommandLineUI ui = new CommandLineUI(service);
        
        ui.start();
    }
}
