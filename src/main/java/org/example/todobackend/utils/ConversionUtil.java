package org.example.todobackend.utils;

import org.example.todobackend.Dto.TodoRequestDto;
import org.example.todobackend.entity.Todo;

public class ConversionUtil {
    public static Todo convertToTodo(TodoRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }
        return new Todo(null, requestDto.getText(), requestDto.getDone());
    }
}
