-- Reference Master Seed Data (Strictly Locked Against Real Liquor Commerce by Default)

INSERT INTO states (state_name, state_code, is_active) VALUES
    ('Maharashtra', 'MH', TRUE),
    ('Karnataka', 'KA', TRUE);

INSERT INTO districts (state_id, district_name, is_active)
SELECT state_id, 'Mumbai City', TRUE FROM states WHERE state_code = 'MH';

INSERT INTO districts (state_id, district_name, is_active)
SELECT state_id, 'Bengaluru Urban', TRUE FROM states WHERE state_code = 'KA';

INSERT INTO service_areas (district_id, pincode, area_name, service_status)
SELECT d.district_id, '400001', 'Fort / Colaba (Simulation Zone)', 'SIMULATION_ONLY'
FROM districts d
JOIN states s ON s.state_id = d.state_id
WHERE s.state_code = 'MH' AND d.district_name = 'Mumbai City';

INSERT INTO service_areas (district_id, pincode, area_name, service_status)
SELECT d.district_id, '560001', 'MG Road / Central (Simulation Zone)', 'SIMULATION_ONLY'
FROM districts d
JOIN states s ON s.state_id = d.state_id
WHERE s.state_code = 'KA' AND d.district_name = 'Bengaluru Urban';

-- Real-world commerce remains disabled (FALSE) until legally verified
INSERT INTO state_service_rules (
    state_id, district_id, real_commerce_permitted, home_delivery_permitted,
    multi_shop_delivery_permitted, permit_required, legal_authority_ref, verification_status
)
SELECT s.state_id, d.district_id, FALSE, FALSE, FALSE, TRUE,
       'PENDING_EXCISE_APPROVAL - SIMULATION_ONLY', 'PENDING'
FROM states s
JOIN districts d ON d.state_id = s.state_id;

INSERT INTO categories (category_name, description, min_age_override, is_active) VALUES
    ('Whisky', 'Single malt, blended scotch, and Indian whisky', 25, TRUE),
    ('Beer', 'Lager, craft IPA, and wheat beer', 21, TRUE),
    ('Wine', 'Red, white, rose, and sparkling wines', 21, TRUE),
    ('Vodka', 'Classic and flavored distilled vodka', 25, TRUE),
    ('Rum', 'Dark, spiced, and white rum', 25, TRUE);
