package com.example.SpringTodo.repository;


import com.example.SpringTodo.entity.Status;
import com.example.SpringTodo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByStatus(Status status);

    @Query("SELECT t FROM Todo t ORDER BY t.dueDate ASC")
    List<Todo> findAllOrderByDueDateAsc();

    @Query("SELECT t FROM Todo t ORDER BY t.status ASC")
    List<Todo> findAllOrderByStatusAsc();
}