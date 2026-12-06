package model;

public enum TaskStatus {
    TODO("To Do"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    private final String displayName;

    TaskStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canMoveLeft() {
        return this.ordinal() > 0;
    }

    public boolean canMoveRight() {
        return this.ordinal() < values().length - 1;
    }

    public TaskStatus previous() {
        if (!canMoveLeft()) {
            return this;
        }
        return values()[this.ordinal() - 1];
    }

    public TaskStatus next() {
        if (!canMoveRight()) {
            return this;
        }
        return values()[this.ordinal() + 1];
    }

    @Override
    public String toString() {
        return displayName;
    }
}
