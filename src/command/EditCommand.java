package command;

/**
 * Moi lenh chinh sua deu thuc hien duoc va dao nguoc duoc.
 * HistoryManager khong can biet lenh la chen, xoa hay sua:
 * chi goi execute(), undo() va estimateMemoryBytes().
 */
public interface EditCommand {

    /** Ap dung thay doi len van ban (lan dau hoac khi Redo). */
    void execute();

    /** Tra van ban ve trang thai truoc lenh nay. */
    void undo();

    /**
     * Uoc luong dung luong lich su (byte).
     * Day khong phai kich thuoc heap JVM that; dung de cat lich su khi vuot nguong.
     */
    long estimateMemoryBytes();
}
