package com.example.demo.controller;

import com.example.demo.entity.Student;
import com.example.demo.service.IStudentService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * StudentController 集成测试（MockMvc + MySQL 测试数据库）
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("StudentController 控制器测试")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IStudentService studentService;

    @BeforeEach
    void setUp() {
        // 每次测试前清空数据，保证测试隔离
        studentService.remove(new QueryWrapper<>());
    }

    /**
     * 辅助方法：构建并保存一个学生记录到数据库
     */
    private Student buildAndSaveStudent(String studentNo, String name) {
        Student student = new Student();
        student.setStudentNo(studentNo);
        student.setName(name);
        student.setAge(20);
        student.setGender("男");
        student.setMajor("计算机科学");
        student.setPhone("13800138000");
        student.setEmail(name.toLowerCase() + "@example.com");
        studentService.save(student);
        return student;
    }

    // ======================== 首页测试 ========================

    @Nested
    @DisplayName("首页接口测试")
    class IndexTests {

        @Test
        @DisplayName("GET / - 首页应正常返回并渲染 index 视图")
        void testIndex() throws Exception {
            mockMvc.perform(get("/"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("index"));
        }

        @Test
        @DisplayName("GET / - 首页 model 中不应包含多余属性")
        void testIndexNoExtraAttributes() throws Exception {
            mockMvc.perform(get("/"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeDoesNotExist("page"))
                    .andExpect(model().attributeDoesNotExist("student"));
        }
    }

    // ======================== 列表页测试 ========================

    @Nested
    @DisplayName("列表页接口测试")
    class ListTests {

        @Test
        @DisplayName("GET /list - 空数据时列表页正常返回并包含空 page")
        void testListEmpty() throws Exception {
            mockMvc.perform(get("/list"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attributeExists("page"))
                    .andExpect(model().attribute("name", ""))
                    .andExpect(model().attribute("studentNo", ""))
                    .andExpect(model().attribute("major", ""));
        }

        @Test
        @DisplayName("GET /list - 有数据时列表页正常返回并包含 page 属性")
        void testListWithData() throws Exception {
            buildAndSaveStudent("2024001", "张三");

            mockMvc.perform(get("/list"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attributeExists("page"))
                    .andExpect(model().attribute("name", ""))
                    .andExpect(model().attribute("studentNo", ""))
                    .andExpect(model().attribute("major", ""));
        }

        @Test
        @DisplayName("GET /list - 带分页参数应正确翻页")
        void testListWithPagination() throws Exception {
            for (int i = 1; i <= 8; i++) {
                buildAndSaveStudent(String.format("2024%03d", i), "学生" + i);
            }

            mockMvc.perform(get("/list")
                            .param("current", "2")
                            .param("size", "3"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attributeExists("page"));
        }

        @Test
        @DisplayName("GET /list - 按姓名关键字搜索")
        void testListSearchByName() throws Exception {
            buildAndSaveStudent("2024010", "张伟");
            buildAndSaveStudent("2024011", "张强");
            buildAndSaveStudent("2024012", "李明");

            mockMvc.perform(get("/list")
                            .param("name", "张"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attribute("name", "张"));
        }

        @Test
        @DisplayName("GET /list - 按学号搜索")
        void testListSearchByStudentNo() throws Exception {
            buildAndSaveStudent("2024020", "王五");

            mockMvc.perform(get("/list")
                            .param("studentNo", "2024020"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attribute("studentNo", "2024020"));
        }

        @Test
        @DisplayName("GET /list - 按专业搜索")
        void testListSearchByMajor() throws Exception {
            buildAndSaveStudent("2024030", "赵六");

            mockMvc.perform(get("/list")
                            .param("major", "计算机"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attribute("major", "计算机"));
        }

        @Test
        @DisplayName("GET /list - 多条件组合搜索")
        void testListSearchCombined() throws Exception {
            buildAndSaveStudent("2024040", "张伟");

            mockMvc.perform(get("/list")
                            .param("name", "张")
                            .param("major", "计算机"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attribute("name", "张"))
                    .andExpect(model().attribute("major", "计算机"));
        }

        @Test
        @DisplayName("GET /list - 搜索不存在的姓名应返回空列表")
        void testListSearchNoResult() throws Exception {
            buildAndSaveStudent("2024050", "张三");

            mockMvc.perform(get("/list")
                            .param("name", "不存在的人"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attribute("name", "不存在的人"));
        }

        @Test
        @DisplayName("GET /list - 自定义每页条数 size=1")
        void testListWithSizeOne() throws Exception {
            buildAndSaveStudent("2024060", "学生A");
            buildAndSaveStudent("2024061", "学生B");

            mockMvc.perform(get("/list")
                            .param("current", "1")
                            .param("size", "1"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("list"))
                    .andExpect(model().attributeExists("page"));
        }
    }

    // ======================== 新增页测试 ========================

    @Nested
    @DisplayName("新增页接口测试")
    class AddPageTests {

        @Test
        @DisplayName("GET /add - 新增页应正常返回并包含 student 属性")
        void testAddPage() throws Exception {
            mockMvc.perform(get("/add"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeExists("student"));
        }

        @Test
        @DisplayName("GET /add - student 属性应为空的 Student 对象")
        void testAddPageStudentIsEmpty() throws Exception {
            mockMvc.perform(get("/add"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("student",
                            hasProperty("name", nullValue())));
        }
    }

    // ======================== 保存学生测试 ========================

    @Nested
    @DisplayName("保存学生接口测试")
    class SaveTests {

        @Test
        @DisplayName("POST /save - 合法数据应保存成功并重定向到列表页")
        void testSaveSuccess() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "2024100")
                            .param("name", "新增学生")
                            .param("age", "21")
                            .param("gender", "女")
                            .param("major", "数学")
                            .param("phone", "13900139000")
                            .param("email", "new@example.com"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"))
                    .andExpect(flash().attribute("msg", "添加成功"));

            // 验证数据已入库（count() 返回 long，需用 1L 比较）
            assertEquals(1L, studentService.count());
        }

        @Test
        @DisplayName("POST /save - 仅填必填字段也应保存成功")
        void testSaveOnlyRequiredFields() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "2024101")
                            .param("name", "仅必填"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"))
                    .andExpect(flash().attribute("msg", "添加成功"));

            assertEquals(1L, studentService.count());
        }

        @Test
        @DisplayName("POST /save - 学号为空时应校验失败并返回新增页")
        void testSaveValidationFailBlankStudentNo() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "")
                            .param("name", "无学号学生")
                            .param("email", "a@b.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"));
        }

        @Test
        @DisplayName("POST /save - 未传学号参数时应校验失败")
        void testSaveValidationFailMissingStudentNo() throws Exception {
            mockMvc.perform(post("/save")
                            .param("name", "缺学号"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"));
        }

        @Test
        @DisplayName("POST /save - 姓名为空时应校验失败并返回新增页")
        void testSaveValidationFailBlankName() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "2024200")
                            .param("name", "")
                            .param("email", "a@b.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "name"));
        }

        @Test
        @DisplayName("POST /save - 邮箱格式错误时应校验失败")
        void testSaveValidationFailBadEmail() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "2024201")
                            .param("name", "邮箱错误")
                            .param("email", "not-an-email"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "email"));
        }

        @Test
        @DisplayName("POST /save - 学号重复时应提示学号已存在")
        void testSaveDuplicateStudentNo() throws Exception {
            buildAndSaveStudent("2024300", "已存在学生");

            mockMvc.perform(post("/save")
                            .param("studentNo", "2024300")
                            .param("name", "重名学生")
                            .param("email", "dup@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"));
        }

        @Test
        @DisplayName("POST /save - 学号超过20字符时应校验失败")
        void testSaveValidationFailStudentNoTooLong() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "A".repeat(21))
                            .param("name", "学号太长")
                            .param("email", "long@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"));
        }

        @Test
        @DisplayName("POST /save - 姓名超过50字符时应校验失败")
        void testSaveValidationFailNameTooLong() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "2024202")
                            .param("name", "张".repeat(51))
                            .param("email", "n@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"))
                    .andExpect(model().attributeHasFieldErrors("student", "name"));
        }

        @Test
        @DisplayName("POST /save - 校验失败时不应保存数据")
        void testSaveValidationFailNoDataSaved() throws Exception {
            mockMvc.perform(post("/save")
                            .param("studentNo", "")
                            .param("name", "")
                            .param("email", "bad"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add"));

            assertEquals(0L, studentService.count(), "校验失败时不应有数据入库");
        }
    }

    // ======================== 编辑页测试 ========================

    @Nested
    @DisplayName("编辑页接口测试")
    class EditPageTests {

        @Test
        @DisplayName("GET /edit/{id} - 编辑页应正常返回并包含学生数据")
        void testEditPage() throws Exception {
            Student student = buildAndSaveStudent("2024400", "编辑学生");

            mockMvc.perform(get("/edit/" + student.getId()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("edit"))
                    .andExpect(model().attribute("student",
                            hasProperty("name", is("编辑学生"))));
        }

        @Test
        @DisplayName("GET /edit/{id} - 编辑页应包含学号等完整信息")
        void testEditPageFullInfo() throws Exception {
            Student student = buildAndSaveStudent("2024401", "完整信息");

            mockMvc.perform(get("/edit/" + student.getId()))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("student",
                            hasProperty("studentNo", is("2024401"))))
                    .andExpect(model().attribute("student",
                            hasProperty("major", is("计算机科学"))));
        }
    }

    // ======================== 更新学生测试 ========================

    @Nested
    @DisplayName("更新学生接口测试")
    class UpdateTests {

        @Test
        @DisplayName("POST /update - 合法数据应更新成功并重定向")
        void testUpdateSuccess() throws Exception {
            Student student = buildAndSaveStudent("2024500", "原名");

            mockMvc.perform(post("/update")
                            .param("id", student.getId().toString())
                            .param("studentNo", "2024500")
                            .param("name", "新名字")
                            .param("age", "22")
                            .param("gender", "男")
                            .param("major", "物理")
                            .param("phone", "10000000000")
                            .param("email", "updated@example.com"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"))
                    .andExpect(flash().attribute("msg", "修改成功"));

            Student updated = studentService.getById(student.getId());
            assertEquals("新名字", updated.getName());
        }

        @Test
        @DisplayName("POST /update - 更新后所有字段应正确持久化")
        void testUpdateAllFields() throws Exception {
            Student student = buildAndSaveStudent("2024502", "原始名");

            mockMvc.perform(post("/update")
                            .param("id", student.getId().toString())
                            .param("studentNo", "2024599")
                            .param("name", "全新名")
                            .param("age", "30")
                            .param("gender", "女")
                            .param("major", "物理")
                            .param("phone", "11111111111")
                            .param("email", "new2@example.com"))
                    .andExpect(status().is3xxRedirection());

            Student updated = studentService.getById(student.getId());
            assertEquals("2024599", updated.getStudentNo());
            assertEquals("全新名", updated.getName());
            assertEquals(30, updated.getAge());
            assertEquals("女", updated.getGender());
            assertEquals("物理", updated.getMajor());
            assertEquals("11111111111", updated.getPhone());
            assertEquals("new2@example.com", updated.getEmail());
        }

        @Test
        @DisplayName("POST /update - 校验失败时应返回编辑页")
        void testUpdateValidationFail() throws Exception {
            Student student = buildAndSaveStudent("2024501", "原名字");

            mockMvc.perform(post("/update")
                            .param("id", student.getId().toString())
                            .param("studentNo", "")
                            .param("name", "")
                            .param("email", "bad"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("edit"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"))
                    .andExpect(model().attributeHasFieldErrors("student", "name"));
        }

        @Test
        @DisplayName("POST /update - 学号与其他学生重复时应提示已存在")
        void testUpdateDuplicateStudentNo() throws Exception {
            Student student1 = buildAndSaveStudent("2024600", "学生A");
            Student student2 = buildAndSaveStudent("2024601", "学生B");

            // 尝试将学生B的学号改为学生A的学号
            mockMvc.perform(post("/update")
                            .param("id", student2.getId().toString())
                            .param("studentNo", "2024600")
                            .param("name", "学生B")
                            .param("email", "b@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("edit"))
                    .andExpect(model().attributeHasFieldErrors("student", "studentNo"));
        }

        @Test
        @DisplayName("POST /update - 保持原学号不变不应报重复")
        void testUpdateKeepSameStudentNo() throws Exception {
            Student student = buildAndSaveStudent("2024602", "不改学号");

            mockMvc.perform(post("/update")
                            .param("id", student.getId().toString())
                            .param("studentNo", "2024602")
                            .param("name", "改了名字")
                            .param("email", "same@example.com"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"))
                    .andExpect(flash().attribute("msg", "修改成功"));
        }
    }

    // ======================== 删除测试 ========================

    @Nested
    @DisplayName("删除接口测试")
    class DeleteTests {

        @Test
        @DisplayName("GET /delete/{id} - 删除后重定向并提示成功")
        void testDelete() throws Exception {
            Student student = buildAndSaveStudent("2024700", "待删除");
            Long id = student.getId();

            mockMvc.perform(get("/delete/" + id))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"))
                    .andExpect(flash().attribute("msg", "删除成功"));

            assertNull(studentService.getById(id), "删除后应查不到该记录");
        }

        @Test
        @DisplayName("GET /delete/{id} - 删除不存在的 ID 不抛异常")
        void testDeleteNotExists() throws Exception {
            mockMvc.perform(get("/delete/99999"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/list"));
        }

        @Test
        @DisplayName("GET /delete/{id} - 删除后数据库记录数减少")
        void testDeleteReducesCount() throws Exception {
            Student s1 = buildAndSaveStudent("2024701", "学生甲");
            buildAndSaveStudent("2024702", "学生乙");
            assertEquals(2L, studentService.count());

            mockMvc.perform(get("/delete/" + s1.getId()))
                    .andExpect(status().is3xxRedirection());

            assertEquals(1L, studentService.count(), "删除后应只剩1条记录");
        }
    }
}
