SET NAMES utf8mb4;
USE DB_Hospital;

DELETE FROM patient_user WHERE p_id = 235011;
DELETE FROM doctor_user WHERE d_id = 235011;
DELETE FROM admin_user WHERE a_id = 235011;

INSERT INTO patient_user (p_id, p_password, p_name, p_gender, p_phone, p_card, p_email, p_state, p_birthday, p_age) 
VALUES (235011, 'e10adc3949ba59abbe56e057f20f883e', '赵一鸣', '男', '13800000000', '000000000000000000', 'test@test.com', 1, '1990-01-01', 30);

INSERT INTO doctor_user (d_id, d_password, d_name, d_gender, d_phone, d_card, d_email, d_post, d_introduction, d_section, d_state, d_price, d_people, d_star, d_avg_star) 
VALUES (235011, 'e10adc3949ba59abbe56e057f20f883e', '赵一鸣', '男', '13800000000', '000000000000000000', 'test@test.com', '主治医师', '全科医生', '内科', 1, 50.00, 0, 0, 0);

INSERT INTO admin_user (a_id, a_password, a_name, a_gender, a_card, a_phone, a_email) 
VALUES (235011, '123456', '赵一鸣', '男', '000000000000000000', '13800000000', 'test@test.com');
