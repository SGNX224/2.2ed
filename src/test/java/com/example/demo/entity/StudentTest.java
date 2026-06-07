package com.example.demo.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Student 实体类参数校验测试
 */
@DisplayName("Student 实体校验测试")
class StudentTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private Student buildValidStudent() {
        Student student = new Student();
        student.setStudentNo("2024001");
        student.setName("张三");
        student.setAge(20);
        student.setGender("男");
        student.setMajor("计算机科学");
        student.setPhone("13800138000");
        student.setEmail("zhangsan@example.com");
        return student;
    }

    // ======================== Getter / Setter 测试 ========================

    @Test
    @DisplayName("测试 Getter 和 Setter 正确性")
    void testGetterAndSetter() {
        Student student = new Student();
        student.setId(1L);
        student.setStudentNo("2024001");
        student.setName("张三");
        student.setAge(20);
        student.setGender("男");
        student.setMajor("计算机科学");
        student.setPhone("13800138000");
        student.setEmail("zhangsan@example.com");

        assertEquals(1L, student.getId());
        assertEquals("2024001", student.getStudentNo());
        assertEquals("张三", student.getName());
        assertEquals(20, student.getAge());
        assertEquals("男", student.getGender());
        assertEquals("计算机科学", student.getMajor());
        assertEquals("13800138000", student.getPhone());
        assertEquals("zhangsan@example.com", student.getEmail());
    }

    // ======================== @NotBlank 校验测试 ========================

    @Test
    @DisplayName("学号为空时应校验失败")
    void testStudentNoBlank() {
        Student student = buildValidStudent();
        student.setStudentNo("");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")));
    }

    @Test
    @DisplayName("学号为 null 时应校验失败")
    void testStudentNoNull() {
        Student student = buildValidStudent();
        student.setStudentNo(null);

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")));
    }

    @Test
    @DisplayName("姓名为空时应校验失败")
    void testNameBlank() {
        Student student = buildValidStudent();
        student.setName("");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("姓名为 null 时应校验失败")
    void testNameNull() {
        Student student = buildValidStudent();
        student.setName(null);

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("name")));
    }

    // ======================== @Size 长度校验测试 ========================

    @Test
    @DisplayName("学号长度超过20时应校验失败")
    void testStudentNoTooLong() {
        Student student = buildValidStudent();
        student.setStudentNo("A".repeat(21));

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")));
    }

    @Test
    @DisplayName("学号长度刚好20时应校验通过")
    void testStudentNoMaxLength() {
        Student student = buildValidStudent();
        student.setStudentNo("A".repeat(20));

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")));
    }

    @Test
    @DisplayName("姓名长度超过50时应校验失败")
    void testNameTooLong() {
        Student student = buildValidStudent();
        student.setName("张".repeat(51));

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("姓名长度刚好50时应校验通过")
    void testNameMaxLength() {
        Student student = buildValidStudent();
        student.setName("张".repeat(50));

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("学号为纯空格时应校验失败（@NotBlank 拒绝空白字符）")
    void testStudentNoWhitespace() {
        Student student = buildValidStudent();
        student.setStudentNo("   ");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")));
    }

    @Test
    @DisplayName("姓名为纯空格时应校验失败（@NotBlank 拒绝空白字符）")
    void testNameWhitespace() {
        Student student = buildValidStudent();
        student.setName("   ");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("name")));
    }

    // ======================== @Email 邮箱校验测试 ========================

    @Test
    @DisplayName("邮箱格式不正确时应校验失败")
    void testEmailInvalid() {
        Student student = buildValidStudent();
        student.setEmail("not-an-email");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("邮箱格式正确时应校验通过")
    void testEmailValid() {
        Student student = buildValidStudent();
        student.setEmail("test@example.com");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("邮箱长度超过100时应校验失败")
    void testEmailTooLong() {
        Student student = buildValidStudent();
        student.setEmail("A".repeat(90) + "@example.com");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("邮箱为 null 时应校验通过（@Email 允许 null）")
    void testEmailNull() {
        Student student = buildValidStudent();
        student.setEmail(null);

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    }

    @Test
    @DisplayName("邮箱长度恰好100时应校验通过")
    void testEmailExactlyMaxLen() {
        Student student = buildValidStudent();
        // 精确构造总长 = 100 的合法邮箱：
        // Hibernate @Email local part 仅允许一个点号，格式: word.word
        // localpart: "a"*40 + "." + "b"*23 = 64（≤64，各段纯字母数字）
        // domain:    "@subdomain12345678901234.example.com" = 36（各 label ≤63）
        // 合计: 64 + 36 = 100 ✓
        String email = "a".repeat(40) + "." + "b".repeat(23) + "@subdomain12345678901234.example.com";
        assertEquals(100, email.length(), "构造的邮箱长度应恰好为100");
        student.setEmail(email);

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("email")),
                "邮箱格式合法且长度=100时不应有违规");
    }

    @Test
    @DisplayName("邮箱长度101时应校验失败（超出 @Size max=100）")
    void testEmailExceedsMaxLen() {
        Student student = buildValidStudent();
        // 在合法邮箱基础上多加一个字符，总长 = 101
        String email = "a".repeat(40) + "." + "b".repeat(23) + "@subdomain123456789012345.example.com";
        assertEquals(101, email.length(), "构造的邮箱长度应为101");
        student.setEmail(email);

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")),
                "邮箱长度101时应有 @Size 违规");
    }

    @Test
    @DisplayName("邮箱长度在范围内时应校验通过")
    void testEmailWithinMax() {
        Student student = buildValidStudent();
        // 使用真实格式的邮箱，总长度 30 字符
        student.setEmail("test.user2024@university.edu.cn");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().noneMatch(v ->
                v.getPropertyPath().toString().equals("email")),
                "邮箱格式和长度均合法时不应有违规");
    }

    @Test
    @DisplayName("缺少 @ 的邮箱应校验失败")
    void testEmailMissingAt() {
        Student student = buildValidStudent();
        student.setEmail("userexample.com");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")));
    }

    // ======================== 整体校验通过测试 ========================

    @Test
    @DisplayName("所有字段合法时应校验通过（无违规）")
    void testAllFieldsValid() {
        Student student = buildValidStudent();

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.isEmpty(), "合法学生对象不应有校验违规");
    }

    @Test
    @DisplayName("可选字段为 null 时仍应校验通过")
    void testOptionalFieldsNull() {
        Student student = new Student();
        student.setStudentNo("2024002");
        student.setName("李四");
        // age, gender, major, phone, email 全部留空

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.isEmpty(), "可选字段为 null 时不应有校验违规");
    }

    @Test
    @DisplayName("多个字段同时不合法时应产生多条违规")
    void testMultipleViolations() {
        Student student = new Student();
        student.setStudentNo("");   // 违反 @NotBlank
        student.setName(null);       // 违反 @NotBlank
        student.setEmail("bad");    // 违反 @Email

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        assertTrue(violations.size() >= 3, "至少应有3条校验违规");
    }

    @Test
    @DisplayName("校验违规消息应包含自定义提示文本")
    void testViolationMessages() {
        Student student = new Student();
        student.setStudentNo("");
        student.setName("");
        student.setEmail("bad");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);

        // 验证学号违规消息
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("studentNo")
                        && v.getMessage().contains("学号")));

        // 验证姓名违规消息
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("name")
                        && v.getMessage().contains("姓名")));

        // 验证邮箱违规消息
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("email")
                        && v.getMessage().contains("邮箱")));
    }

    @Test
    @DisplayName("所有字段均为空字符串时应产生多条违规")
    void testAllFieldsEmptyString() {
        Student student = new Student();
        student.setStudentNo("");
        student.setName("");
        student.setAge(null);
        student.setGender("");
        student.setMajor("");
        student.setPhone("");
        student.setEmail("");

        Set<ConstraintViolation<Student>> violations = validator.validate(student);
        // studentNo @NotBlank 违规、name @NotBlank 违规
        assertTrue(violations.size() >= 2, "至少应有2条违规（学号和姓名为空）");
    }
}
