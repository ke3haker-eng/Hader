-- ============================================================
-- حاضر (Hader) — Supabase PostgreSQL Schema + RLS Policies
-- شغّل هذا الملف مرة واحدة داخل SQL Editor في مشروع Supabase
-- ============================================================

create extension if not exists "pgcrypto";

create table if not exists public.campaigns (
    id text primary key,
    name text not null,
    member_label text not null default 'مشاركون',
    start_time_hhmm text not null default '08:00',
    grace_minutes integer not null default 10,
    face_recognition_enabled boolean not null default false,
    updated_at timestamptz not null default now()
);

create table if not exists public.app_users (
    id text primary key,
    campaign_id text not null references public.campaigns(id) on delete cascade,
    auth_uid uuid unique references auth.users(id) on delete set null,
    full_name text not null,
    role text not null check (role in ('OWNER', 'SUPERVISOR', 'MEMBER')),
    can_scan_qr boolean not null default true,
    can_add_people boolean not null default true,
    can_export boolean not null default false,
    is_active boolean not null default true,
    created_at timestamptz not null default now()
);

create table if not exists public.people (
    id text primary key,
    campaign_id text not null references public.campaigns(id) on delete cascade,
    qr_code text not null unique,
    first_name text not null,
    father_name text not null default '',
    family_name text not null default '',
    national_id text,
    phone text,
    face_embedding text,
    is_placeholder boolean not null default false,
    xp_points integer not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.attendance_records (
    id text primary key,
    campaign_id text not null references public.campaigns(id) on delete cascade,
    person_id text not null references public.people(id) on delete cascade,
    attendance_date date not null,
    check_in_time timestamptz not null,
    check_out_time timestamptz,
    status text not null check (status in ('ON_TIME', 'LATE')),
    late_minutes integer not null default 0,
    method text not null check (method in ('QR', 'FACE', 'MANUAL')),
    recorded_by_user_id text not null,
    recorded_by_name text not null,
    created_at timestamptz not null default now(),
    constraint unique_daily_attendance unique (person_id, attendance_date)
);

create table if not exists public.audit_logs (
    id text primary key,
    campaign_id text not null references public.campaigns(id) on delete cascade,
    actor_user_id text not null,
    actor_name text not null,
    action_type text not null,
    description text not null,
    created_at timestamptz not null default now()
);

create index if not exists idx_attendance_campaign_date on public.attendance_records(campaign_id, attendance_date);
create index if not exists idx_people_campaign_qr on public.people(campaign_id, qr_code);
create index if not exists idx_audit_campaign_time on public.audit_logs(campaign_id, created_at desc);

alter table public.campaigns enable row level security;
alter table public.app_users enable row level security;
alter table public.people enable row level security;
alter table public.attendance_records enable row level security;
alter table public.audit_logs enable row level security;

create or replace function public.is_owner_or_supervisor(c_id text)
returns boolean language sql stable security definer as $$
  select exists (
    select 1 from public.app_users u
    where u.campaign_id = c_id
      and u.auth_uid = auth.uid()
      and u.is_active = true
      and u.role in ('OWNER', 'SUPERVISOR')
  );
$$;

create or replace function public.is_owner(c_id text)
returns boolean language sql stable security definer as $$
  select exists (
    select 1 from public.app_users u
    where u.campaign_id = c_id
      and u.auth_uid = auth.uid()
      and u.is_active = true
      and u.role = 'OWNER'
  );
$$;

create policy "campaigns_read" on public.campaigns for select using (true);
create policy "campaigns_owner_write" on public.campaigns for all using (public.is_owner(id));
create policy "people_staff_rw" on public.people for all using (public.is_owner_or_supervisor(campaign_id));
create policy "attendance_staff_rw" on public.attendance_records for all using (public.is_owner_or_supervisor(campaign_id));
create policy "audit_owner_only" on public.audit_logs for select using (public.is_owner(campaign_id));
create policy "audit_staff_insert" on public.audit_logs for insert with check (public.is_owner_or_supervisor(campaign_id));

create or replace view public.daily_attendance_summary as
select
    campaign_id,
    attendance_date,
    count(*) as total_present,
    count(*) filter (where status = 'ON_TIME') as on_time_count,
    count(*) filter (where status = 'LATE') as late_count,
    round(avg(late_minutes)::numeric, 1) as avg_late_minutes
from public.attendance_records
group by campaign_id, attendance_date
order by attendance_date desc;
