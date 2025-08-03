package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.model.enums.Task;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;

    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest request) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : request.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            newTask.getActivityHistory().add("Task created");
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest request) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : request.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));
            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
                task.getActivityHistory().add("Status changed to " + item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> tasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existing = taskRepository.findByReferenceIdAndReferenceType(
                request.getReferenceId(), request.getReferenceType());

        for (Task taskType : tasks) {
            List<TaskManagement> matches = existing.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .collect(Collectors.toList());

            if (!matches.isEmpty()) {
                for (TaskManagement t : matches) {
                    // 🐞 Bug Fix #1: cancel old tasks instead of duplicating
                    if (!t.getAssigneeId().equals(request.getAssigneeId())) {
                        t.setStatus(TaskStatus.CANCELLED);
                        t.getActivityHistory().add("Task cancelled due to reassignment.");
                    } else {
                        t.setAssigneeId(request.getAssigneeId());
                        t.getActivityHistory().add("Task reassigned.");
                    }
                    taskRepository.save(t);
                }
            } else {
                TaskManagement newTask = new TaskManagement();
                newTask.setReferenceId(request.getReferenceId());
                newTask.setReferenceType(request.getReferenceType());
                newTask.setTask(taskType);
                newTask.setAssigneeId(request.getAssigneeId());
                newTask.setStatus(TaskStatus.ASSIGNED);
                newTask.getActivityHistory().add("Task auto-assigned.");
                taskRepository.save(newTask);
            }
        }
        return "Tasks updated for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> all = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());

        return taskMapper.modelListToDtoList(all.stream()
                .filter(task -> task.getStatus() != TaskStatus.CANCELLED) // 🐞 Bug Fix #2
                .filter(task ->
                        (task.getTaskDeadlineTime() >= request.getStartDate() &&
                         task.getTaskDeadlineTime() <= request.getEndDate()) ||
                        (task.getStatus() != TaskStatus.COMPLETED &&
                         task.getTaskDeadlineTime() < request.getStartDate()))
                .collect(Collectors.toList()));
    }

    @Override
    public String changePriority(Long taskId, String priority) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setPriority(Priority.valueOf(priority.toUpperCase()));
        task.getActivityHistory().add("Priority changed to " + priority.toUpperCase());
        taskRepository.save(task);
        return "Priority updated.";
    }

    @Override
    public List<TaskManagementDto> getTasksByPriority(String priority) {
        return taskMapper.modelListToDtoList(
                taskRepository.findAll().stream()
                        .filter(t -> t.getPriority() == Priority.valueOf(priority.toUpperCase()))
                        .collect(Collectors.toList()));
    }

    @Override
    public String addComment(Long taskId, String comment) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.getComments().add(comment);
        task.getActivityHistory().add("Comment added: " + comment);
        taskRepository.save(task);
        return "Comment added.";
    }
}
