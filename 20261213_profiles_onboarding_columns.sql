-- Already applied to the project; kept here so the repository matches the database.
alter table public.profiles
  add column if not exists account_type text not null default 'resident',
  add column if not exists onboarding_details jsonb not null default '{}'::jsonb,
  add column if not exists onboarding_completed boolean not null default false;

do $$
begin
  if not exists (select 1 from pg_constraint where conname = 'profiles_account_type_check') then
    alter table public.profiles
      add constraint profiles_account_type_check
      check (account_type in ('resident','taxi_driver','courier','seller','master'));
  end if;
end $$;
