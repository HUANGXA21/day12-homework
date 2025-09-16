package org.example.todobackend.service;

import jakarta.transaction.Transactional;
import org.example.todobackend.Dto.TodoRequestDto;
import org.example.todobackend.entity.Todo;
import org.example.todobackend.repository.TodoRepository;
import org.example.todobackend.utils.ConversionUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo create(TodoRequestDto request) {
        Todo todo = ConversionUtil.convertToTodo(request);
        return todoRepository.save(todo);
    }

    @Transactional
    public Todo update(String id, TodoRequestDto request) {
        if (request.getDone() == null && request.getText() == null) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY);
        }
        Todo todo = ConversionUtil.convertToTodoAndId(id, request);
        if (findById(id).isPresent()) {
            return todoRepository.save(todo);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private Optional<Todo> findById(String id) {
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return todo;
    }

    public void delete(String id) {
        findById(id);
        todoRepository.deleteById(id);
    }
}
