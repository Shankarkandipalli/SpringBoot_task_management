package com.taskmanager.service.Impl;

import com.taskmanager.dtos.ApiResponse;
import com.taskmanager.dtos.TaskDTO;
import com.taskmanager.enums.Category;
import com.taskmanager.exception.BadRequestException;
import com.taskmanager.exception.NotFoundException;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Override
    public ApiResponse<TaskDTO> createTask(TaskDTO taskDTO, String email) {

        User user = userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));

        Task task = Task.builder()
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .category(taskDTO.getCategory()!=null ? taskDTO.getCategory() : Category.PERSONAL)
                .isCompleted(taskDTO.getIsCompleted()!=null ? taskDTO.getIsCompleted() : false)
                .user(user)
                .build();

        Task savedTask = taskRepository.save(task);
        TaskDTO savedTaskDTO = mapToDto(savedTask);

        return ApiResponse.<TaskDTO>builder()
                .data(savedTaskDTO)
                .statusCode(200)
                .message("Task created successfully")
                .build();
    }

    @Override
    public ApiResponse<List<TaskDTO>> getTasksUserByCategory(Category category, String email) {

        User user = userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found" + " with email: " + email));
        List<Task>tasks;
        if (category != null) {
            tasks = taskRepository.findByUserAndCategory(user, category);
        } else {
            tasks = taskRepository.findByUser(user);
        }
        List<TaskDTO> taskDTOs = tasks.stream().map(this::mapToDto).collect(Collectors.toList());
        String message = category != null ? "Tasks retrieved successfully for category: " + category : "All tasks retrieved successfully";
        return ApiResponse.<List<TaskDTO>>builder().statusCode(200).message(message).data(taskDTOs).build();
    }

    @Override
    public ApiResponse<?> deleteTask(Long taskId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found" + " with email: " + email));
        if (!taskRepository.existsById(taskId))
            throw new NotFoundException("Task not found with id: " + taskId);
        taskRepository.deleteById(taskId);
        return ApiResponse.builder().statusCode(204).message("Task deleted successfully").build();

    }

    @Override
    public ApiResponse<TaskDTO> toggleTaskCompletion(String email, Long taskId) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found" + " with email: " + email));

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new NotFoundException("Task not found with id: " + taskId));

        if (!task.getUser().getEmail().equals(email)) {
            throw new BadRequestException("Your Not Authorized to delete this Task. doesn't belong to you " + email);
        }
        task.setIsCompleted(!task.getIsCompleted());
        Task savedTask = taskRepository.save(task);
        String message = task.getIsCompleted() ? "Task marked as completed" : "Task marked as pending";
        TaskDTO savedTaskDTO = mapToDto(savedTask);

        return ApiResponse.<TaskDTO>builder()
                .data(savedTaskDTO)
                .statusCode(200)
                .message(message)
                .build();
    }

    public TaskDTO mapToDto(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .category(task.getCategory())
                .isCompleted(task.getIsCompleted())
                .build();
    }
    public Task mapToEntity(TaskDTO taskDTO) {
        return Task.builder()
                .id(taskDTO.getId())
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .category(taskDTO.getCategory())
                .isCompleted(taskDTO.getIsCompleted())
                .build();
    }
}
