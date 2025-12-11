package com.example.studentmanagement.controller;

import com.example.studentmanagement.dto.ApiResponse;
import com.example.studentmanagement.dto.StudentQueryDTO;
import com.example.studentmanagement.entity.Student;

import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")   //支持跨域访问
public class StudentController {
    @Autowired
    private StudentService studentService;
    //获取所有学生
    @GetMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<List<Student>> getAllStudent(){
        List<Student> students = studentService.getAllStudents();
        return ApiResponse.success(students,"获取学生列表成功");
    }
    //根据Id查询学生
    @GetMapping("/{id}")
    public ApiResponse<Student> getStudentById(@PathVariable Long id){
        Student student = studentService.getStudentById(id)
                .orElseThrow(()->new ResourceNotFoundException("学生不存在，id:"+id));
        return ApiResponse.success(student,"获取学生信息成功");
    }
    //根据学号查询学生
    @GetMapping("/studentId/{studentId}")
    public ResponseEntity<Student> getStudentByStudentId(@PathVariable String studentId){
        Optional<Student> student = studentService.getStudentByStudentId(studentId);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    //添加学生
    @PostMapping
    public ApiResponse<Student> addStudent(@Valid@RequestBody Student student){
        Student saveStudent = studentService.addStudent(student);
        return ApiResponse.success(saveStudent,"添加学生成功");
    }
    //更新学生信息
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ApiResponse<Student> updateStudent(@PathVariable Long id,@Valid@RequestBody Student studentDetails) {
            Student updatedStudent = studentService.updateStudent(id,studentDetails);
            return ApiResponse.success(updatedStudent,"更新学生信息成功");


    }
    //删除学生
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Student> deleteStudent(@PathVariable Long id){
            studentService.deleteStudent(id);
            return ApiResponse.success(null,"删除学生成功");

    }
    //根据姓名搜索
    @GetMapping("/search/simple")
    public List<Student> searchStudents(@RequestParam String name) {
        return studentService.searchStudentByName(name);
    }
    //根据班级查询
    @GetMapping("/class/{className}")
    public List<Student> getStudentsByClass(@PathVariable String className){
        return studentService.getStudentsByClass(className);
    }
    //按成绩排序
    @GetMapping("/sorted/score")
    public List<Student> ggetStudentsSortedByScore(){
        return studentService.getStudentsSortedByScore();
    }
    //统计信息
    @GetMapping("/stats/count")
    public long getStudentCount() {
        return studentService.getStudentCount();
    }
    //高级搜索
    @GetMapping("/search")
    public ApiResponse<Page<Student>> searchStudents(@ModelAttribute StudentQueryDTO query) {
        Page<Student> students = studentService.searchStudents(query);
        return ApiResponse.success(students,"搜索成功");
    }
    //获取班级列表
    @GetMapping("/classes")
    public ApiResponse<List<String>> getAllClasses() {
        List<String> classes = studentService.getAllClassNames();
        return ApiResponse.success(classes,"获取列表成功");
    }
    //获取统计信息
    @GetMapping("/statistics")
    public ApiResponse<Map<String,Object>> getStatistics() {
        Map<String,Object> stats = studentService.getStatistics();
        return ApiResponse.success(stats,"获取统计信息成功");
    }

}
