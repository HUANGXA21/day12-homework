package org.example.todobackend;


import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.todobackend.Dto.TodoRequestDto;
import org.example.todobackend.entity.Todo;
import org.example.todobackend.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class TodoControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;
    @Autowired
    private StringHttpMessageConverter stringHttpMessageConverter;

    @BeforeEach
    public void setUp() {
        todoRepository.deleteAll();
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE")
                .header("Origin", "http://localhost:3000");
        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @Test
    void should_response_empty_list_when_index_with_no_any_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todoRepository.save(todo);
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].text").value("Buy milk"))
                .andExpect(jsonPath("$[0].done").value(false));
    }

    @Test
    void should_response_one_todo_when_create_todo() throws Exception {
        TodoRequestDto requestDto = new TodoRequestDto("Buy milk", false);
        Gson gson = new Gson();
        String addTodo = gson.toJson(requestDto);
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON).content(addTodo);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_422_when_create_todo_text_no_content() throws Exception {
        TodoRequestDto requestDto = new TodoRequestDto("", false);
        Gson gson = new Gson();
        String addTodo = gson.toJson(requestDto);
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON).content(addTodo);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_201_when_create_todo_Ignore_client_sent_id() throws Exception {

        String requestBody = """ 
                { 
                    "id": "client-sent",
                    "text": "Buy bread", 
                    "done": false
                    }
                """;
        MockHttpServletRequestBuilder request = post("/todos")
                .contentType(MediaType.APPLICATION_JSON).content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_200_when_update_todo() throws Exception {
        TodoRequestDto createDto = new TodoRequestDto("Buy milk", false);
        Gson gson = new Gson();
        String createBody = gson.toJson(createDto);
        String createdId = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonObject jsonObject = JsonParser.parseString(createdId).getAsJsonObject();
        String id = jsonObject.get("id").getAsString();

        TodoRequestDto updateDto = new TodoRequestDto("Buy snacks", true);
        String updateBody = gson.toJson(updateDto);

        MockHttpServletRequestBuilder updateRequest = put("/todos/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.text").value("Buy snacks"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_response_200_when_update_Ignore_surplus_id_in_body() throws Exception {
        TodoRequestDto createDto1 = new TodoRequestDto("Buy milk1", false);
        TodoRequestDto createDto2 = new TodoRequestDto("Buy milk2", false);
        Gson gson = new Gson();
        String createBody1 = gson.toJson(createDto1);
        String createBody2 = gson.toJson(createDto2);
        String createdId1 = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody1))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonObject jsonObject1 = JsonParser.parseString(createdId1).getAsJsonObject();
        String id1 = jsonObject1.get("id").getAsString();

        String createdId2 = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody2))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonObject jsonObject2 = JsonParser.parseString(createdId2).getAsJsonObject();
        String id2 = jsonObject2.get("id").getAsString();

        String requestBody = """ 
                { 
                    "id": "%s",
                    "text": "Buy bread", 
                    "done": true
                }
                """.formatted(id2);

        MockHttpServletRequestBuilder updateRequest = put("/todos/" + id1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id1))
                .andExpect(jsonPath("$.text").value("Buy bread"))
                .andExpect(jsonPath("$.done").value(true));
    }


    @Test
    void should_response_404_when_update_todo_is_not_exist() throws Exception {
        Gson gson = new Gson();
        TodoRequestDto updateDto = new TodoRequestDto("Buy snacks", true);
        String updateBody = gson.toJson(updateDto);

        MockHttpServletRequestBuilder updateRequest = put("/todos/" + 123)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_response_422_when_update_todo_is_null() throws Exception {
        String requestBody = """ 
                {}
                """;
        MockHttpServletRequestBuilder updateRequest = put("/todos/" + 123)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(updateRequest)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_204_when_delete_todo() throws Exception {
        TodoRequestDto createDto = new TodoRequestDto("Buy milk", false);
        Gson gson = new Gson();
        String createBody = gson.toJson(createDto);
        String createdId = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonObject jsonObject = JsonParser.parseString(createdId).getAsJsonObject();
        String id = jsonObject.get("id").getAsString();

        TodoRequestDto updateDto = new TodoRequestDto("Buy snacks", true);
        String updateBody = gson.toJson(updateDto);

        MockHttpServletRequestBuilder updateRequest = delete("/todos/" + id)
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(updateRequest)
                .andExpect(status().isNoContent());
    }

    @Test
    void should_response_404_when_delete_non_existing_todo() throws Exception {
        Gson gson = new Gson();
        TodoRequestDto updateDto = new TodoRequestDto("Buy snacks", true);
        String updateBody = gson.toJson(updateDto);

        MockHttpServletRequestBuilder updateRequest = delete("/todos/" + 12334)
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(updateRequest)
                .andExpect(status().isNotFound());
    }

}
