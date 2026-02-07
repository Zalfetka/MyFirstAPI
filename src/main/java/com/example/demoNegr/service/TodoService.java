package com.example.demoNegr.service;

import com.example.demoNegr.entity.TodoEntity;
import com.example.demoNegr.entity.UserEntity;
import com.example.demoNegr.model.Todo;
import com.example.demoNegr.repository.TodoRepo;
import com.example.demoNegr.repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class TodoService {

    private final TodoRepo todoRepo;
    private final UserRepo userRepo;

    public Todo createTodo(TodoEntity todo, Long userId ){
        UserEntity user = userRepo.findById(userId).get();
        todo.setUser(user);
        return Todo.toModel(todoRepo.save(todo));
    }

    public Todo completeTodo(Long id ){
        TodoEntity todo = todoRepo.findById(id).get();
        todo.setCompleted(!todo.getCompleted());
        return Todo.toModel(todoRepo.save(todo));
    }
}
