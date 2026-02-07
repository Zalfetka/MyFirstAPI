package com.example.demoNegr.model;

import com.example.demoNegr.entity.TodoEntity;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class Todo {

    private Long id;
    private String title;
    private Boolean completed;

    public static Todo toModel (TodoEntity entity){
        Todo model = new Todo();
        model.setId(entity.getId());
        model.setTitle(entity.getTitle());
        model.setCompleted(entity.getCompleted());
        return model;
    }
}
