use artmanagementdb;

-- Insert sample DRAWING[cite: 8]
INSERT INTO art (
    art_id, art_type, price, year_created, title, description, author_name, available, style, technique, category
) VALUES (
    'ART0000001', 'DRAWING', 150.00, 2021, 'Charcoal Dreams', 'A dark sketch', 'John Doe', false,'Abstract', 'Charcoal', 'Portrait'
);

-- Insert sample PAINTING[cite: 9]
INSERT INTO art (
    art_id, art_type, price, year_created, title, description, author_name, available, height_inches, width_inches, style, technique, category
) VALUES (
    'ART0000002', 'PAINTING', 1200.00, 2023, 'Sunset Boulevard', 'Oil on canvas', 'Jane Smith', false, 24.0, 36.0, 'Impressionism', 'Oil', 'Landscape'
);

-- Insert sample PRINT[cite: 10]
INSERT INTO art (
    art_id, art_type, price, year_created, title, description, author_name, available, open_edition_type, category
) VALUES (
    'ART0000003', 'PRINT', 75.00, 2022, 'City Skyline', 'Limited print', 'Bob Ross', true, 'Canvas', 'Landscape'
);

-- Insert sample SCULPTURE[cite: 11]
INSERT INTO art (
    art_id, art_type, price, year_created, title, description, author_name, available, material, weight_ounces
) VALUES (
    'ART0000004', 'SCULPTURE', 3000.00, 2019, 'The Thinker Replica', 'Bronze cast', 'Alice Johnson', true, 'Metal', 150.5
);

-- Insert sample Transaction[cite: 7, 12]
INSERT INTO transaction (
    transaction_id, first_name, last_name, mailing_address, phone_number, email, transaction_date, transaction_price
) VALUES (
    'TXN-9991', 'Michael', 'Scott', '1725 Slough Avenue', '555-0199', 'mscott@email.com', '2023-10-15', 1350.00
);

-- Associate the transaction with art pieces using the join table[cite: 12]
INSERT INTO transaction_arts (transaction_id, art_id) VALUES 
(1, 1),
(1, 2);