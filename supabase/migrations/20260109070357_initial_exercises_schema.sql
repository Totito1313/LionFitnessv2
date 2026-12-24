-- Create table for exercises based on sampleExerciseData.json
CREATE TABLE IF NOT EXISTS exercises (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    body_part TEXT,
    equipment TEXT,
    target TEXT,
    secondary_muscles TEXT[], -- PostgreSQL Array for list of secondary muscles
    instructions TEXT[],      -- PostgreSQL Array for list of instructions
    created_at TIMESTAMP WITH TIME ZONE DEFAULT timezone('utc'::text, now()) NOT NULL
);

-- Enable Row Level Security (RLS) is best practice
ALTER TABLE exercises ENABLE ROW LEVEL SECURITY;

-- Policy: Everyone can read exercises (Authenticated or Anonymous)
CREATE POLICY "Public Read Access" 
ON exercises 
FOR SELECT 
USING (true);

-- Policy: Only service_role can insert/update/delete (Admin only)
-- You typically don't want users modifying the global exercise database
CREATE POLICY "Admin Write Access" 
ON exercises 
FOR ALL 
USING (auth.role() = 'service_role');
