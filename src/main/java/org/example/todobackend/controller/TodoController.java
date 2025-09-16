package org.example.todobackend.controller;

import jakarta.validation.Valid;
import org.example.todobackend.Dto.TodoRequestDto;
import org.example.todobackend.entity.Todo;
import org.example.todobackend.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    List<Todo> index() {
        return todoService.index();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Todo create(@Valid @RequestBody TodoRequestDto request) {
        return todoService.create(request);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    Todo update(@PathVariable String id, @RequestBody TodoRequestDto request) {
        return todoService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id) {
        todoService.delete(id);
    }
}
