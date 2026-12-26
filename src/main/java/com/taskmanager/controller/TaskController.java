package com.taskmanager.controller;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.TaskDTO;
import com.taskmanager.enums.Category;
import com.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    @PostMapping("create")
    public ResponseEntity<ApiResponse<TaskDTO>> createTask(@RequestBody TaskDTO taskDTO, Authentication authentication) {
        return ResponseEntity.ok(taskService.createTask(taskDTO, authentication.getName()));
    }

    @DeleteMapping("delete/{taskId}")
    public ResponseEntity<ApiResponse<?>> deleteTask(@PathVariable Long taskId,Authentication authentication) {
        return ResponseEntity.ok(taskService.deleteTask(taskId,authentication.getName()));
    }
    @GetMapping("all")
    public ResponseEntity<ApiResponse<List<TaskDTO>>>  getTasksUserByCategory
            (@RequestParam(required = false) Category category, Authentication authentication) {
        return ResponseEntity.ok(taskService.getTasksUserByCategory(category, authentication.getName()));
    }
    @PatchMapping("toggle-completion/{taskId}")
    public ResponseEntity<ApiResponse<TaskDTO>> toggleTaskCompletion(@PathVariable Long taskId, Authentication authentication) {
        return ResponseEntity.ok(taskService.toggleTaskCompletion(authentication.getName(), taskId));
    }

}