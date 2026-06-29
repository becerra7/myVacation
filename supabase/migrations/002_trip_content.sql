-- myVacation — per-trip content tables. All follow the same membership RLS:
-- members read; editors (owner/editor) write. Helpers from 001_init.sql.

-- itinerary_items -------------------------------------------------------------
create table public.itinerary_items (
    id                       uuid primary key default gen_random_uuid(),
    trip_id                  uuid not null references public.trips(id) on delete cascade,
    day_date                 date not null,
    start_time               text,           -- "HH:mm" local to destination
    end_time                 text,
    title                    text not null,
    notes                    text,
    place_id                 uuid,           -- soft ref to places.id
    google_calendar_event_id text,           -- set when synced to Google Calendar
    created_by               uuid not null default auth.uid() references auth.users(id),
    created_at               timestamptz not null default now()
);

-- places ----------------------------------------------------------------------
create table public.places (
    id          uuid primary key default gen_random_uuid(),
    trip_id     uuid not null references public.trips(id) on delete cascade,
    name        text not null,
    category    text not null default 'other'
                 check (category in ('sight','food','stay','activity','transport','other')),
    address     text,
    lat         double precision,
    lng         double precision,
    notes       text,
    url         text,
    visited     boolean not null default false,
    created_by  uuid not null default auth.uid() references auth.users(id),
    created_at  timestamptz not null default now()
);

-- packing_items ---------------------------------------------------------------
create table public.packing_items (
    id          uuid primary key default gen_random_uuid(),
    trip_id     uuid not null references public.trips(id) on delete cascade,
    label       text not null,
    category    text,
    quantity    integer not null default 1 check (quantity > 0),
    packed      boolean not null default false,
    created_by  uuid not null default auth.uid() references auth.users(id),
    created_at  timestamptz not null default now()
);

-- expenses --------------------------------------------------------------------
create table public.expenses (
    id           uuid primary key default gen_random_uuid(),
    trip_id      uuid not null references public.trips(id) on delete cascade,
    description  text not null,
    amount_cents bigint not null,
    currency     text not null default 'COP',
    paid_by      uuid references auth.users(id),
    spent_on     date,
    category     text,
    created_by   uuid not null default auth.uid() references auth.users(id),
    created_at   timestamptz not null default now()
);

-- documents -------------------------------------------------------------------
create table public.documents (
    id                   uuid primary key default gen_random_uuid(),
    trip_id              uuid not null references public.trips(id) on delete cascade,
    title                text not null,
    type                 text not null default 'other'
                          check (type in ('flight','hotel','insurance','passport','other')),
    google_drive_file_id text,
    url                  text,
    notes                text,
    created_by           uuid not null default auth.uid() references auth.users(id),
    created_at           timestamptz not null default now()
);

-- flights ---------------------------------------------------------------------
create table public.flights (
    id                uuid primary key default gen_random_uuid(),
    trip_id           uuid not null references public.trips(id) on delete cascade,
    airline           text,
    flight_number     text,
    departure_airport text,
    arrival_airport   text,
    departure_at      timestamptz,
    arrival_at        timestamptz,
    confirmation_code text,
    source            text not null default 'manual' check (source in ('manual','gmail')),
    created_by        uuid not null default auth.uid() references auth.users(id),
    created_at        timestamptz not null default now()
);

-- Membership RLS for every content table -------------------------------------
do $$
declare t text;
begin
    foreach t in array array[
        'itinerary_items','places','packing_items','expenses','documents','flights'
    ] loop
        execute format('alter table public.%I enable row level security;', t);
        execute format(
            'create policy "members read %1$s" on public.%1$I for select using (public.is_trip_member(trip_id));', t);
        execute format(
            'create policy "editors insert %1$s" on public.%1$I for insert with check (public.is_trip_editor(trip_id));', t);
        execute format(
            'create policy "editors update %1$s" on public.%1$I for update using (public.is_trip_editor(trip_id)) with check (public.is_trip_editor(trip_id));', t);
        execute format(
            'create policy "editors delete %1$s" on public.%1$I for delete using (public.is_trip_editor(trip_id));', t);
        execute format('create index %1$s_trip_idx on public.%1$I (trip_id);', t);
    end loop;
end $$;
