package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentQueryDTO;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class StudentService {
    @Autowired
    public StudentRepository studentRepository;
    //获取所有学生
    public List<Student> getAllStudents(){
        return studentRepository.findAll();
    }
    //根据Id查询学生
    public Optional<Student> getStudentById(Long id){
        return studentRepository.findById(id);
    }
    //根据学号查询学生
    public Optional<Student> getStudentByStudentId(String studentId){
        return studentRepository.findByStudentId(studentId);
    }
    //添加学生
    public Student addStudent(Student student){
        if(studentRepository.existsByStudentId(student.getStudentId())){
            throw new RuntimeException("学号"+student.getStudentId()+"已存在");
        }
        return studentRepository.save(student);
    }
    //更新学生信息
    public Student updateStudent(Long id,Student studentDetails) {
        Student student=studentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("学生不存在，id:"+id));
        if(!student.getStudentId().equals(studentDetails.getStudentId())
             && studentRepository.existsByStudentId(studentDetails.getStudentId())){
            throw new RuntimeException("学号"+studentDetails.getStudentId()+"已存在");
        }
        student.setStudentId(studentDetails.getStudentId());
        student.setName(studentDetails.getName());
        student.setAge(studentDetails.getAge());
        student.setGender(studentDetails.getGender());
        student.setClassName(studentDetails.getClassName());
        student.setScore(studentDetails.getScore());
        return studentRepository.save(student);
    }
    //删除学生
    public void deleteStudent(Long id){
        Student student = studentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("学生不存在,id:"+id));
        studentRepository.delete(student);
    }
    //根据姓名搜索
    public List<Student> searchStudentByName(String name){
        return studentRepository.findByNameContainingIgnoreCase(name);
    }
    //根据班级查询
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }
    //按成绩查询
    public List<Student> getStudentsSortedByScore() {
        return studentRepository.findAllOrderByScoreDesc();
    }
    //统计学生数量
    public long getStudentCount(){
        return studentRepository.count();
    }
    public Page<Student> searchStudents(StudentQueryDTO query) {
        Specification<Student> spec = studentRepository.buildSpecification(query);
        Sort sort = Sort.by(Sort.Direction.fromString(query.getSortDirection()),query.getSortBy());
        Pageable pageable = PageRequest.of(query.getPage(),query.getSize(),sort);
        return studentRepository.findAll(spec,pageable);
    }
    //获取所有班级列表 （用于搜索筛选）
    public List<String> getAllClassNames() {
        return studentRepository.findAll()
                .stream()
                .map(Student::getClassName)
                .distinct()
                .collect(Collectors.toList());
    }
   //统计信息
   public Map<String,Object> getStatistics() {
        Map<String,Object> stats = new HashMap<>();
        //学生总数
       stats.put("totalStudents",studentRepository.count());
       //各班级人数
       Map<String,Long> classCount = studentRepository.findAll()
               .stream()
               .collect(Collectors.groupingBy(Student::getClassName,Collectors.counting()));
       stats.put("studentByClass",classCount);
       //平均成绩
       Double averageScore = studentRepository.findAll()
               .stream()
               .mapToDouble(Student::getScore)
               .average()
               .orElse(0.0);
       stats.put("averageScore",Math.round(averageScore*100.0)/100.0);
       //成绩分布
       Map<String,Long> scoreDistrbution =studentRepository.findAll()
               .stream()
               .collect(Collectors.groupingBy(
                       student -> {
                           double score = student.getScore();
                           if (score >= 90) return "优秀(90-100)";
                           else if (score >= 80) return "良好(80-89)";
                           else if (score >= 70) return "中等(70-79)";
                           else if (score >= 60) return "及格(60-69)";
                           else return "不及格";
                       },
                       Collectors.counting()
               ));
       stats.put("scoreDistribution",scoreDistrbution);
       return stats;
   }

}
