-- =============================================================
-- H2 演示环境初始化数据（密码均为 123456 的 BCrypt 哈希）
-- 学生账号对应本组成员；含在途逾期与已归还逾期两类样例
-- =============================================================

INSERT INTO sys_user (id, username, password, real_name, phone, email, role, status) VALUES
(1, '2026316010068', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '易同学', '13800000001', 'yijunchen@stu.scmc.edu.cn', 'STUDENT', 1),
(2, '2026316010069', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '廖同学', '13800000002', 'liaoyuhao@stu.scmc.edu.cn', 'STUDENT', 1),
(3, '2026316010090', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '杨同学', '13800000003', 'yangyeer@stu.scmc.edu.cn', 'STUDENT', 1),
(4, '2026316010070', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '赵同学', '13800000004', 'zhao@stu.scmc.edu.cn', 'STUDENT', 1),
(5, '2026316010071', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '刘同学', '13800000005', 'liu@stu.scmc.edu.cn', 'STUDENT', 1),
(10, 'admin', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '管理员王老师', '13900000001', 'wanglaoshi@scmc.edu.cn', 'ADMIN', 1),
(11, 'admin2', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '管理员陈老师', '13900000002', 'chenlaoshi@scmc.edu.cn', 'ADMIN', 1),
(100, 'superadmin', '$2a$10$Vu83JINw8vyNYZfPSMosuOw0jUHY/O140WJyyQCLeFdNuFoIl2td2', '系统管理员', '13900000000', 'sysadmin@scmc.edu.cn', 'SUPER_ADMIN', 1);

INSERT INTO equipment_category (id, name, sort, remark) VALUES
(1, '示波器', 1, '电子测量设备'),
(2, '开发板', 2, '嵌入式与单片机实验'),
(3, '万用表', 3, '电工测量'),
(4, '摄像机', 4, '摄影摄像设备'),
(5, '电源', 5, '直流稳压电源');

INSERT INTO equipment (id, code, name, category_id, model, location, status, remark) VALUES
(1,  'EQ-0001', '数字示波器', 1, 'TDS2024', '实验室A-101', 0, NULL),
(2,  'EQ-0002', '数字示波器', 1, 'TDS2024', '实验室A-101', 1, NULL),
(3,  'EQ-0003', '数字示波器', 1, 'DS1054Z', '实验室A-101', 0, NULL),
(4,  'EQ-0004', '数字示波器', 1, 'DS1054Z', '实验室A-101', 0, NULL),
(5,  'EQ-0005', '数字示波器', 1, 'DS1054Z', '实验室A-102', 2, '通道2故障待修'),
(6,  'EQ-0006', '数字示波器', 1, 'TDS2024', '实验室A-102', 0, NULL),
(7,  'EQ-0007', 'STM32开发板', 2, 'STM32F407', '实验室B-201', 0, NULL),
(8,  'EQ-0008', 'STM32开发板', 2, 'STM32F407', '实验室B-201', 1, NULL),
(9,  'EQ-0009', 'STM32开发板', 2, 'STM32F103', '实验室B-201', 0, NULL),
(10, 'EQ-0010', 'STM32开发板', 2, 'STM32F103', '实验室B-201', 0, NULL),
(11, 'EQ-0011', '51单片机开发板', 2, 'STC89C52', '实验室B-202', 0, NULL),
(12, 'EQ-0012', '51单片机开发板', 2, 'STC89C52', '实验室B-202', 0, NULL),
(13, 'EQ-0013', '树莓派4B', 2, 'Raspberry Pi 4B', '实验室B-202', 0, NULL),
(14, 'EQ-0014', '树莓派4B', 2, 'Raspberry Pi 4B', '实验室B-202', 0, NULL),
(15, 'EQ-0015', '数字万用表', 3, 'Fluke 15B+', '实验室C-301', 0, NULL),
(16, 'EQ-0016', '数字万用表', 3, 'Fluke 15B+', '实验室C-301', 0, NULL),
(17, 'EQ-0017', '数字万用表', 3, 'Fluke 17B', '实验室C-301', 1, NULL),
(18, 'EQ-0018', '数字万用表', 3, 'UT61E', '实验室C-301', 0, NULL),
(19, 'EQ-0019', '数字万用表', 3, 'UT61E', '实验室C-301', 0, NULL),
(20, 'EQ-0020', '指针万用表', 3, 'MF47', '实验室C-302', 3, '已报废'),
(21, 'EQ-0021', '单反相机', 4, 'Canon EOS 90D', '设备库房D-01', 0, NULL),
(22, 'EQ-0022', '单反相机', 4, 'Canon EOS 90D', '设备库房D-01', 0, NULL),
(23, 'EQ-0023', '摄像机', 4, 'Sony HDR-CX405', '设备库房D-01', 0, NULL),
(24, 'EQ-0024', '摄像机', 4, 'Sony HDR-CX405', '设备库房D-01', 0, NULL),
(25, 'EQ-0025', '运动相机', 4, 'GoPro Hero 11', '设备库房D-01', 0, NULL),
(26, 'EQ-0026', '直流稳压电源', 5, 'GWINSTEK GPS-3303', '实验室A-101', 0, NULL),
(27, 'EQ-0027', '直流稳压电源', 5, 'GWINSTEK GPS-3303', '实验室A-101', 0, NULL),
(28, 'EQ-0028', '直流稳压电源', 5, 'Korad KA3005D', '实验室A-102', 1, NULL),
(29, 'EQ-0029', '直流稳压电源', 5, 'Korad KA3005D', '实验室A-102', 0, NULL),
(30, 'EQ-0030', '直流稳压电源', 5, 'Korad KA3005D', '实验室A-102', 0, NULL);

INSERT INTO borrow_apply (id, apply_no, user_id, reason, start_date, end_date, status, audit_user, audit_time, audit_remark) VALUES
(1, 'BX202611200001', 1, '课程实验：数字电路实验', '2026-11-21', '2026-11-23', 4, 10, '2026-11-20 10:00:00', '同意'),
(2, 'BX202611210001', 2, '毕业设计：嵌入式开发', '2026-11-22', '2026-12-01', 3, 10, '2026-11-21 09:30:00', '同意'),
(3, 'BX202611230001', 3, '电子竞赛备赛', '2026-11-24', '2026-11-25', 2, 11, '2026-11-23 14:20:00', '设备已被预约，请调整时间'),
(4, 'BX202611240001', 1, '课程实验：信号与系统', '2026-11-25', '2026-11-27', 0, NULL, NULL, NULL),
(5, 'BX202611240002', 4, '摄影课程作业', '2026-11-25', '2026-11-26', 1, 10, '2026-11-24 16:00:00', '同意'),
(6, 'BX202611180001', 5, '电路课程实验', '2026-11-19', '2026-11-20', 3, 10, '2026-11-18 11:00:00', '同意'),
(7, 'BX202611250003', 3, '课程实验：嵌入式系统', '2026-11-26', '2026-11-30', 4, 10, '2026-11-25 15:00:00', '同意');

INSERT INTO borrow_apply_item (apply_id, equipment_id, return_time) VALUES
(1, 1, '2026-11-23 17:00:00'),
(1, 15, '2026-11-23 17:00:00'),
(2, 8, NULL),
(2, 17, NULL),
(3, 3, NULL),
(4, 7, NULL),
(4, 11, NULL),
(5, 21, NULL),
(6, 28, NULL),
(7, 13, '2026-12-03 10:00:00');

INSERT INTO notice (id, title, content, publisher) VALUES
(1, '实验室设备借用须知', '1. 借用设备须提前在系统提交申请并经过审批；\n2. 请按时归还，逾期将影响后续借用资格；\n3. 设备如有损坏请及时报修。', '管理员王老师'),
(2, '期末实验周设备借用安排', '临近期末，实验设备借用需求增多，请同学们提前规划借用时间，避免集中排队。', '管理员王老师');
