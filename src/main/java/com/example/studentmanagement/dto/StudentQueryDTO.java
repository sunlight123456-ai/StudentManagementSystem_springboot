package com.example.studentmanagement.dto;


import lombok.Data;

@Data
public class StudentQueryDTO {
    private String name;
    private String className;
    private String gender;
    private String minScore;
    private String maxScore;
    private Integer page=0;
    private Integer size=10;
    private String sortBy="id";
    private String sortDirection="asc";
    public Integer getPage() {
        return page != null && page>=0? page:0;
    }
    public Integer getSize() {
        return size != null && size>=0 && size<=100? size:10;
    }


}

