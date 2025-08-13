package com.example.SpringTodo.service;

import com.example.SpringTodo.dto.TodoRequestDto;
import com.example.SpringTodo.dto.TodoResponseDto;
import com.example.SpringTodo.entity.Todo;
import com.example.SpringTodo.entity.Status;
import com.example.SpringTodo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {
    private final TodoRepository todoRepository;

    public List<TodoResponseDto> getAllTodos(String status, String sortBy) {
        List<Todo> todos;

        if (status != null) {
            todos = todoRepository.findByStatus(Status.valueOf(status.toUpperCase()));
        } else if ("dueDate".equals(sortBy)) {
            todos = todoRepository.findAllOrderByDueDateAsc();
        } else if ("status".equals(sortBy)) {
            todos = todoRepository.findAllOrderByStatusAsc();
        } else {
            todos = todoRepository.findAll();
        }

        return todos.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public TodoResponseDto createTodo(TodoRequestDto dto) {
        Todo todo = new Todo();
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setDueDate(dto.getDueDate());
        todo.setStatus(Status.valueOf(dto.getStatus().toUpperCase()));

        Todo savedTodo = todoRepository.save(todo);
        return convertToDto(savedTodo);
    }

    public TodoResponseDto updateTodo(Long id, TodoRequestDto dto) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found"));

        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setDueDate(dto.getDueDate());
        todo.setStatus(Status.valueOf(dto.getStatus().toUpperCase()));

        return convertToDto(todoRepository.save(todo));
    }

    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }

    private TodoResponseDto convertToDto(Todo todo) {
        TodoResponseDto dto = new TodoResponseDto();
        dto.setId(todo.getId());
        dto.setTitle(todo.getTitle());
        dto.setDescription(todo.getDescription());
        dto.setDueDate(todo.getDueDate());
        dto.setStatus(todo.getStatus().name());
        dto.setCreatedAt(todo.getCreatedAt());
        return dto;
    }
}