package viewmodel.commands;

public class SimpleCommand implements Command {

    private final Runnable action;

    public SimpleCommand(Runnable action) {
        this.action = action;
    }

    @Override
    public void execute() {
        action.run();
    }
}