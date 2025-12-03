package padroes.projeto.model;


import java.util.Objects;

public class Task {
    private Long id;
    private String title;
    private TaskStatus status;
    private Long ownerId;
    private Long assigneeId;

    public Task() {}

    public Task(Long id, String title, TaskStatus status, Long ownerId, Long assigneeId) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.ownerId = ownerId;
        this.assigneeId = assigneeId;
    }

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public TaskStatus getStatus() { return status; }

    public void setStatus(TaskStatus status) { this.status = status; }

    public Long getOwnerId() { return ownerId; }

    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public Long getAssigneeId() { return assigneeId; }

    public void setAssigneeId(Long assigneeId) { this.assigneeId = assigneeId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task task)) return false;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}