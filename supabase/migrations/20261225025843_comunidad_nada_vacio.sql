-- Con el texto a null, la comprobación de la tabla daba null y pasaba
alter table public.posts add constraint posts_text_says_something check (kind <> 'text' or coalesce(char_length(trim(body)), 0) > 0);
