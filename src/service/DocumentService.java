package service;

import command.BatchReplaceCommand;
import command.EditLineCommand;
import command.HistoryManager;
import datastructure.LineDoublyLinkedList;
import datastructure.LineNode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DocumentService {

    private final LineDoublyLinkedList document;
    private final HistoryManager historyManager;

    private Path currentFile;

    public DocumentService(
            LineDoublyLinkedList document,
            HistoryManager historyManager) {

        this.document = document;
        this.historyManager = historyManager;
    }

    // Lay duong dan file hien tai
    public Path getCurrentFile() {
        return currentFile;
    }

    // 1. Tim kiem dong chua tu khoa
    public List<Integer> findLines(String keyword) {

        if (keyword == null || keyword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tu khoa tim kiem khong duoc rong"
            );
        }

        List<Integer> result = new ArrayList<>();

        int lineNumber = 1;

        for (LineNode node = document.getHead();
             node != null;
             node = node.getNext()) {

            if (node.getText().contains(keyword)) {
                result.add(lineNumber);
            }

            lineNumber++;
        }

        return result;
    }

    // 2. Thay the lan xuat hien dau tien trong tai lieu
    public boolean replaceFirstMatch(
            String target,
            String replacement) {

        if (target == null || target.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tu khoa can thay khong duoc rong"
            );
        }

        if (replacement == null) {
            throw new IllegalArgumentException(
                    "Noi dung thay the khong duoc null"
            );
        }

        for (LineNode node = document.getHead();
             node != null;
             node = node.getNext()) {

            String oldText = node.getText();

            int index = oldText.indexOf(target);

            if (index != -1) {

                String newText =
                        oldText.substring(0, index)
                                + replacement
                                + oldText.substring(index + target.length());

                EditLineCommand command =
                        new EditLineCommand(
                                node,
                                oldText,
                                newText
                        );

                historyManager.executeCommand(command);

                return true;
            }
        }

        return false;
    }

    // 3. Thay the tat ca cac lan xuat hien
    public int replaceAll(
            String target,
            String replacement) {

        if (target == null || target.isEmpty()) {
            throw new IllegalArgumentException(
                    "Tu khoa can thay khong duoc rong"
            );
        }

        if (replacement == null) {
            throw new IllegalArgumentException(
                    "Noi dung thay the khong duoc null"
            );
        }

        List<EditLineCommand> commands = new ArrayList<>();

        int totalReplacements = 0;

        for (LineNode node = document.getHead();
             node != null;
             node = node.getNext()) {

            String oldText = node.getText();

            if (oldText.contains(target)) {

                int count = 0;
                int index = 0;

                while ((index = oldText.indexOf(target, index)) != -1) {
                    count++;
                    index += target.length();
                }

                String newText = oldText.replace(
                        target,
                        replacement
                );

                EditLineCommand command =
                        new EditLineCommand(
                                node,
                                oldText,
                                newText
                        );

                commands.add(command);

                totalReplacements += count;
            }
        }

        // Khong tim thay thi khong tao lenh Undo
        if (commands.isEmpty()) {
            return 0;
        }

        // Gom cac lenh sua thanh mot lenh duy nhat
        BatchReplaceCommand batch =
                new BatchReplaceCommand(commands);

        historyManager.executeCommand(batch);

        return totalReplacements;
    }

    // 4. Mo file
    public void openFile(Path path) throws IOException {

        List<String> lines = Files.readAllLines(
                path,
                StandardCharsets.UTF_8
        );

        // Xoa lich su Undo/Redo cua tai lieu cu
        historyManager.resetAll();

        // Xoa noi dung tai lieu cu
        document.clear();

        // Them tung dong vao danh sach lien ket
        for (String line : lines) {
            document.appendLine(line);
        }

        // Luu duong dan file hien tai
        currentFile = path.toAbsolutePath().normalize();
    }

    // 5. Luu file
    public void saveFile(Path path) throws IOException {

        List<String> lines = new ArrayList<>();

        // Duyet danh sach lien ket tu dau den cuoi
        for (LineNode node = document.getHead();
             node != null;
             node = node.getNext()) {

            lines.add(node.getText());
        }

        // Ghi noi dung xuong file
        Files.write(
                path,
                lines,
                StandardCharsets.UTF_8
        );

        // Cap nhat duong dan file hien tai
        currentFile = path.toAbsolutePath().normalize();
    }
}
