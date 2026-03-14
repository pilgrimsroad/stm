INSERT INTO settlement_realtime_view (yymm, type, customer_id, billing_date, qty, amount) VALUES
('202412', 'CUSTOMER', 'C001', '20241201', 12, 120000),
('202412', 'CUSTOMER', 'C002', '20241203', 8, 80000);

INSERT INTO settlement_monthly_snapshot (
    yymm, type, standard_amt, standard_delivery_amt,
    reference_table, readtypecd_mng, readtypecd_nor, code1, code2, created_by
) VALUES
('202411', 'CUSTOMER', 10000, 7500, 'table_customer', '000', '000', 'CUSTOMER', '', 'admin');

INSERT INTO settlement_cutoff_history (yymm, type, from_date, to_date, created_by) VALUES
('202411', 'CUSTOMER', '20241101', '20241130', 'admin');

INSERT INTO settlement_adjustment (
    yymm, type, customer_id, adjust_qty, adjust_amt, adjust_delivery, description, created_by
) VALUES
('202412', 'CUSTOMER', 'C001', 1, 10000, 7500, '초기 조정 데이터', 'admin');
