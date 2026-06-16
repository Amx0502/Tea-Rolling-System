CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20) DEFAULT 'USER',
    status TINYINT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tea_category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    description TEXT,
    features TEXT,
    representatives TEXT,
    liquor_color VARCHAR(100),
    taste VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tea_variety (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    leaf_type VARCHAR(20),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES tea_category(id)
);

CREATE TABLE IF NOT EXISTS equipment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    equipment_id VARCHAR(50) NOT NULL UNIQUE,
    model VARCHAR(100) NOT NULL,
    name VARCHAR(100) NOT NULL,
    specification VARCHAR(200),
    status VARCHAR(20) DEFAULT 'NORMAL',
    purchase_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS origin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    origin_id VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    region VARCHAR(100),
    altitude INT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS process_parameter (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    variety_id INT,
    equipment_id INT,
    origin_id INT,
    tea_grade VARCHAR(20),
    leaf_age VARCHAR(20),
    tea_weight INT,
    moisture_content DECIMAL(5,2),
    process_date DATE,
    stage_count INT DEFAULT 1,
    total_duration INT,
    remark TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES tea_category(id),
    FOREIGN KEY (variety_id) REFERENCES tea_variety(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    FOREIGN KEY (origin_id) REFERENCES origin(id)
);

CREATE TABLE IF NOT EXISTS process_stage (
    id INT AUTO_INCREMENT PRIMARY KEY,
    parameter_id INT NOT NULL,
    stage_no INT NOT NULL,
    stage_name VARCHAR(50) NOT NULL,
    speed_min INT,
    speed_max INT,
    duration INT,
    pressure INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parameter_id) REFERENCES process_parameter(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS process_record (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    variety_id INT,
    equipment_id INT,
    origin_id INT,
    tea_grade VARCHAR(20),
    leaf_age VARCHAR(20),
    tea_weight INT,
    moisture_content DECIMAL(5,2),
    process_date DATE,
    operator VARCHAR(50),
    actual_stages TEXT,
    remark TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES tea_category(id),
    FOREIGN KEY (variety_id) REFERENCES tea_variety(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    FOREIGN KEY (origin_id) REFERENCES origin(id)
);
