SET NAMES utf8mb4;
USE DB_Hospital;

-- Delete if exist
DELETE FROM patient_user WHERE p_id IN (234991, 235006, 232729);
DELETE FROM doctor_user WHERE d_id IN (234991, 235006, 232729);
DELETE FROM admin_user WHERE a_id IN (234991, 235006, 232729);

-- 1. 账号id234991，姓名陈艺涵，身份只有医生和患者
INSERT INTO doctor_user (d_id, d_password, d_name, d_gender, d_phone, d_card, d_email, d_post, d_introduction, d_section, d_state, d_price, d_people, d_star, d_avg_star) 
VALUES (234991, 'e10adc3949ba59abbe56e057f20f883e', '陈艺涵', '女', '13800000001', '000000000000000001', 'test1@test.com', '主治医师', '全科医生', '内科', 1, 50.00, 0, 0, 0);

INSERT INTO patient_user (p_id, p_password, p_name, p_gender, p_phone, p_card, p_email, p_state, p_birthday, p_age) 
VALUES (234991, 'e10adc3949ba59abbe56e057f20f883e', '陈艺涵', '女', '13800000001', '000000000000000001', 'test1@test.com', 1, '1990-01-01', 30);


-- 2. 账号id235006，姓名闫宇宏，身份只有医生和管理员
INSERT INTO doctor_user (d_id, d_password, d_name, d_gender, d_phone, d_card, d_email, d_post, d_introduction, d_section, d_state, d_price, d_people, d_star, d_avg_star) 
VALUES (235006, 'e10adc3949ba59abbe56e057f20f883e', '闫宇宏', '男', '13800000002', '000000000000000002', 'test2@test.com', '主治医师', '全科医生', '内科', 1, 50.00, 0, 0, 0);

INSERT INTO admin_user (a_id, a_password, a_name, a_gender, a_card, a_phone, a_email) 
VALUES (235006, '123456', '闫宇宏', '男', '000000000000000002', '13800000002', 'test2@test.com');


-- 3. 账号id232729，姓名于佳旋，身份只有患者和管理员
INSERT INTO patient_user (p_id, p_password, p_name, p_gender, p_phone, p_card, p_email, p_state, p_birthday, p_age) 
VALUES (232729, 'e10adc3949ba59abbe56e057f20f883e', '于佳旋', '女', '13800000003', '000000000000000003', 'test3@test.com', 1, '1990-01-01', 30);

INSERT INTO admin_user (a_id, a_password, a_name, a_gender, a_card, a_phone, a_email) 
VALUES (232729, '123456', '于佳旋', '女', '000000000000000003', '13800000003', 'test3@test.com');
