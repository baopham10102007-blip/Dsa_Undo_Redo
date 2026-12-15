package command;

import datastructure.LineDoublyLinkedList;
import datastructure.LineNode;

/**
 * Lenh chen mot dong moi ngay sau cursor.
 *
 * Chi luu delta: noi dung dong, nut vua tao, hai nut ke, cursor truoc khi chen.
 * Khong sao chep toan bo tai lieu.
 *
 * Redo khong duoc new LineNode lan nua: cac lenh khac co the dang giu
 * tham chieu toi nut cu. Chen lai chinh insertedNode.
 */
public class InsertLineCommand implements EditCommand {

    private final LineDoublyLinkedList document;
    private final String text;

    // Cursor truoc khi chen, dung khi Undo de tra ve dung dong cu.
    private final LineNode cursorBefore;
    private final int cursorIndexBefore;

    private LineNode insertedNode;
    private LineNode previousNode;
    private LineNode nextNode;
    private int insertedIndex;

    public InsertLineCommand(LineDoublyLinkedList document, String text) {
        this.document = document;
        this.text = text;
        this.cursorBefore = document.getCursor();
        this.cursorIndexBefore = document.getCursorIndex();
    }

    @Override
    public void execute() {
        if (insertedNode == null) {
            // Lan dau: tao nut moi tai vi tri cursor hien tai.
            insertedNode = document.insertAfterCursor(text);
            previousNode = insertedNode.getPrev();
            nextNode = insertedNode.getNext();
            insertedIndex = document.getCursorIndex();
        } else {
            // Redo: noi lai nut da co, khong tao nut moi.
            document.insertBetween(previousNode, nextNode, insertedNode);
            document.setCursor(insertedNode, insertedIndex);
        }
    }

    @Override
    public void undo() {
        // Dua cursor toi nut se xoa de chi so dong khong lech.
        document.setCursor(insertedNode, insertedIndex);
        document.removeNode(insertedNode);
        document.setCursor(cursorBefore, cursorIndexBefore);
    }

    @Override
    public long estimateMemoryBytes() {
        // 96: overhead doi tuong; *2: String Java dung UTF-16.
        return 96L + 2L * text.length();
    }
}
