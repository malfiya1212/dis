import java.io.Serializable;

public class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    public int taskId;
    public String taskData; // e.g., "reverse Hello", "uppercase world", "sum 1 2 3", "multiply 2 3 4"

    public Task(int taskId, String taskData) {
        this.taskId = taskId;
        this.taskData = taskData;
    }

    @Override
    public String toString() {
        return "Task[" + taskId + "]: " + taskData;
    }
}
