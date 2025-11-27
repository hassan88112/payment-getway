-- Insert sample countries
INSERT INTO country (name, iso_code, gateway) VALUES
('United States', 'US', 'STRIPE'),
('United Kingdom', 'GB', 'STRIPE'),
('Canada', 'CA', 'STRIPE'),
('Egypt', 'EG', 'PAYMOB'),
('Germany', 'DE', 'STRIPE'),
('France', 'FR', 'STRIPE'),
('Australia', 'AU', 'STRIPE');

-- Insert sample products
INSERT INTO products (name, base_price, description) VALUES
('Premium Subscription - Monthly', 9.99, 'Monthly subscription to our premium service with unlimited access'),
('Premium Subscription - Yearly', 99.99, 'Yearly subscription to our premium service with 2 months free'),
('Pro Plan - Monthly', 29.99, 'Professional plan with advanced features and priority support'),
('Enterprise Plan - Monthly', 99.99, 'Enterprise plan with dedicated support and custom integrations'),
('Basic Plan - Monthly', 4.99, 'Basic plan with essential features');

-- Insert country-specific pricing for Egypt (Paymob - EGP)
INSERT INTO product_prices (product_id, country_id, currency, price) VALUES
(1, 4, 'EGP', 250.00),  -- Premium Monthly
(2, 4, 'EGP', 2400.00), -- Premium Yearly
(3, 4, 'EGP', 750.00),  -- Pro Monthly
(4, 4, 'EGP', 2500.00), -- Enterprise Monthly
(5, 4, 'EGP', 125.00);  -- Basic Monthly

-- Insert sample users
INSERT INTO users (name, email, country_id) VALUES
('John Doe', 'john.doe@example.com', 1),    -- US user
('Jane Smith', 'jane.smith@example.com', 2), -- UK user
('Ahmed Hassan', 'ahmed.hassan@example.com', 4), -- Egypt user
('Emily Johnson', 'emily.johnson@example.com', 3), -- Canada user
('Mohamed Ali', 'mohamed.ali@example.com', 4); -- Egypt user
