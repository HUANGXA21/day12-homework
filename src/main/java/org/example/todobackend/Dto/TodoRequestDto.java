package org.example.todobackend.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodoRequestDto {

    @NotBlank(message = "待办事项内容不能为空")
    private String text;

    private Boolean done;

    public TodoRequestDto() {
    }

    public TodoRequestDto(String text, Boolean done) {
        this.text = text;
        this.done = done;
    }
}
