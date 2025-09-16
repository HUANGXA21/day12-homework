package org.example.todobackend.service;

import org.example.todobackend.Dto.TodoRequestDto;
import org.example.todobackend.entity.Todo;
import org.example.todobackend.repository.TodoRepository;
import org.example.todobackend.utils.ConversionUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
public class TodoService {
    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> index() {
        return todoRepository.findAll();
    }

    public Todo create(TodoRequestDto request){
        Todo todo = ConversionUtil.convertToTodo(request);
        return todoRepository.save(todo);
    }
}
