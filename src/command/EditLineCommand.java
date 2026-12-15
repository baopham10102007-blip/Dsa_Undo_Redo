package command;

import datastructure.LineDoublyLinkedList;
import datastructure.LineNode;

/**
 * Lenh sua noi dung mot dong.
 *
 * oldText giu nguyen de Undo luon ve dung ban dau.
 * newText co the doi khi gop (A->B roi B->C thanh A->C).
 *
 * Cua so gop 2000 ms tinh giua HAI lan sua ke nhau tren cung mot nut.
 */
public class EditLineCommand implements EditCommand {

    private static final long MERGE_WINDOW_NANOS = 2_000_000_000L;

    private final LineDoublyLinkedList document;
    private final LineNode targetNode;
    private final int targetIndex;
    private final LineNode cursorBefore;
    private final int cursorIndexBefore;
    private final String oldText;
    private String newText;
    private long lastEditTime;

    public EditLineCommand(
            LineDoublyLinkedList document,
            LineNode targetNode,
            int targetIndex,
            String oldText,
            String newText
    ) {
        this.document = document;
        this.targetNode = targetNode;
        this.targetIndex = targetIndex;
        this.cursorBefore = document.getCursor();
        this.cursorIndexBefore = document.getCursorIndex();
        this.oldText = oldText;
        this.newText = newText;
        this.lastEditTime = System.nanoTime();
    }

    @Override
    public void execute() {
        targetNode.setContent(newText);
        document.setCursor(targetNode, targetIndex);
    }

    @Override
    public void undo() {
        targetNode.setContent(oldText);
        document.setCursor(cursorBefore, cursorIndexBefore);
    }

    /**
     * @return true neu da gop vao lenh nay; HistoryManager se khong push lenh moi.
     */
    public boolean tryMerge(EditLineCommand nextCommand) {
        long elapsed = nextCommand.lastEditTime - lastEditTime;
        if (targetNode != nextCommand.targetNode
                || elapsed < 0
                || elapsed > MERGE_WINDOW_NANOS
                || !newText.equals(nextCommand.oldText)) {
            return false;
        }
        newText = nextCommand.newText;
        lastEditTime = nextCommand.lastEditTime;
        return true;
    }

    @Override
    public long estimateMemoryBytes() {
        return 96L + 2L * oldText.length() + 2L * newText.length();
    }
}
