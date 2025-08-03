package com.railse.hiring.workforcemgmt.controller;

import com.railse.hiring.workforcemgmt.common.model.response.Response;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task-mgmt")
public class TaskManagementController {

    private final TaskManagementService service;

    public TaskManagementController(TaskManagementService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Response<TaskManagementDto> getTaskById(@PathVariable Long id) {
        return new Response<>(service.findTaskById(id));
    }

    @PostMapping("/create")
    public Response<List<TaskManagementDto>> createTasks(@RequestBody TaskCreateRequest req) {
        return new Response<>(service.createTasks(req));
    }

    @PostMapping("/update")
    public Response<List<TaskManagementDto>> updateTasks(@RequestBody UpdateTaskRequest req) {
        return new Response<>(service.updateTasks(req));
    }

    @PostMapping("/assign-by-ref")
    public Response<String> assign(@RequestBody AssignByReferenceRequest req) {
        return new Response<>(service.assignByReference(req));
    }

    @PostMapping("/fetch-by-date")
    public Response<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest req) {
        return new Response<>(service.fetchTasksByDate(req));
    }

    // ✨ Feature: Change priority
    @PostMapping("/{id}/priority/{priority}")
    public Response<String> changePriority(@PathVariable Long id, @PathVariable String priority) {
        return new Response<>(service.changePriority(id, priority));
    }

    // ✨ Feature: Get by priority
    @GetMapping("/priority/{priority}")
    public Response<List<TaskManagementDto>> getByPriority(@PathVariable String priority) {
        return new Response<>(service.getTasksByPriority(priority));
    }

    // ✨ Feature: Add comment
    @PostMapping("/{id}/comment")
    public Response<String> comment(@PathVariable Long id, @RequestBody String comment) {
        return new Response<>(service.addComment(id, comment));
    }
}
