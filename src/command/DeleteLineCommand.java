package command;

import datastructure.LineDoublyLinkedList;
import datastructure.LineNode;

/**
 * Lenh xoa dong hien tai.
 *
 * Nut bi xoa khong bi mat: lenh giu targetNode de Undo noi lai.
 * prev/next tai thoi diem xoa cho phep insertBetween trong O(1),
 * khong can duyet lai danh sach de tim vi tri.
 */
public class DeleteLineCommand implements EditCommand {

    private final LineDoublyLinkedList document;
    private final LineNode targetNode;
    private final LineNode previousNode;
    private final LineNode nextNode;
    private final int deletedIndex;
    private final int originalTextLength;

    // Cursor sau khi xoa: uu tien dong sau, khong co thi dong truoc, het thi rong.
    private final LineNode cursorAfter;
    private final int cursorIndexAfter;

    public DeleteLineCommand(LineDoublyLinkedList document, LineNode targetNode) {
        this.document = document;
        this.targetNode = targetNode;
        this.previousNode = targetNode.getPrev();
        this.nextNode = targetNode.getNext();
        this.deletedIndex = document.getCursorIndex();
        this.originalTextLength = targetNode.getContent().length();

        if (nextNode != null) {
            cursorAfter = nextNode;
            cursorIndexAfter = deletedIndex;
        } else if (previousNode != null) {
            cursorAfter = previousNode;
            cursorIndexAfter = deletedIndex - 1;
        } else {
            cursorAfter = null;
            cursorIndexAfter = 0;
        }
    }

    @Override
    public void execute() {
        // Redo co the xay ra sau khi nguoi dung da nhay dong.
        document.setCursor(targetNode, deletedIndex);
        document.removeNode(targetNode);
        document.setCursor(cursorAfter, cursorIndexAfter);
    }

    @Override
    public void undo() {
        document.insertBetween(previousNode, nextNode, targetNode);
        document.setCursor(targetNode, deletedIndex);
    }

    @Override
    public long estimateMemoryBytes() {
        return 96L + 2L * originalTextLength;
    }
}
