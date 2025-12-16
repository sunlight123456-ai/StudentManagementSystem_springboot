package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentQueryDTO;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@CacheConfig(cacheNames = "students")
public class StudentService {
    @Autowired
    public StudentRepository studentRepository;
    //获取所有学生
    @Cacheable(key="'all'",unless = "#result==null or #result.isEmpty()")
    public List<Student> getAllStudents(){
        log.info("从数据库查询所有学生");
        return studentRepository.findAll();
    }
    //根据Id查询学生
    @Cacheable(key = "#id",unless = "#result == null")
    public Optional<Student> getStudentById(Long id){
        log.info("从数据库查询学生，ID:{}",id);
        return studentRepository.findById(id);
    }
    //根据学号查询学生
    @Cacheable(key = "'studentId:'+#studentId",unless = "#result == null ")
    public Optional<Student> getStudentByStudentId(String studentId){
        log.info("从数据库查询学生,学号:{}",studentId);
        return studentRepository.findByStudentId(studentId);
    }
    //添加学生
    @Transactional
    @CacheEvict(key = "'all'")
    public Student addStudent(Student student){
        log.info("添加学生：{}",student.getName());
        if(studentRepository.existsByStudentId(student.getStudentId())){
            throw new RuntimeException("学号"+student.getStudentId()+"已存在");
        }
        return studentRepository.save(student);
    }
    //更新学生信息
    @Transactional
    @CachePut(key = "#id",condition = "#result !=null")
    @CacheEvict(key = "'all'")
    public Student updateStudent(Long id,Student studentDetails) {
        log.info("更新学生，ID:{}",id);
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
    @Transactional
    @Caching(
            evict = {
                    @CacheEvict(key = "#id"),
                    @CacheEvict(key = "'all'")
            }
    )
    public void deleteStudent(Long id){
        log.info("删除学生，ID：{}",id);
        Student student = studentRepository.findById(id)
                .orElseThrow(()->new RuntimeException("学生不存在,id:"+id));
        studentRepository.delete(student);
    }
    //根据姓名搜索
    @Cacheable(keyGenerator = "cacheKeyGenerator",unless = "#result == null or #result.isEmpty()")
    public List<Student> searchStudentByName(String name){
        log.info("从数据库搜索学生，姓名：{}",name);
        return studentRepository.findByNameContainingIgnoreCase(name);
    }
    //根据班级查询
    @Cacheable(key = "'class:'+#className",unless = "#result == null or #result.isEmpty()")
    public List<Student> getStudentsByClass(String className) {
        return studentRepository.findByClassName(className);
    }
    //按成绩查询
    @Cacheable(key = "'sortedByScore'",unless = "#result == null or #result.isEmpty()")
    public List<Student> getStudentsSortedByScore() {
        return studentRepository.findAllOrderByScoreDesc();
    }
    //统计学生数量
    public long getStudentCount(){
        return studentRepository.count();
    }
    @Cacheable(keyGenerator = "cacheKeyGenerator",condition = "#query.page==0 && #query.size == 10")
    public Page<Student> searchStudents(StudentQueryDTO query) {
        Specification<Student> spec = studentRepository.buildSpecification(query);
        Sort sort = Sort.by(Sort.Direction.fromString(query.getSortDirection()),query.getSortBy());
        Pageable pageable = PageRequest.of(query.getPage(),query.getSize(),sort);
        return studentRepository.findAll(spec,pageable);
    }
    //获取所有班级列表 （用于搜索筛选）
    @Cacheable(key = "'allClasses'",unless = "#result == null or #result.isEmpty()")
    public List<String> getAllClassNames() {
        return studentRepository.findAll()
                .stream()
                .map(Student::getClassName)
                .distinct()
                .collect(Collectors.toList());
    }
   //统计信息
   @Cacheable(key = "'statistics'",unless = "#result == null or #result.isEmpty()")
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
   //批量清除所有学生缓存
    @CacheEvict(allEntries = true)
    public void clearAllCache() {
        log.info("清除所有学生相关缓存");
    }
    //批量导入学生 - 清除所有学生
    @Transactional
    @CacheEvict(allEntries = true)
    public List<Student> batchImport(List<Student> students) {
        log.info("批量导入学生，数量：{}",students.size());
        //验证学号唯一性
        Set<String> studentIds = new HashSet<>();
        for(Student student:students){
            if(!studentIds.add(student.getStudentId())){
                throw  new RuntimeException("批量导入中发现重复学号： "+student.getStudentId());
            }
            if(studentRepository.existsByStudentId(student.getStudentId())){
                throw new RuntimeException("学号已存在："+student.getStudentId());
            }
        }
        List<Student> savedStudents = studentRepository.saveAll(students);
        log.info("批量导入成功，导入数量：{}",savedStudents.size());
        return savedStudents;
    }

}
