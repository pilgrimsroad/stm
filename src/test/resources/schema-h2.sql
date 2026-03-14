DROP TABLE IF EXISTS settlement_realtime_view;
DROP TABLE IF EXISTS settlement_monthly_snapshot;
DROP TABLE IF EXISTS settlement_cutoff_history;
DROP TABLE IF EXISTS settlement_adjustment;

CREATE TABLE settlement_realtime_view (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    yymm VARCHAR(6) NOT NULL,
    type VARCHAR(20) NOT NULL,
    customer_id VARCHAR(20) NOT NULL,
    billing_date VARCHAR(8) NOT NULL,
    qty INT NOT NULL,
    amount INT NOT NULL
);

CREATE TABLE settlement_monthly_snapshot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    yymm VARCHAR(6) NOT NULL,
    type VARCHAR(20) NOT NULL,
    standard_amt INT NOT NULL,
    standard_delivery_amt INT NOT NULL,
    reference_table VARCHAR(100),
    readtypecd_mng VARCHAR(10),
    readtypecd_nor VARCHAR(10),
    code1 VARCHAR(10),
    code2 VARCHAR(10),
    created_by VARCHAR(50)
);

CREATE TABLE settlement_cutoff_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    yymm VARCHAR(6) NOT NULL,
    type VARCHAR(20) NOT NULL,
    from_date VARCHAR(8),
    to_date VARCHAR(8),
    created_by VARCHAR(50)
);

CREATE TABLE settlement_adjustment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    yymm VARCHAR(6) NOT NULL,
    type VARCHAR(20) NOT NULL,
    customer_id VARCHAR(20) NOT NULL,
    adjust_qty INT,
    adjust_amt INT,
    adjust_delivery INT,
    description VARCHAR(500),
    created_by VARCHAR(50)
);
