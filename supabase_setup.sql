-- ═══════════════════════════════════════════════════════════════
-- ARLiving / Aishwarya Residences — Supabase Table Setup
-- Run this ENTIRE script in Supabase SQL Editor (one go)
-- ═══════════════════════════════════════════════════════════════

-- 1. USERS TABLE (resident profiles)
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email TEXT UNIQUE NOT NULL,
    full_name TEXT NOT NULL DEFAULT '',
    phone TEXT DEFAULT '',
    room_number TEXT DEFAULT '',
    room_type TEXT DEFAULT 'Triple Sharing',
    gender TEXT DEFAULT '',
    date_of_birth TEXT DEFAULT '',
    notifications_enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- 2. PAYMENTS TABLE (rent payment records)
CREATE TABLE IF NOT EXISTS payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    amount NUMERIC(10,2) NOT NULL DEFAULT 0,
    month TEXT NOT NULL DEFAULT '',
    year INTEGER NOT NULL DEFAULT 2026,
    payment_date DATE DEFAULT CURRENT_DATE,
    payment_method TEXT DEFAULT '',
    status TEXT DEFAULT 'pending',
    transaction_ref TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. COMPLAINTS TABLE
CREATE TABLE IF NOT EXISTS complaints (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    title TEXT NOT NULL DEFAULT '',
    description TEXT DEFAULT '',
    category TEXT DEFAULT 'Other',
    status TEXT DEFAULT 'open',
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- 4. MENUS TABLE (weekly meal schedule)
CREATE TABLE IF NOT EXISTS menus (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    day_of_week TEXT NOT NULL,
    breakfast TEXT DEFAULT '',
    lunch TEXT DEFAULT '',
    snacks TEXT DEFAULT '',
    dinner TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT now(),
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- 5. SUGGESTIONS TABLE (residents suggest menu/facility changes)
CREATE TABLE IF NOT EXISTS suggestions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    suggestion TEXT NOT NULL DEFAULT '',
    category TEXT DEFAULT 'Other',
    status TEXT DEFAULT 'pending',
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 6. ANNOUNCEMENTS TABLE (PG-wide notices)
CREATE TABLE IF NOT EXISTS announcements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title TEXT NOT NULL DEFAULT '',
    message TEXT DEFAULT '',
    is_active BOOLEAN DEFAULT true,
    priority TEXT DEFAULT 'normal',
    created_at TIMESTAMPTZ DEFAULT now()
);

-- 7. MEAL_POLLS TABLE ("Zero Waste" Dining)
CREATE TABLE IF NOT EXISTS meal_polls (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    poll_date DATE NOT NULL DEFAULT CURRENT_DATE,
    meal_type TEXT NOT NULL, -- e.g., 'Lunch', 'Dinner'
    will_dine BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ DEFAULT now(),
    UNIQUE(user_id, poll_date, meal_type)
);

-- 8. GATE_PASSES TABLE (Autonomous Security)
CREATE TABLE IF NOT EXISTS gate_passes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    pass_type TEXT DEFAULT 'Standard', -- 'Standard', 'Late Entry', 'Visitor'
    pass_status TEXT DEFAULT 'Active', -- 'Active', 'Used', 'Expired', 'Pending Approval'
    qr_data TEXT NOT NULL,
    valid_until TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT now()
);


-- ═══════════════════════════════════════════════════════════════
-- ROW LEVEL SECURITY (RLS) — Enable on all tables
-- ═══════════════════════════════════════════════════════════════

ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE payments ENABLE ROW LEVEL SECURITY;
ALTER TABLE complaints ENABLE ROW LEVEL SECURITY;
ALTER TABLE menus ENABLE ROW LEVEL SECURITY;
ALTER TABLE suggestions ENABLE ROW LEVEL SECURITY;
ALTER TABLE announcements ENABLE ROW LEVEL SECURITY;

-- Users: can read/update own profile
CREATE POLICY "Users can view own profile" ON users FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Users can update own profile" ON users FOR UPDATE USING (auth.uid() = id);
CREATE POLICY "Users can insert own profile" ON users FOR INSERT WITH CHECK (auth.uid() = id);

-- Payments: can CRUD own payments
CREATE POLICY "Users can view own payments" ON payments FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own payments" ON payments FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users can update own payments" ON payments FOR UPDATE USING (auth.uid() = user_id);
CREATE POLICY "Users can delete own payments" ON payments FOR DELETE USING (auth.uid() = user_id);

-- Complaints: can CRUD own complaints
CREATE POLICY "Users can view own complaints" ON complaints FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own complaints" ON complaints FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users can update own complaints" ON complaints FOR UPDATE USING (auth.uid() = user_id);
CREATE POLICY "Users can delete own complaints" ON complaints FOR DELETE USING (auth.uid() = user_id);

-- Menus: all authenticated users can read (no write — admin only later)
CREATE POLICY "All users can view menus" ON menus FOR SELECT USING (auth.role() = 'authenticated');

-- Suggestions: can CRUD own suggestions
CREATE POLICY "Users can view own suggestions" ON suggestions FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own suggestions" ON suggestions FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users can delete own suggestions" ON suggestions FOR DELETE USING (auth.uid() = user_id);

-- Announcements: all authenticated users can read
CREATE POLICY "All users can view announcements" ON announcements FOR SELECT USING (auth.role() = 'authenticated');

-- Meal Polls: users can CRUD their own polls
ALTER TABLE meal_polls ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view own meal polls" ON meal_polls FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own meal polls" ON meal_polls FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users can update own meal polls" ON meal_polls FOR UPDATE USING (auth.uid() = user_id);

-- Gate Passes: users can view and request their own passes
ALTER TABLE gate_passes ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users can view own gate passes" ON gate_passes FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own gate passes" ON gate_passes FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users can update own gate passes" ON gate_passes FOR UPDATE USING (auth.uid() = user_id);


-- ═══════════════════════════════════════════════════════════════
-- SAMPLE DATA — Weekly Menus (7 days)
-- ═══════════════════════════════════════════════════════════════

INSERT INTO menus (day_of_week, breakfast, lunch, snacks, dinner) VALUES
('Monday',
 'Idli, Sambar, Coconut Chutney, Coffee/Tea',
 'Rice, Dal Fry, Aloo Gobi, Rasam, Curd, Papad',
 'Bread Pakora, Masala Chai',
 'Chapati, Paneer Butter Masala, Jeera Rice, Salad'),

('Tuesday',
 'Poha, Toast, Juice',
 'Rice, Sambar, Beans Poriyal, Buttermilk, Pickle',
 'Vada Pav, Tea',
 'Chapati, Chole Bhature, Pulao, Raita'),

('Wednesday',
 'Dosa, Tomato Chutney, Potato Masala, Filter Coffee',
 'Rice, Rajma Curry, Cabbage Sabzi, Rasam, Curd',
 'Samosa, Mint Chutney, Chai',
 'Chapati, Dal Makhani, Veg Fried Rice, Salad'),

('Thursday',
 'Upma, Coconut Chutney, Banana, Tea',
 'Rice, Kadai Paneer, Kootu, Papad, Curd',
 'Biscuits, Milk / Bournvita',
 'Pulka, Mixed Veg Curry, Jeera Rice, Curd Rice'),

('Friday',
 'Puri, Aloo Bhaji, Pickle, Coffee/Tea',
 'Veg Biryani, Raita, Mirchi Ka Salan',
 'Onion Pakoda, Tomato Sauce, Tea',
 'Chapati, Palak Paneer, Dal Rice, Salad'),

('Saturday',
 'Rava Dosa, Sambar, Chutney, Filter Coffee',
 'Rice, Drumstick Sambar, Potato Fry, Appalam, Curd',
 'Maggi Noodles, Juice',
 'Chapati, Mushroom Masala, Pulao, Raita'),

('Sunday',
 'Aloo Paratha, Curd, Pickle',
 'Special Meals: Rice, Paneer Tikka, Sambar, Rasam, Poriyal, Payasam, Papad, Curd',
 'Cake / Pastry, Cold Coffee',
 'Chapati, Dal Tadka, Veg Noodles, Gulab Jamun');


-- ═══════════════════════════════════════════════════════════════
-- SAMPLE ANNOUNCEMENTS
-- ═══════════════════════════════════════════════════════════════

INSERT INTO announcements (title, message, priority) VALUES
('Welcome to Aishwarya Residences!',
 'We are happy to have you. Please read the house rules posted on the notice board.',
 'high'),

('Water Tank Cleaning — March 5',
 'The overhead water tank will be cleaned on March 5th. Water supply will be interrupted from 10 AM to 2 PM. Please store water in advance.',
 'normal'),

('Wi-Fi Password Changed',
 'The new Wi-Fi password is: AR2026secure. Please update on your devices.',
 'normal'),

('Monthly Rent Due Reminder',
 'Rent for March 2026 is due by the 5th. Please pay via UPI or bank transfer and submit the receipt in the app.',
 'high'),

('Quiet Hours Reminder',
 'Please maintain silence from 10 PM to 7 AM. This is a shared living space and noise affects everyone.',
 'normal');
