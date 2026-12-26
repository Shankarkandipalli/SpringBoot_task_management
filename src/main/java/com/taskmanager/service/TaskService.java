package com.taskmanager.service;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.TaskDTO;
import com.taskmanager.enums.Category;

import java.util.List;

public interface TaskService {

    ApiResponse<TaskDTO> createTask(TaskDTO taskDTO, String email);

    ApiResponse<List<TaskDTO>> getTasksUserByCategory(Category category, String name);

    ApiResponse<?> deleteTask(Long taskId, String name);

    ApiResponse<TaskDTO> toggleTaskCompletion(String email, Long taskId);


}
