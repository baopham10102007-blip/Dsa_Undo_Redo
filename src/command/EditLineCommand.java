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
        this.cursorBefore = (document != null) ? document.getCursor() : null; //ho tro cho constructor 3 tham so
        this.cursorIndexBefore = (document != null) ? document.getCursorIndex() : -1; // tuong tu
        this.oldText = oldText;
        this.newText = newText;
        this.lastEditTime = System.nanoTime();
    }
    // Them constructor vi o Service goi constructor 3 tham so
    public EditLineCommand(LineNode targetNode, String oldText, String newText) {
        this(null, targetNode, -1, oldText, newText);
    }

    @Override
    public void execute() {
        if (targetNode == null) {
            return;
        }
        targetNode.setContent(newText);
        if (document != null) {
            document.setCursor(targetNode, targetIndex);
        }
    }

    @Override
    public void undo() {
        if (targetNode == null) {
            return;
        }
        targetNode.setContent(oldText);
        if (document != null) {
            document.setCursor(cursorBefore, cursorIndexBefore);
        }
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
