package com.example.kira.adminservice.data.dto;

import com.example.kira.adminservice.data.db.model.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.antlr.v4.runtime.misc.NotNull;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    private String id;  // Add this field for updates
    private String categoryName;
    private String description;
    private String status;
    private String createdBy;
    private String updatedBy;

}
