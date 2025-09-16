package org.example.todobackend.repository;

import org.example.todobackend.controller.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TodoRepository extends JpaRepository<Todo,String> {
}
