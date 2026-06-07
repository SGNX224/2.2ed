package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StudentService 集成测试（使用 MySQL 测试数据库）
 */
@SpringBootTest
@DisplayName("StudentService 服务层集成测试")
class StudentServiceTest {

    @Autowired
    private IStudentService studentService;

    @BeforeEach
    void setUp() {
        // 每次测试前清空表数据
        studentService.remove(new QueryWrapper<>());
    }

    private Student buildStudent(String studentNo, String name) {
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setName(name);
        student.setAge(20);
        student.setGender("男");
        student.setMajor("计算机科学");
        student.setPhone("13800138000");
        student.setEmail(name.toLowerCase() + "@example.com");
        return student;
    }

    // ======================== 新增测试 ========================

    @Test
    @DisplayName("新增学生 - 成功保存并可通过 ID 查询")
    void testSave() {
        Student student = buildStudent("2024001", "张三");
        boolean saved = studentService.save(student);

        assertTrue(saved, "保存应返回 true");
        assertNotNull(student.getId(), "保存后 ID 应自动赋值");

        Student found = studentService.getById(student.getId());
        assertNotNull(found, "应能通过 ID 查到学生");
        assertEquals("张三", found.getName());
        assertEquals("2024001", found.getStudentNo());
    }

    @Test
    @DisplayName("批量新增学生 - 一次保存多条记录")
    void testSaveBatch() {
        List<Student> students = List.of(
                buildStudent("2024010", "学生A"),
                buildStudent("2024011", "学生B"),
                buildStudent("2024012", "学生C")
        );

        boolean saved = studentService.saveBatch(students);
        assertTrue(saved, "批量保存应返回 true");
        assertEquals(3, studentService.count(), "表中应有3条记录");
    }

    // ======================== 查询测试 ========================

    @Test
    @DisplayName("按 ID 查询 - 记录存在时返回学生对象")
    void testGetByIdExists() {
        Student student = buildStudent("2024002", "李四");
        studentService.save(student);

        Student found = studentService.getById(student.getId());
        assertNotNull(found);
        assertEquals("李四", found.getName());
    }

    @Test
    @DisplayName("按 ID 查询 - 记录不存在时返回 null")
    void testGetByIdNotExists() {
        Student found = studentService.getById(9999L);
        assertNull(found, "不存在的 ID 应返回 null");
    }

    @Test
    @DisplayName("条件查询 - 按姓名精确匹配")
    void testQueryByName() {
        studentService.save(buildStudent("2024003", "王五"));
        studentService.save(buildStudent("2024004", "赵六"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("name", "王五");
        List<Student> result = studentService.list(wrapper);

        assertEquals(1, result.size());
        assertEquals("王五", result.get(0).getName());
    }

    @Test
    @DisplayName("模糊查询 - 按姓名关键字 like 查询")
    void testQueryByNameLike() {
        studentService.save(buildStudent("2024005", "张伟"));
        studentService.save(buildStudent("2024006", "张强"));
        studentService.save(buildStudent("2024007", "李明"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.like("name", "张");
        List<Student> result = studentService.list(wrapper);

        assertEquals(2, result.size(), "应查到2位姓张的学生");
    }

    @Test
    @DisplayName("条件查询 - 按学号精确匹配")
    void testQueryByStudentNo() {
        studentService.save(buildStudent("2024008", "孙七"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("student_no", "2024008");
        List<Student> result = studentService.list(wrapper);

        assertEquals(1, result.size());
        assertEquals("孙七", result.get(0).getName());
    }

    @Test
    @DisplayName("统计查询 - count 返回正确记录数")
    void testCount() {
        studentService.save(buildStudent("2024020", "学生1"));
        studentService.save(buildStudent("2024021", "学生2"));

        assertEquals(2, studentService.count());
    }

    // ======================== 分页查询测试 ========================

    @Test
    @DisplayName("分页查询 - 返回正确的分页结果")
    void testPage() {
        for (int i = 1; i <= 12; i++) {
            studentService.save(buildStudent(
                    String.format("2024%03d", i), "学生" + i));
        }

        Page<Student> page = new Page<>(1, 5);
        Page<Student> result = studentService.page(page, new QueryWrapper<>());

        assertEquals(12, result.getTotal(), "总记录数应为12");
        assertEquals(3, result.getPages(), "总页数应为3");
        assertEquals(5, result.getRecords().size(), "当前页应有5条记录");
    }

    @Test
    @DisplayName("分页查询第二页 - 返回正确记录")
    void testPageSecondPage() {
        for (int i = 1; i <= 12; i++) {
            studentService.save(buildStudent(
                    String.format("2024%03d", i), "学生" + i));
        }

        Page<Student> page = new Page<>(2, 5);
        Page<Student> result = studentService.page(page, new QueryWrapper<>());

        assertEquals(5, result.getRecords().size(), "第二页也应有5条记录");
        assertEquals(2, result.getCurrent(), "当前页码应为2");
    }

    // ======================== 更新测试 ========================

    @Test
    @DisplayName("更新学生信息 - 修改后查询到新值")
    void testUpdate() {
        Student student = buildStudent("2024030", "周八");
        studentService.save(student);

        student.setName("周八改");
        student.setAge(25);
        boolean updated = studentService.updateById(student);

        assertTrue(updated, "更新应返回 true");
        Student found = studentService.getById(student.getId());
        assertEquals("周八改", found.getName());
        assertEquals(25, found.getAge());
    }

    @Test
    @DisplayName("更新不存在的记录 - 返回 false")
    void testUpdateNotExists() {
        Student student = buildStudent("2024099", "不存在");
        student.setId(9999L);

        boolean updated = studentService.updateById(student);
        assertFalse(updated, "更新不存在的记录应返回 false");
    }

    // ======================== 删除测试 ========================

    @Test
    @DisplayName("按 ID 删除 - 删除后无法再查到")
    void testRemoveById() {
        Student student = buildStudent("2024040", "吴九");
        studentService.save(student);
        Long id = student.getId();

        boolean removed = studentService.removeById(id);
        assertTrue(removed, "删除应返回 true");
        assertNull(studentService.getById(id), "删除后应查不到该记录");
    }

    @Test
    @DisplayName("按 ID 删除不存在的记录 - 不抛异常")
    void testRemoveByIdNotExists() {
        assertDoesNotThrow(() -> studentService.removeById(9999L),
                "删除不存在的记录不应抛异常");
    }

    @Test
    @DisplayName("条件删除 - 按条件批量删除")
    void testRemoveByCondition() {
        studentService.save(buildStudent("2024050", "郑十A"));
        studentService.save(buildStudent("2024051", "郑十B"));
        studentService.save(buildStudent("2024052", "其他"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.like("name", "郑十");
        studentService.remove(wrapper);

        assertEquals(1, studentService.count(), "应只剩下1条记录");
    }

    // ======================== 边界与补充测试 ========================

    @Test
    @DisplayName("空表查询 - list() 返回空列表")
    void testListEmptyTable() {
        List<Student> result = studentService.list();
        assertNotNull(result);
        assertTrue(result.isEmpty(), "空表应返回空列表");
    }

    @Test
    @DisplayName("空表 count - 返回 0")
    void testCountEmptyTable() {
        assertEquals(0, studentService.count(), "空表 count 应为0");
    }

    @Test
    @DisplayName("全表查询 - list() 返回所有记录")
    void testListAll() {
        studentService.save(buildStudent("2024070", "学生X"));
        studentService.save(buildStudent("2024071", "学生Y"));
        studentService.save(buildStudent("2024072", "学生Z"));

        List<Student> result = studentService.list();
        assertEquals(3, result.size(), "应返回全部3条记录");
    }

    @Test
    @DisplayName("条件 count - 按条件统计记录数")
    void testCountWithCondition() {
        studentService.save(buildStudent("2024080", "陈一"));
        studentService.save(buildStudent("2024081", "陈二"));
        studentService.save(buildStudent("2024082", "其他"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.like("name", "陈");
        long count = studentService.count(wrapper);
        assertEquals(2, count, "姓陈的学生应有2人");
    }

    @Test
    @DisplayName("分页查询超出页码范围 - 返回空记录列表")
    void testPageBeyondRange() {
        studentService.save(buildStudent("2024090", "仅一条"));

        Page<Student> page = new Page<>(100, 5);
        Page<Student> result = studentService.page(page, new QueryWrapper<>());

        assertEquals(1, result.getTotal(), "总记录数应为1");
        assertTrue(result.getRecords().isEmpty(), "超出页码范围应返回空记录");
    }

    @Test
    @DisplayName("排序查询 - orderByDesc 按 ID 降序")
    void testOrderByDesc() {
        studentService.save(buildStudent("2024091", "先保存"));
        studentService.save(buildStudent("2024092", "后保存"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("id");
        List<Student> result = studentService.list(wrapper);

        assertEquals(2, result.size());
        assertEquals("后保存", result.get(0).getName(), "第一条应是后保存的记录");
        assertEquals("先保存", result.get(1).getName(), "第二条应是先保存的记录");
    }

    @Test
    @DisplayName("更新部分字段 - 仅修改 age 不影响其他字段")
    void testUpdatePartialFields() {
        Student student = buildStudent("2024093", "部分更新");
        studentService.save(student);

        Student toUpdate = studentService.getById(student.getId());
        toUpdate.setAge(99);
        studentService.updateById(toUpdate);

        Student found = studentService.getById(student.getId());
        assertEquals(99, found.getAge(), "age 应被更新为99");
        assertEquals("部分更新", found.getName(), "name 应保持不变");
        assertEquals("2024093", found.getStudentNo(), "studentNo 应保持不变");
    }

    @Test
    @DisplayName("批量保存后逐条验证 - 每条记录 ID 均不为空")
    void testSaveBatchIdsNotNull() {
        List<Student> students = List.of(
                buildStudent("2024095", "批量A"),
                buildStudent("2024096", "批量B"),
                buildStudent("2024097", "批量C")
        );

        studentService.saveBatch(students);

        for (Student s : students) {
            assertNotNull(s.getId(), "批量保存后每条记录的 ID 不应为 null");
            Student found = studentService.getById(s.getId());
            assertNotNull(found, "应能通过 ID 查到批量保存的记录");
        }
    }

    @Test
    @DisplayName("条件查询无匹配结果 - 返回空列表")
    void testQueryNoMatch() {
        studentService.save(buildStudent("2024098", "唯一学生"));

        QueryWrapper<Student> wrapper = new QueryWrapper<>();
        wrapper.eq("name", "不存在的人");
        List<Student> result = studentService.list(wrapper);

        assertNotNull(result);
        assertTrue(result.isEmpty(), "无匹配结果应返回空列表");
    }
}
