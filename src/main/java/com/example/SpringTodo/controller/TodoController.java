package com.example.SpringTodo.controller;

import com.example.SpringTodo.dto.TodoRequestDto;
import com.example.SpringTodo.dto.TodoResponseDto;
import com.example.SpringTodo.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {
    private final TodoService todoService;

    @GetMapping
    public List<TodoResponseDto> getAllTodos(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy) {
        return todoService.getAllTodos(status, sortBy);
    }

    @PostMapping
    public TodoResponseDto createTodo(@RequestBody TodoRequestDto dto) {
        return todoService.createTodo(dto);
    }

    @PutMapping("/{id}")
    public TodoResponseDto updateTodo(@PathVariable Long id, @RequestBody TodoRequestDto dto) {
        return todoService.updateTodo(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
    }
}