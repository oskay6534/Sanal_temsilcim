package com.sanaltemsilcim.gorev4_academic.catalog;

import static com.sanaltemsilcim.gorev4_academic.catalog.CatalogInput.*;
import static com.sanaltemsilcim.gorev4_academic.catalog.CatalogResponse.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/academic")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) { this.catalog=catalog; }

    @GetMapping("/faculties")
    List<FacultyView> faculties() { return catalog.faculties(); }

    @PostMapping("/faculties")
    FacultyView createFaculty(@Valid @RequestBody Faculty f) { return catalog.createFaculty(f); }

    @PutMapping("/faculties/{id}")
    FacultyView updateFaculty(@PathVariable long id,@Valid @RequestBody Faculty f) { return catalog.updateFaculty(id,f); }

    @GetMapping("/departments")
    List<DepartmentView> departments(@RequestParam(required=false) Long fakulteId) { return catalog.departments(fakulteId); }

    @PostMapping("/departments")
    DepartmentView createDepartment(@Valid @RequestBody Department d) { return catalog.createDepartment(d); }

    @PutMapping("/departments/{id}")
    DepartmentView updateDepartment(@PathVariable long id,@Valid @RequestBody Department d) { return catalog.updateDepartment(id,d); }

    @GetMapping("/departments/{id}/students")
    List<Map<String,Object>> departmentStudents(@PathVariable long id) { return catalog.departmentStudents(id); }

    @GetMapping("/instructors")
    List<Map<String, Object>> instructors() {
        return catalog.activeInstructors();
    }

    @GetMapping("/departments/{id}/instructors")
    List<Map<String,Object>> departmentInstructors(@PathVariable long id) { return catalog.departmentInstructors(id); }

    @GetMapping("/classrooms")
    List<RoomView> rooms() { return catalog.rooms(); }

    @PostMapping("/classrooms")
    RoomView createRoom(@Valid @RequestBody Room r) { return catalog.createRoom(r); }

    @PutMapping("/classrooms/{id}")
    RoomView updateRoom(@PathVariable long id,@Valid @RequestBody Room r) { return catalog.updateRoom(id,r); }

    @GetMapping("/courses")
    List<CourseView> courses() { return catalog.courses(); }

    @PostMapping("/courses")
    CourseView createCourse(@Valid @RequestBody Course d) { return catalog.createCourse(d); }

    @PutMapping("/courses/{id}")
    CourseView updateCourse(@PathVariable long id,@Valid @RequestBody Course d) { return catalog.updateCourse(id,d); }

    @GetMapping("/semesters")
    List<SemesterView> semesters() { return catalog.semesters(); }

    @PostMapping("/semesters")
    SemesterView createSemester(@Valid @RequestBody Semester d) { return catalog.createSemester(d); }

    @PutMapping("/semesters/{id}/active")
    SemesterView activateSemester(@PathVariable long id) { return catalog.activateSemester(id); }

    @GetMapping("/classes")
    List<ClassView> classes() { return catalog.classes(); }

    @PostMapping("/classes")
    ClassView createClass(@Valid @RequestBody SchoolClass s) { return catalog.createClass(s); }

    @PutMapping("/classes/{id}")
    ClassView updateClass(@PathVariable long id,@Valid @RequestBody SchoolClass s) { return catalog.updateClass(id,s); }

    @PutMapping("/classes/{id}/students/{student}")
    void addStudent(@PathVariable long id,@PathVariable long student) { catalog.addStudent(id,student); }

    @DeleteMapping("/classes/{id}/students/{student}")
    void removeStudent(@PathVariable long id,@PathVariable long student) { catalog.removeStudent(id,student); }

    @GetMapping("/classes/{id}/students")
    List<Map<String,Object>> classStudents(@PathVariable long id) { return catalog.classStudents(id); }

    @GetMapping("/classes/{id}/offerings")
    List<Map<String,Object>> classCourses(@PathVariable long id) { return catalog.classCourses(id); }

    @GetMapping("/classes/{id}/schedule")
    List<Map<String,Object>> classSchedule(@PathVariable long id) { return catalog.classSchedule(id); }
}
