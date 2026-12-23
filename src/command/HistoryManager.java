package command;

import datastructure.CustomStack;

/**
 * Quan ly lich su bang hai ngan xep LIFO (CustomStack do thanh vien 1 cai).
 *
 * undoStack: lenh da thuc hien, dinh = thao tac gan nhat.
 * redoStack: lenh vua Undo, dinh = thao tac vua huy.
 *
 * Sua moi bat buoc xoa redoStack: nhanh tuong lai cu khong con hop le.
 * Gop chi ap dung cho EditLineCommand lien tiep, chua bi ngat boi Undo/Redo/dieu huong.
 * currentMemoryBytes la TONG uoc luong cua ca hai stack, khong phai RAM JVM.
 */
public class HistoryManager {

    private final CustomStack<EditCommand> undoStack = new CustomStack<>();
    private final CustomStack<EditCommand> redoStack = new CustomStack<>();
    private final long maxMemoryBytes;
    private long currentMemoryBytes;
    private long redoMemoryBytes;
    private boolean mergeAllowed;

    public static final long UNLIMITED_MEMORY = -1L;

    public HistoryManager(long maxMemoryBytes) {
        if (maxMemoryBytes < 0 && maxMemoryBytes != UNLIMITED_MEMORY) {
            throw new IllegalArgumentException("History memory limit must not be negative.");
        }
        this.maxMemoryBytes = maxMemoryBytes;
    }

    public void executeCommand(EditCommand command) {
        command.execute();
        clearRedoStack();

        if (mergeAllowed
                && command instanceof EditLineCommand newEdit
                && undoStack.peek() instanceof EditLineCommand topEdit) {
            long oldMemory = topEdit.estimateMemoryBytes();
            if (topEdit.tryMerge(newEdit)) {
                currentMemoryBytes += topEdit.estimateMemoryBytes() - oldMemory;
                enforceMemoryLimit();
                return;
            }
        }

        undoStack.push(command);
        currentMemoryBytes += command.estimateMemoryBytes();
        mergeAllowed = command instanceof EditLineCommand;
        enforceMemoryLimit();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        EditCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        redoMemoryBytes += command.estimateMemoryBytes();
        // Tong bo nho khong doi: lenh chi chuyen sang redoStack.
        mergeAllowed = false;
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        EditCommand command = redoStack.pop();
        redoMemoryBytes -= command.estimateMemoryBytes();
        command.execute();
        undoStack.push(command);
        mergeAllowed = false;
        return true;
    }

    private void clearRedoStack() {
        currentMemoryBytes -= redoMemoryBytes;
        redoMemoryBytes = 0;
        redoStack.clear();
    }

    /**
     * Cat lenh o DAY undoStack (cu nhat) cho den khi uoc luong <= nguong.
     * Can CustomStack.removeBottom() O(1).
     * Neu mot lenh lon hon nguong, van ap dung len van ban nhung khong Undo duoc.
     */
    private void enforceMemoryLimit() {
        if (maxMemoryBytes == UNLIMITED_MEMORY) {
            return; // Khong cat lich su giu toan bo undo/redo
        }
        while (currentMemoryBytes > maxMemoryBytes && !undoStack.isEmpty()) {
            EditCommand oldest = undoStack.removeBottom();
            if (oldest == null) {
                break;
            }
            currentMemoryBytes = Math.max(0L, currentMemoryBytes - oldest.estimateMemoryBytes());
        }
        if (undoStack.isEmpty()) {
            mergeAllowed = false;
        }
    }

    /** Goi khi up/down/goto de khong gop edit qua ranh gioi dieu huong. */
    public void breakMerge() {
        mergeAllowed = false;
    }

    /** Goi khi openFile thanh cong: lich su tep cu khong dung cho tep moi. */
    public void resetAll() {
        undoStack.clear();
        redoStack.clear();
        currentMemoryBytes = 0;
        redoMemoryBytes = 0;
        mergeAllowed = false;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public int undoSize() {
        return undoStack.size();
    }

    public int redoSize() {
        return redoStack.size();
    }

    public long getCurrentMemoryBytes() {
        return currentMemoryBytes;
    }

    public long getMaxMemoryBytes() {
        return maxMemoryBytes;
    }
}
