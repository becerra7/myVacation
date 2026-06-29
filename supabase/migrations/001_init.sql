-- myVacation — core schema: profiles, trips, sharing (trip_members), and the
-- membership-based RLS helpers everything else reuses.
-- Applied in order; never click-edit schema in the dashboard as the source of truth.

create extension if not exists "pgcrypto";

-- ---------------------------------------------------------------------------
-- profiles: a public mirror of auth.users so we can show member names/avatars.
-- ---------------------------------------------------------------------------
create table public.profiles (
    id            uuid primary key references auth.users(id) on delete cascade,
    email         text,
    display_name  text,
    avatar_url    text,
    created_at    timestamptz not null default now()
);

alter table public.profiles enable row level security;

-- Any authenticated user can read profiles (needed to render co-travelers);
-- a user can only write their own.
create policy "profiles readable by authenticated" on public.profiles
    for select using (auth.uid() is not null);
create policy "users manage own profile" on public.profiles
    for all using (auth.uid() = id) with check (auth.uid() = id);

-- Auto-create a profile row on sign-up (Google fills full_name / avatar_url).
create or replace function public.handle_new_user()
returns trigger language plpgsql security definer set search_path = public as $$
begin
    insert into public.profiles (id, email, display_name, avatar_url)
    values (
        new.id,
        new.email,
        new.raw_user_meta_data ->> 'full_name',
        new.raw_user_meta_data ->> 'avatar_url'
    )
    on conflict (id) do nothing;
    return new;
end;
$$;

create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- ---------------------------------------------------------------------------
-- trips: the top-level entity. owner_id defaults to the caller.
-- ---------------------------------------------------------------------------
create table public.trips (
    id           uuid primary key default gen_random_uuid(),
    owner_id     uuid not null default auth.uid() references auth.users(id) on delete cascade,
    name         text not null,
    destination  text not null,
    country      text,
    start_date   date,
    end_date     date,
    cover_color  text,
    created_at   timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- trip_members: sharing. (trip_id, user_id) unique; role gates write access.
-- ---------------------------------------------------------------------------
create table public.trip_members (
    trip_id    uuid not null references public.trips(id) on delete cascade,
    user_id    uuid not null references auth.users(id) on delete cascade,
    role       text not null default 'editor' check (role in ('owner', 'editor', 'viewer')),
    created_at timestamptz not null default now(),
    primary key (trip_id, user_id)
);

-- Membership helpers. SECURITY DEFINER so RLS on trip_members doesn't recurse
-- when other tables' policies call these.
create or replace function public.is_trip_member(p_trip uuid)
returns boolean language sql security definer stable set search_path = public as $$
    select exists (
        select 1 from public.trip_members m
        where m.trip_id = p_trip and m.user_id = auth.uid()
    );
$$;

create or replace function public.is_trip_editor(p_trip uuid)
returns boolean language sql security definer stable set search_path = public as $$
    select exists (
        select 1 from public.trip_members m
        where m.trip_id = p_trip and m.user_id = auth.uid()
          and m.role in ('owner', 'editor')
    );
$$;

-- When a trip is created, add the owner as an owner member (bypasses RLS via definer).
create or replace function public.handle_new_trip()
returns trigger language plpgsql security definer set search_path = public as $$
begin
    insert into public.trip_members (trip_id, user_id, role)
    values (new.id, new.owner_id, 'owner')
    on conflict (trip_id, user_id) do nothing;
    return new;
end;
$$;

create trigger on_trip_created
    after insert on public.trips
    for each row execute function public.handle_new_trip();

-- RLS: trips ------------------------------------------------------------------
alter table public.trips enable row level security;

create policy "members read trips" on public.trips
    for select using (public.is_trip_member(id));
create policy "owner inserts trip" on public.trips
    for insert with check (owner_id = auth.uid());
create policy "editors update trip" on public.trips
    for update using (public.is_trip_editor(id)) with check (public.is_trip_editor(id));
create policy "owner deletes trip" on public.trips
    for delete using (owner_id = auth.uid());

-- RLS: trip_members -----------------------------------------------------------
alter table public.trip_members enable row level security;

create policy "members read membership" on public.trip_members
    for select using (public.is_trip_member(trip_id));
create policy "editors add members" on public.trip_members
    for insert with check (public.is_trip_editor(trip_id));
create policy "editors update members" on public.trip_members
    for update using (public.is_trip_editor(trip_id)) with check (public.is_trip_editor(trip_id));
create policy "editors or self remove member" on public.trip_members
    for delete using (public.is_trip_editor(trip_id) or user_id = auth.uid());

create index trips_owner_idx on public.trips (owner_id);
create index trip_members_user_idx on public.trip_members (user_id);
