-- ============================================================
-- حاضر (Hader) — Supabase PostgreSQL Schema + Full Sync Fix
-- شغّل هذا الملف مرة واحدة داخل SQL Editor في مشروع Supabase
-- آمن لإعادة التشغيل (يدعم الجداول الموجودة ويضيف الأعمدة الناقصة)
-- ============================================================

create extension if not exists "pgcrypto";

create table if not exists public.campaigns (
    id text primary key,
    name text not null,
    member_label text not null default 'مشاركون',
    owner_email text,
    start_time_hhmm text not null default '08:00',
    end_time_hhmm text not null default '09:00',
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
    access_code text not null default '',
    phone text,
    email text,
    face_embedding text,
    can_scan_qr boolean not null default true,
    can_add_people boolean not null default true,
    can_export boolean not null default false,
    can_delete_attendance boolean not null default false,
    can_edit_settings boolean not null default false,
    is_active boolean not null default true,
    created_at timestamptz not null default now()
);

create table if not exists public.people (
    id text primary key,
    campaign_id text not null references public.campaigns(id) on delete cascade,
    qr_code text not null unique,
    first_name text not null default '',
    father_name text not null default '',
    family_name text not null default '',
    national_id text,
    phone text,
    email text,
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
    person_name_snapshot text not null default '',
    attendance_date date not null,
    check_in_time timestamptz not null,
    check_out_time timestamptz,
    status text not null check (status in ('ON_TIME', 'LATE')),
    late_minutes integer not null default 0,
    method text not null check (method in ('QR', 'FACE', 'MANUAL', 'MANUAL_PAST')),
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

-- ترقية آمنة للجداول الموجودة مسبقاً (إضافة أي أعمدة ناقصة)
alter table public.campaigns add column if not exists owner_email text;
alter table public.campaigns add column if not exists end_time_hhmm text not null default '09:00';
alter table public.campaigns add column if not exists updated_at timestamptz not null default now();

alter table public.app_users add column if not exists access_code text not null default '';
alter table public.app_users add column if not exists phone text;
alter table public.app_users add column if not exists email text;
alter table public.app_users add column if not exists face_embedding text;
alter table public.app_users add column if not exists can_delete_attendance boolean not null default false;
alter table public.app_users add column if not exists can_edit_settings boolean not null default false;

alter table public.people add column if not exists email text;
alter table public.people add column if not exists face_embedding text;
alter table public.people add column if not exists updated_at timestamptz not null default now();

alter table public.attendance_records add column if not exists person_name_snapshot text not null default '';

create index if not exists idx_campaigns_owner_email on public.campaigns(owner_email);
create index if not exists idx_attendance_campaign_date on public.attendance_records(campaign_id, attendance_date);
create index if not exists idx_people_campaign_qr on public.people(campaign_id, qr_code);
create index if not exists idx_audit_campaign_time on public.audit_logs(campaign_id, created_at desc);

alter table public.campaigns enable row level security;
alter table public.app_users enable row level security;
alter table public.people enable row level security;
alter table public.attendance_records enable row level security;
alter table public.audit_logs enable row level security;

-- إزالة السياسات القديمة التي كانت تمنع الرفع بمفتاح التطبيق (anon / publishable)
drop policy if exists "campaigns_read" on public.campaigns;
drop policy if exists "campaigns_owner_write" on public.campaigns;
drop policy if exists "campaigns_all_access" on public.campaigns;

drop policy if exists "app_users_all_access" on public.app_users;

drop policy if exists "people_staff_rw" on public.people;
drop policy if exists "people_all_access" on public.people;

drop policy if exists "attendance_staff_rw" on public.attendance_records;
drop policy if exists "attendance_all_access" on public.attendance_records;

drop policy if exists "audit_owner_only" on public.audit_logs;
drop policy if exists "audit_staff_insert" on public.audit_logs;
drop policy if exists "audit_all_access" on public.audit_logs;

create policy "campaigns_all_access" on public.campaigns for all using (true) with check (true);
create policy "app_users_all_access" on public.app_users for all using (true) with check (true);
create policy "people_all_access" on public.people for all using (true) with check (true);
create policy "attendance_all_access" on public.attendance_records for all using (true) with check (true);
create policy "audit_all_access" on public.audit_logs for all using (true) with check (true);

-- عرض ملخص الحضور اليومي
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

-- صلاحيات الوصول لمفاتيح Publishable / Anon (لحل خطأ PostgreSQL 42501)
grant usage on schema public to anon, authenticated;
grant select, insert, update, delete on table public.campaigns to anon, authenticated;
grant select, insert, update, delete on table public.app_users to anon, authenticated;
grant select, insert, update, delete on table public.people to anon, authenticated;
grant select, insert, update, delete on table public.attendance_records to anon, authenticated;
grant select, insert, update, delete on table public.audit_logs to anon, authenticated;
grant select on public.daily_attendance_summary to anon, authenticated;


-- ضمان تفرد رمز QR وعدم تداخله بين الأسماء
alter table public.people drop constraint if exists unique_person_qr_code;
alter table public.people add constraint unique_person_qr_code unique (qr_code);

-- تحديث قيد method لدعم تسجيل الأيام السابقة
alter table public.attendance_records drop constraint if exists attendance_records_method_check;
alter table public.attendance_records add constraint attendance_records_method_check check (method in ('QR', 'FACE', 'MANUAL', 'MANUAL_PAST'));
