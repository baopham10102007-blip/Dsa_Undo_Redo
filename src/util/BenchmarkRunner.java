package util;

import command.DeleteLineCommand;
import command.EditLineCommand;
import command.HistoryManager;
import command.InsertLineCommand;
import datastructure.LineDoublyLinkedList;
import datastructure.LineNode;
import service.DocumentService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/** Đo hiệu năng và chạy 8 kịch bản kiểm thử biên. */
public class BenchmarkRunner {

    private static final long HISTORY_LIMIT = 16L * 1024 * 1024;

    // Tao du 3 doi tuong cho moi bai test, dung chung mot van ban va lich su
    private static class Context {
        final LineDoublyLinkedList doc = new LineDoublyLinkedList();
        final HistoryManager history;
        final DocumentService service;

        Context(long historyLimit) {
            history = new HistoryManager(historyLimit);
            service = new DocumentService(doc, history);
        }
    }

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        runAllTests();
        System.out.println();
        runAllBenchmarks();
    }

    // ===== BENCHMARK =====

    public static void runAllBenchmarks() {
        System.out.println("=== DO HIEU NANG ===");
        for (int lines : new int[] {1_000, 10_000, 100_000}) {
            System.out.println("Dang do " + lines + " dong...");
            runInsertAndUndoBenchmark(lines);
        }
    }

    public static void runInsertAndUndoBenchmark(int lineCount) {
        System.gc();
        LineDoublyLinkedList doc = new LineDoublyLinkedList();
        HistoryManager history = new HistoryManager(HISTORY_LIMIT);

        long start = System.nanoTime();
        for (int i = 0; i < lineCount; i++) {
            history.executeCommand(new InsertLineCommand(doc, "Line content #" + i));
        }
        double insertMs = (System.nanoTime() - start) / 1_000_000.0;

        Runtime rt = Runtime.getRuntime();
        double usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);

        int undone = 0;
        start = System.nanoTime();
        while (undone < 1000 && history.undo()) {
            undone++;
        }
        double undoMs = (System.nanoTime() - start) / 1_000_000.0;

        System.out.println(String.format(Locale.US,
                "Lines=%d | Insert=%.3f ms | Undo(%d)=%.3f ms | HeapUsed=%.2f MB",
                lineCount, insertMs, undone, undoMs, usedMb));
    }

    // ===== KIEM THU BIEN =====

    public static void runAllTests() {
        System.out.println("=== KIEM THU BIEN ===");
        TestCase[] tests = {
                BenchmarkRunner::testEmptyDocument,
                BenchmarkRunner::testEmptyHistory,
                BenchmarkRunner::testDeleteAllThenUndo,
                BenchmarkRunner::testBranchingClearsRedo,
                BenchmarkRunner::testReplaceAll,
                BenchmarkRunner::testMemoryLimit,
                BenchmarkRunner::testFileIO,
                BenchmarkRunner::testCoalescing
        };
        int passed = 0;
        for (int i = 0; i < tests.length; i++) {
            try {
                tests[i].run();
                passed++;
                System.out.println("[PASS] Test " + (i + 1));
            } catch (Throwable e) {
                System.out.println("[FAIL] Test " + (i + 1) + ": " + e.getMessage());
            }
        }
        System.out.println("Ket qua: " + passed + "/" + tests.length);
    }

    // Khong dung assert vi assert bi tat neu chay thieu co -ea
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void insert(Context s, String text) {
        s.history.executeCommand(new InsertLineCommand(s.doc, text));
    }

    private static void testEmptyDocument() {
        Context s = new Context(HISTORY_LIMIT);
        LineDoublyLinkedList doc = s.doc;
        check(!doc.moveUp() && !doc.moveDown() && !doc.goToLine(1), "Di chuyen tren van ban rong");
        doc.removeNode(doc.getCursor());
        check(s.service.findLines("java").isEmpty(), "findLines phai rong");
        check(s.service.replaceAll("a", "b") == 0, "replaceAll phai tra ve 0");
        check(doc.isEmpty() && doc.size() == 0, "Trang thai van ban rong sai");
    }

    private static void testEmptyHistory() {
        Context s = new Context(HISTORY_LIMIT);
        HistoryManager h = s.history;
        check(!h.undo() && !h.redo(), "Undo/Redo rong phai tra ve false");
        insert(s, "Dong 1");
        check(h.undo(), "Undo lan 1");
        check(!h.undo(), "Undo vuot gioi han");
        check(h.redo(), "Redo lan 1");
        check(!h.redo(), "Redo vuot gioi han");
    }

    private static void testDeleteAllThenUndo() {
        Context s = new Context(HISTORY_LIMIT);
        LineDoublyLinkedList doc = s.doc;
        HistoryManager h = s.history;
        for (int i = 1; i <= 3; i++) {
            insert(s, "Dong " + i);
        }
        for (int i = 0; i < 3; i++) {
            h.executeCommand(new DeleteLineCommand(doc, doc.getCursor()));
        }
        check(doc.isEmpty() && doc.size() == 0, "Danh sach phai rong");
        for (int i = 0; i < 3; i++) {
            check(h.undo(), "Undo xoa that bai");
        }
        check(doc.size() == 3, "Phai khoi phuc 3 dong");
        check("Dong 1".equals(doc.getHead().content), "Head sai");
        check("Dong 3".equals(doc.getTail().content), "Tail sai");
    }

    private static void testBranchingClearsRedo() {
        Context s = new Context(HISTORY_LIMIT);
        LineDoublyLinkedList doc = s.doc;
        HistoryManager h = s.history;
        insert(s, "Buoc A");
        insert(s, "Buoc B");
        check(h.undo() && h.canRedo(), "Phai redo duoc Buoc B");
        insert(s, "Buoc C");
        check(!h.canRedo() && !h.redo(), "redoStack chua bi xoa");
        check(doc.size() == 2 && "Buoc C".equals(doc.getTail().content), "Noi dung nhanh moi sai");
    }

    private static void testReplaceAll() {
        Context s = new Context(HISTORY_LIMIT);
        LineDoublyLinkedList doc = s.doc;
        HistoryManager h = s.history;
        insert(s, "banana");
        int before = h.undoSize();
        check(s.service.replaceAll("xyz", "123") == 0 && h.undoSize() == before, "Tao lenh rac");
        // replaceAll tra ve SO LAN thay the: "banana" co 3 chu a
        check(s.service.replaceAll("a", "ab") == 3, "So lan thay the sai");
        check("babnabnab".equals(doc.getHead().content), "Noi dung thay the sai");
        check(h.undo() && "banana".equals(doc.getHead().content), "Undo replaceAll that bai");
    }

    private static void testMemoryLimit() {
        long limit = 300L;
        Context s = new Context(limit);
        HistoryManager h = s.history;
        for (int i = 1; i <= 15; i++) {
            insert(s, "Noi dung dong so " + i);
        }
        check(h.getCurrentMemoryBytes() <= limit, "Vuot gioi han bo nho");
        check(h.undoSize() < 15, "Lenh cu chua bi loai");
    }

    private static void testFileIO() throws IOException {
        Context s = new Context(HISTORY_LIMIT);
        HistoryManager h = s.history;
        insert(s, "Du lieu dang soan");
        boolean caught = false;
        try {
            s.service.openFile(Paths.get("khong_ton_tai_12345.txt"));
        } catch (IOException e) {
            caught = true;
        }
        check(caught && s.doc.size() == 1, "Loi mo file lam mat du lieu");
        Path temp = Files.createTempFile("editor_test_", ".txt");
        try {
            s.service.saveFile(temp);
            s.service.openFile(temp);
            check(!h.canUndo() && !h.canRedo(), "Lich su chua duoc reset");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void testCoalescing() {
        Context s = new Context(HISTORY_LIMIT);
        LineDoublyLinkedList doc = s.doc;
        HistoryManager h = s.history;
        insert(s, "Ban dau");
        LineNode node = doc.getCursor();
        for (int i = 1; i <= 3; i++) {
            h.executeCommand(new EditLineCommand(
                    doc, node, doc.getCursorIndex(), node.content, "Lan sua " + i));
        }
        check(h.undoSize() == 2, "Lenh sua chua duoc gop");
        check(h.undo() && "Ban dau".equals(node.content), "Undo lenh gop sai");
        check(!doc.goToLine(-5) && !doc.goToLine(999), "Khong chan so dong ngoai bien");
    }
}