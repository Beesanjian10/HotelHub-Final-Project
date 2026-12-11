package com.hotelhub.command;

import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.notification.AuditLog;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLog.record("EXECUTE: " + command.describe());
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to undo.");
        }
        Command command = undoStack.peek();
        command.undo();
        undoStack.pop();
        redoStack.push(command);
        auditLog.record("UNDO: " + command.describe());
    }

    public void redo() {
        if (redoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to redo.");
        }
        Command command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        auditLog.record("REDO: " + command.describe());
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}