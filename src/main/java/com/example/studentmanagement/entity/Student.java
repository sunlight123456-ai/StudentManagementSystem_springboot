package com.example.studentmanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //学号
    @NotBlank(message = "学号不能为空")
    @Column(unique = true,nullable = false)
    private String studentId;

    //姓名
    @NotBlank(message = "姓名不能为空")
    @Size(min = 2,max = 20,message = "长度必须在2-20之间")
    private String name;

    //年龄
    @NotNull(message = "年龄不能为空")
    @Min(value = 16,message = "年龄必须大于16岁")
    @Max(value = 60,message = "年龄必须小于60岁")
    private Integer age;

    //性别
    @NotBlank(message = "性别不能为空")
    private String gender;

    //分数
    @NotNull(message = "分数不能为空")
    @DecimalMin(value = "0.0",message = "成绩不能小于0")
    @DecimalMax(value = "100.0",message = "成绩不能大于100")
    private Double score;

    //班级
    @NotBlank(message = "班级不能为空")
    private String className;



}









































//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;

//@Data
//@AllArgsConstructor
//@NoArgsConstructor