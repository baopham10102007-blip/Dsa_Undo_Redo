package command;

import java.util.ArrayList;
import java.util.List;

public class BatchReplaceCommand implements EditCommand {

    // danh sach luu cac lenh sua
    private final List<EditLineCommand> commands;

    public BatchReplaceCommand(List<EditLineCommand> commands) {

        if (commands == null || commands.isEmpty()) {
            throw new IllegalArgumentException("Danh sach khong duoc rong");
        }

        this.commands = new ArrayList<>(commands);
    }

    @Override
    public void execute() {

        // thuc hien lan luot tung lenh sua
        for (EditLineCommand command : commands) {
            command.execute();
        }
    }

    @Override
    public void undo() {

        // hoan tac theo thu tu nguoc lai
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }

    @Override
    public long estimateMemoryBytes() {
        //tong uoc luong cac lenh con
        long total = 64L;
        for (EditLineCommand command : commands) {
            total += command.estimateMemoryBytes();
        }
        return total;
    }
}
