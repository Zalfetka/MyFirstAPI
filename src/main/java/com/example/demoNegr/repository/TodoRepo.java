package com.example.demoNegr.repository;

import com.example.demoNegr.entity.TodoEntity;
import org.springframework.data.repository.CrudRepository;

public interface TodoRepo extends CrudRepository <TodoEntity, Long> {
}
