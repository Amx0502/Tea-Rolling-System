INSERT INTO tea_category (name, description, features, representatives, liquor_color, taste) VALUES
('绿茶', '不发酵茶。鲜叶经杀青、揉捻、干燥等典型工艺制成。', '保持了茶叶鲜绿的色泽和较多的天然物质。', '西湖龙井、碧螺春、黄山毛峰、信阳毛尖、六安瓜片', '绿黄或黄绿色，清澈明亮', '清新爽口，滋味收敛性强'),
('白茶', '轻微发酵茶（发酵度约为5%-10%）。制作工艺自然，不炒不揉，多为萎凋和干燥两道工序。', '形态完整，满披白毫。', '白毫银针、白牡丹、贡眉、寿眉', '浅淡色或金黄色', '清香淡雅，滋味甘甜醇和'),
('黄茶', '轻发酵茶（发酵度约为10%-20%）。其独特之处在于“闷黄”工艺。', '使茶叶和茶汤呈现黄汤黄叶的特点。', '君山银针、蒙顶黄芽、霍山黄芽、平阳黄汤', '明显的黄色', '醇厚甘爽，略带熟果香'),
('乌龙茶', '半发酵茶（发酵度约为15%-70%）。制作工艺复杂，兼具绿茶的清香和红茶的醇厚。', '叶底常呈绿叶红镶边。', '水仙、肉桂、铁观音、大红袍、凤凰单丛、冻顶乌龙', '蜜绿或金黄色', '变化丰富，既有清香，也有浓郁的花果香，滋味醇厚回甘'),
('红茶', '全发酵茶。经过萎凋、揉捻、发酵、干燥等典型工艺。', '形成红汤红叶的特点。', '祁门工夫红茶、正山小种、金骏眉、滇红工夫', '红色、红亮或橙红色', '醇厚甘甜，带有麦芽糖香或焦糖香'),
('黑茶', '后发酵茶。原料相对粗老，堆积发酵（渥堆）是其关键工序。', '具有越陈越香的特点。', '普洱茶、安化黑茶、广西六堡茶、四川藏茶、湖北青砖茶', '红浓或深红色、琥珀色', '醇厚顺滑，有的有特殊的陈香或槟榔香');

INSERT INTO tea_variety (category_id, name, leaf_type, description) VALUES
(4, '水仙', '大叶种', '闽北乌龙代表品种，叶片较大，香气醇厚。'),
(4, '肉桂', '小叶种', '武夷岩茶代表品种，香气辛锐持久。'),
(2, '白毫银针', NULL, '白茶顶级品种，全芽制作。'),
(2, '白牡丹', NULL, '一芽一二叶制作。'),
(2, '寿眉', '老叶', '以叶片为主，老叶制作。'),
(6, '安化黑毛茶', NULL, '安化黑茶原料。'),
(6, '茯砖', NULL, '黑茶紧压茶类。'),
(6, '青砖', NULL, '湖北黑茶紧压茶类。');

INSERT INTO equipment (equipment_id, model, name, specification, status) VALUES
('EQ001', 'YX-6CRT-25B', '茶叶揉捻机-25型', '电压：220V，容量：≥5kg/次，功率：0.37KW', 'NORMAL'),
('EQ002', 'YX-6CRT-35B', '茶叶揉捻机-35型', '电压：380V，容量：≥14kg/次，功率：0.75KW', 'NORMAL'),
('EQ003', 'YX-6CRT-40B', '茶叶揉捻机-40型', '电压：380V，容量：≥20kg/次，功率：1.1KW', 'NORMAL'),
('EQ004', 'YX-6CRT-45B', '茶叶揉捻机-45型', '电压：380V，容量：≥25kg/次，功率：1.1KW', 'NORMAL'),
('EQ005', 'YX-6CRT-55B', '茶叶揉捻机-55型', '电压：380V，容量：≥50kg/次，功率：2.2KW', 'NORMAL'),
('EQ006', 'YX-6CRT-65B', '茶叶揉捻机-65型', '电压：380V，容量：≥80kg/次，功率：3KW', 'NORMAL'),
('EQ007', 'YX-6CRT-75B', '茶叶揉捻机-75型', '电压：380V，容量：≥150kg/次，功率：3KW', 'NORMAL');

INSERT INTO origin (origin_id, name, region, altitude, description) VALUES
('OR001', '福建安溪', '福建省泉州市安溪县', 800, '中国乌龙茶之乡，铁观音发源地。'),
('OR002', '福建武夷山', '福建省南平市武夷山市', 600, '武夷岩茶核心产区，世界文化与自然双重遗产地。'),
('OR003', '云南普洱', '云南省普洱市', 1200, '普洱茶核心产区，茶树资源丰富。'),
('OR004', '湖南安化', '湖南省益阳市安化县', 400, '安化黑茶核心产区，黑茶历史悠久。'),
('OR005', '浙江杭州', '浙江省杭州市西湖区', 150, '西湖龙井核心产区，中国名茶之首。');

-- 白茶（寿眉）工艺参数
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(2, 5, 1, 2, '普通', '老叶', 10, 65.00, '2024-06-01', 1, 9, '寿眉老叶轻揉');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉', 22, 25, 9, 50);

-- 黑茶工艺参数（嫩叶）
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(6, 6, 2, 4, '普通', '嫩叶', 15, 70.00, '2024-06-01', 2, 33, '黑茶嫩叶两段式');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻压', 35, 35, 8, 40),
(@param_id, 2, '重压', 30, 32, 25, 220);

-- 黑茶工艺参数（中老叶）
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(6, 6, 2, 4, '普通', '中老叶', 15, 68.00, '2024-06-01', 2, 38, '黑茶中老叶两段式');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻压', 38, 38, 8, 60),
(@param_id, 2, '重压', 32, 35, 30, 260);

-- 黑茶工艺参数（老叶）
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(6, 6, 2, 4, '普通', '老叶', 15, 65.00, '2024-06-01', 2, 43, '黑茶老叶两段式');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻压', 40, 40, 8, 80),
(@param_id, 2, '重压', 35, 38, 35, 300);

-- 水仙（大叶种）YX-6CRT-35B  Youth
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 1, 1, 2, '普通', '嫩叶', 12, 72.00, '2024-06-01', 5, 40, '水仙嫩叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 42, 42, 5, 0),
(@param_id, 2, '中压过渡', 40, 40, 10, 100),
(@param_id, 3, '重压成条', 35, 38, 20, 210),
(@param_id, 4, '中压松团', 40, 40, 3, 140),
(@param_id, 5, '松揉解块', 42, 42, 2, 0);

-- 水仙（大叶种）YX-6CRT-35B 中老叶
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 1, 1, 2, '普通', '中老叶', 12, 70.00, '2024-06-01', 5, 43, '水仙中老叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 43, 43, 5, 20),
(@param_id, 2, '中压过渡', 40, 40, 10, 100),
(@param_id, 3, '重压成条', 38, 40, 23, 210),
(@param_id, 4, '中压松团', 40, 40, 3, 140),
(@param_id, 5, '松揉解块', 43, 43, 2, 0);

-- 水仙（大叶种）YX-6CRT-35B 老叶
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 1, 1, 2, '普通', '老叶', 12, 68.00, '2024-06-01', 5, 45, '水仙老叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 43, 43, 5, 40),
(@param_id, 2, '中压过渡', 40, 40, 10, 100),
(@param_id, 3, '重压成条', 38, 40, 25, 240),
(@param_id, 4, '中压松团', 40, 40, 3, 140),
(@param_id, 5, '松揉解块', 43, 43, 2, 0);

-- 肉桂（小叶种）YX-6CRT-35B  Youth
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 2, 1, 2, '普通', '嫩叶', 10, 72.00, '2024-06-01', 5, 35, '肉桂嫩叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 40, 40, 4, 0),
(@param_id, 2, '中压过渡', 35, 35, 10, 100),
(@param_id, 3, '重压成条', 28, 30, 16, 190),
(@param_id, 4, '中压松团', 35, 35, 3, 100),
(@param_id, 5, '松揉解块', 40, 40, 2, 0);

-- 肉桂（小叶种）YX-6CRT-35B 中老叶
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 2, 1, 2, '普通', '中老叶', 10, 70.00, '2024-06-01', 5, 38, '肉桂中老叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 40, 40, 5, 0),
(@param_id, 2, '中压过渡', 36, 36, 10, 100),
(@param_id, 3, '重压成条', 33, 38, 18, 210),
(@param_id, 4, '中压松团', 36, 36, 3, 100),
(@param_id, 5, '松揉解块', 40, 40, 2, 0);

-- 肉桂（小叶种）YX-6CRT-35B 老叶
INSERT INTO process_parameter (category_id, variety_id, equipment_id, origin_id, tea_grade, leaf_age, tea_weight, moisture_content, process_date, stage_count, total_duration, remark) VALUES
(4, 2, 1, 2, '普通', '老叶', 10, 68.00, '2024-06-01', 5, 40, '肉桂老叶标准工艺');
SET @param_id = LAST_INSERT_ID();
INSERT INTO process_stage (parameter_id, stage_no, stage_name, speed_min, speed_max, duration, pressure) VALUES
(@param_id, 1, '轻揉起形', 42, 42, 5, 0),
(@param_id, 2, '中压过渡', 38, 38, 10, 100),
(@param_id, 3, '重压成条', 33, 38, 20, 220),
(@param_id, 4, '中压松团', 38, 38, 3, 100),
(@param_id, 5, '松揉解块', 42, 42, 2, 0);

-- 默认账户初始化（密码使用BCrypt加密，明文分别为 admin / user1）
INSERT INTO users (username, password, real_name, role, status) VALUES
('admin', '$2a$10$n7OeiuLJFx4WJjdMT7TM/eRqwmDnnFMLOoYpOLktL5S/QcX1ViMfy', '管理员', 'ADMIN', 1),
('user1', '$2a$10$1dpWuoKCcbtIUOfdLEO.8.RXtUeV8Kk7ncH4ooYKQiKcVfSxezKke', '操作员1', 'USER', 1);
