package com.example.studentmanagement.repository;

import com.example.studentmanagement.dto.StudentQueryDTO;
import com.example.studentmanagement.entity.Student;
import jakarta.persistence.Id;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.criteria.Predicate;

@Repository
public interface StudentRepository extends JpaRepository<Student,Long>, JpaSpecificationExecutor<Student> {
    //根据学号查询学生
    Optional<Student> findByStudentId(String studentId);
    //根据姓名模糊查询
    List<Student> findByNameContainingIgnoreCase(String name);
    //根据班级查询
    List<Student> findByClassName(String className);
    //根据成绩范围查询
    List<Student> findByScoreBetween(Double minScore,Double maxScore);
    //根据性别查询
    List<Student> findByGender(String gender);
    //自定义查询:按成绩降序排列
    @Query("SELECT s from Student s order by s.score DESC ")
    List<Student> findAllOrderByScoreDesc();
    //自定义查询：查询某个班级地平均成绩
    @Query("select AVG (s.score) from Student s where s.className= : className")
    List<Student> findAverageScoreByClassName(@Param("className")String className);

    //检查学号是否存在
    boolean existsByStudentId(String studentId);
    //动态查询方法   --->生成查询条件
    default Specification<Student> buildSpecification(StudentQueryDTO query){
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if(query.getName() != null && !query.getName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%"+query.getName().toLowerCase()+"%"
                ));
            }
            if(query.getClassName()!=null && !query.getClassName().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("className"),query.getClassName()));
            }
            if(query.getGender() != null &&!query.getGender().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("gender"),query.getGender()));
            }
            if(query.getMinScore() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("score"),query.getMinScore()));
            }
            if(query.getMaxScore() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("score"),query.getMaxScore()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }


}
