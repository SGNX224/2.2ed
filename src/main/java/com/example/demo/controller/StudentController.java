package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Student;
import com.example.demo.service.IStudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
public class StudentController {

    @Autowired
    private IStudentService studentService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "5") Integer size,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) String studentNo,
                       @RequestParam(required = false) String major,
                       Model model) {
        Page<Student> page = new Page<>(current, size);
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (studentNo != null && !studentNo.isEmpty()) {
            wrapper.like("student_no", studentNo);
        }
        if (major != null && !major.isEmpty()) {
            wrapper.like("major", major);
        }
        wrapper.orderByDesc("id");
        Page<Student> result = studentService.page(page, wrapper);
        model.addAttribute("page", result);
        model.addAttribute("name", name != null ? name : "");
        model.addAttribute("studentNo", studentNo != null ? studentNo : "");
        model.addAttribute("major", major != null ? major : "");
        return "list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("student", new Student());
        return "add";
    }

    @PostMapping("/save")
    public String save(@Valid Student student, BindingResult result,
                       RedirectAttributes attributes) {
        if (result.hasErrors()) {
            return "add";
        }
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", student.getStudentNo());
        if (studentService.count(wrapper) > 0) {
            result.rejectValue("studentNo", "error.student", "学号已存在");
            return "add";
        }
        studentService.save(student);
        attributes.addFlashAttribute("msg", "添加成功");
        return "redirect:/list";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Student student = studentService.getById(id);
        model.addAttribute("student", student);
        return "edit";
    }

    @PostMapping("/update")
    public String update(@Valid Student student, BindingResult result,
                         RedirectAttributes attributes) {
        if (result.hasErrors()) {
            return "edit";
        }
        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", student.getStudentNo())
                .ne("id", student.getId());
        if (studentService.count(wrapper) > 0) {
            result.rejectValue("studentNo", "error.student", "学号已存在");
            return "edit";
        }
        studentService.updateById(student);
        attributes.addFlashAttribute("msg", "修改成功");
        return "redirect:/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes attributes) {
        studentService.removeById(id);
        attributes.addFlashAttribute("msg", "删除成功");
        return "redirect:/list";
    }
}