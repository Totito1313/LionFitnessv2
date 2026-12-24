CREATE TABLE IF NOT EXISTS public.shared_content (
    id UUID DEFAULT gen_random_uuid() PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now() NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('ROUTINE', 'WEEKLY_ROUTINE', 'PROGRAM')),
    content_json JSONB NOT NULL,
    exporter_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    -- Also store basic metadata for quick preview without parsing JSON
    title TEXT,
    description TEXT,
    difficulty TEXT,
    item_count INT -- e.g. number of exercises or routines
);

-- Enable RLS
ALTER TABLE public.shared_content ENABLE ROW LEVEL SECURITY;

-- Policy: Everyone can read shared content (it's public by link)
CREATE POLICY "Public read access" ON public.shared_content
    FOR SELECT USING (true);

-- Policy: Authenticated users can insert their own content
CREATE POLICY "Users can upload content" ON public.shared_content
    FOR INSERT WITH CHECK (auth.uid() = exporter_id);
