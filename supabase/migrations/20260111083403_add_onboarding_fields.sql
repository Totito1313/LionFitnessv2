ALTER TABLE public.profiles
ADD COLUMN IF NOT EXISTS goal text,
ADD COLUMN IF NOT EXISTS is_onboarded boolean DEFAULT false,
ADD COLUMN IF NOT EXISTS gender text,
ADD COLUMN IF NOT EXISTS age int,
ADD COLUMN IF NOT EXISTS weight float,
ADD COLUMN IF NOT EXISTS height float;
