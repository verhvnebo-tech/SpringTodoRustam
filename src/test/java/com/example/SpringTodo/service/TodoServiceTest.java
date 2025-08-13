package com.example.SpringTodo.service;

import com.example.SpringTodo.dto.TodoRequestDto;
import com.example.SpringTodo.dto.TodoResponseDto;
import com.example.SpringTodo.entity.Todo;
import com.example.SpringTodo.entity.Status;
import com.example.SpringTodo.repository.TodoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private final LocalDateTime testTime = LocalDateTime.now();

    @Test
    void shouldCreateTodoSuccessfully() {
        // Подготовка
        TodoRequestDto request = new TodoRequestDto();
        request.setTitle("Test Task");
        request.setDescription("Test Description");
        request.setStatus("TODO");

        Todo savedTodo = new Todo();
        savedTodo.setId(1L);
        savedTodo.setTitle("Test Task");
        savedTodo.setStatus(Status.TODO);
        savedTodo.setCreatedAt(testTime);

        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        TodoResponseDto result = todoService.createTodo(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Task", result.getTitle());
        assertEquals("TODO", result.getStatus());
        assertEquals(testTime, result.getCreatedAt());
    }

    @Test
    void shouldGetAllTodosWithFiltering() {

        Todo todo1 = new Todo(1L, "Task 1", "Desc 1", Status.TODO, testTime, null);
        Todo todo2 = new Todo(2L, "Task 2", "Desc 2", Status.DONE, testTime.plusDays(1), null);

        when(todoRepository.findAll()).thenReturn(List.of(todo1, todo2));
        when(todoRepository.findByStatus(Status.DONE)).thenReturn(List.of(todo2));


        List<TodoResponseDto> allResults = todoService.getAllTodos(null, null);
        assertEquals(2, allResults.size());


        List<TodoResponseDto> filteredResults = todoService.getAllTodos("DONE", null);
        assertEquals(1, filteredResults.size());
        assertEquals("Task 2", filteredResults.get(0).getTitle());
    }

    @Test
    void shouldUpdateTodoCorrectly() {

        Long todoId = 1L;
        Todo existingTodo = new Todo(todoId, "Old Title", "Old Desc", Status.TODO, testTime, null);

        TodoRequestDto updateRequest = new TodoRequestDto();
        updateRequest.setTitle("New Title");
        updateRequest.setDescription("New Desc");
        updateRequest.setStatus("IN_PROGRESS");

        when(todoRepository.findById(todoId)).thenReturn(Optional.of(existingTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(existingTodo);


        TodoResponseDto result = todoService.updateTodo(todoId, updateRequest);


        assertEquals("New Title", result.getTitle());
        assertEquals("New Desc", result.getDescription());
        assertEquals("IN_PROGRESS", result.getStatus());
    }

    @Test
    void shouldThrowExceptionWhenTodoNotFoundForUpdate() {

        when(todoRepository.findById(anyLong())).thenReturn(Optional.empty());


        assertThrows(RuntimeException.class, () -> {
            todoService.updateTodo(1L, new TodoRequestDto());
        });
    }

    @Test
    void shouldDeleteTodoWithoutErrors() {

        Long todoId = 1L;
        doNothing().when(todoRepository).deleteById(todoId);


        todoService.deleteTodo(todoId);


        verify(todoRepository, times(1)).deleteById(todoId);
    }
}