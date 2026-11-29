 -- Creacion de las tablas de la base de datos.
-- Se ejecuta al arrancar la aplicacion. Usar siempre "IF NOT EXISTS" para que
-- no falle si la base de datos ya existe (modo "mantener").
-- Cada sentencia debe terminar en ";".

CREATE TABLE IF NOT EXISTS employees (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name           TEXT NOT NULL,
    last_name            TEXT NOT NULL,
    national_id          TEXT NOT NULL UNIQUE,
    birth_date           TEXT NOT NULL, -- Format: YYYY-MM-DD
    phone_number         TEXT NOT NULL,
    category             TEXT NOT NULL, -- 'SPORTS' or 'NON_SPORTS'
    position             TEXT NOT NULL,
    gross_annual_salary  REAL NOT NULL,
    gender               TEXT NOT NULL CHECK (gender IN ('MALE', 'FEMALE')),
    
    username			 TEXT UNIQUE COLLATE NOCASE,
    password			 TEXT 
);
-- Merchandising products sold in the club store.
-- available_units: number of units in stock (a sale can never exceed it).
CREATE TABLE IF NOT EXISTS MERCHANDISING (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT    NOT NULL,
    type            TEXT    NOT NULL,
    available_units INTEGER NOT NULL CHECK (available_units >= 0),
    price           REAL    NOT NULL CHECK (price >= 0)
);

-- One row per product line of a purchase. All the lines of the same purchase
-- share the same sale_number, so the final price of a purchase is
-- SUM(total_price) grouped by sale_number.
-- total_price: units_sold x unit price at the moment of the sale.
-- sale_date: moment of the sale (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS MERCHANDISING_SALE (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    sale_number INTEGER NOT NULL,
    merch_id    INTEGER NOT NULL REFERENCES MERCHANDISING (id),
    units_sold  INTEGER NOT NULL CHECK (units_sold > 0),
    total_price REAL    NOT NULL CHECK (total_price >= 0),
    sale_date   TEXT    NOT NULL
);

-- ---------------------------------------------------------------------------
-- Facility reservations for external people (US: facility manager).
-- ---------------------------------------------------------------------------

-- Club facilities that can be used by the teams and booked by external people.
CREATE TABLE IF NOT EXISTS FACILITY (
    id   INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT    NOT NULL UNIQUE
);

-- One row per reservation made by an external person.
-- card_number: only the masked number is stored (for example
-- "**** **** **** 1111"), never the full card number.
-- total_price: hours x 50 EUR, the money obtained with the reservation.
-- created_at: moment in which the reservation was made (YYYY-MM-DD HH:MM:SS).
CREATE TABLE IF NOT EXISTS FACILITY_RESERVATION (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    facility_id      INTEGER NOT NULL REFERENCES FACILITY (id),
    holder_name      TEXT    NOT NULL,
    card_number      TEXT    NOT NULL,
    reservation_date TEXT    NOT NULL,
    start_time       TEXT    NOT NULL,
    end_time         TEXT    NOT NULL,
    hours            INTEGER NOT NULL CHECK (hours >= 1),
    total_price      REAL    NOT NULL CHECK (total_price >= 0),
    created_at       TEXT    NOT NULL,
    CHECK (end_time > start_time)
);

create table if not exists work_schedule(
	id			integer primary key autoincrement,
	employee_id integer not null,
	week_day 	integer not null,
	start_time	text not null,
	end_time	text not null,
	foreign key (employee_id) references employees(id)
	
);

-- Table: interview_slots
CREATE TABLE IF NOT EXISTS interview_slots (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    coach_id INTEGER NOT NULL,
    slot_date TEXT NOT NULL,
    start_time TEXT NOT NULL,
    end_time TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'AVAILABLE',
    media_name TEXT,
    media_contact TEXT,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES employees(id),
    FOREIGN KEY (coach_id) REFERENCES employees(id)
);

-- Table: interviews (Assigned / Booked sessions)
CREATE TABLE IF NOT EXISTS interviews (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    slot_id INTEGER NOT NULL UNIQUE,
    player_id INTEGER NOT NULL,
    interviewer_name TEXT NOT NULL,
    media_outlet TEXT,
    status TEXT NOT NULL DEFAULT 'CONFIRMED', -- 'CONFIRMED', 'COMPLETED', 'CANCELLED'
    FOREIGN KEY (slot_id) REFERENCES interview_slots(id),
    FOREIGN KEY (player_id) REFERENCES employees(id)
);

CREATE TABLE IF NOT EXISTS matches (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    team_id INTEGER,               -- Can be team reference
    match_date TEXT NOT NULL,        -- YYYY-MM-DD
    start_time TEXT NOT NULL,        -- HH:MM
    end_time TEXT NOT NULL,          -- HH:MM
    rival TEXT,
    is_home INTEGER NOT NULL CHECK (is_home IN (0, 1)), -- 1 = in our field, 0 = in the field of the rival
    is_special_match INTEGER DEFAULT 0 CHECK (is_special_match IN (0, 1)), -- 1 = special/derby match, 0 = regular match
    facility_id INTEGER,             -- facility used, only for home matches
    FOREIGN KEY (team_id) REFERENCES team(id),
    FOREIGN KEY (facility_id) REFERENCES FACILITY(id),
    CHECK ((is_home = 1 AND facility_id IS NOT NULL) OR (is_home = 0 AND facility_id IS NULL))
);


-- Scheduled training sessions.
-- Trainings and home matches are the uses of the facilities by our teams:
-- after each one, the facility can not be booked for 1 h 30 min.
CREATE TABLE IF NOT EXISTS trainings (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    team_id INTEGER,
    training_date TEXT NOT NULL,     -- YYYY-MM-DD
    start_time TEXT NOT NULL,        -- HH:MM
    end_time TEXT NOT NULL,          -- HH:MM
    facility_id INTEGER NOT NULL,    -- facility where the training takes place
    coach_id INTEGER NOT NULL,         -- coach responsible for the training
    FOREIGN KEY (team_id) REFERENCES team(id),
    FOREIGN KEY (facility_id) REFERENCES FACILITY(id)
);

create table if not exists day_schedule(
    id              	integer primary key autoincrement,
    work_schedule_id 	integer not null,
    date           		text not null,
    start_time      	text not null,
    end_time        	text not null,

	unique(work_schedule_id, date, start_time, end_time),
    foreign key (work_schedule_id) references work_schedule(id)
);

-- ---------------------------------------------------------------------------
-- Sports teams (US: general manager adds sports teams).
-- ---------------------------------------------------------------------------

-- category: FIRST_TEAM or SUBSIDIARY (professional teams) or JUVENIL, CADETE,
-- INFANTIL, ALEVIN, BENJAMIN, PREBENJAMIN (youth teams).
-- gender: MALE or FEMALE (the players must have the gender of the team).
-- first_coach_id / second_coach_id: mandatory, technical sports employees.
-- created_at: YYYY-MM-DD HH:MM:SS.
CREATE TABLE IF NOT EXISTS TEAM (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    category        TEXT    NOT NULL CHECK (category IN ('FIRST_TEAM', 'SUBSIDIARY', 'JUVENIL', 'CADETE',
                                                         'INFANTIL', 'ALEVIN', 'BENJAMIN', 'PREBENJAMIN')),
    gender          TEXT    NOT NULL CHECK (gender IN ('MALE', 'FEMALE')),
    first_coach_id  INTEGER NOT NULL REFERENCES employees (id),
    second_coach_id INTEGER NOT NULL REFERENCES employees (id),
    created_at      TEXT    NOT NULL,
    CHECK (first_coach_id <> second_coach_id)
);

-- Players and other technical staff of each team (the two coaches are in TEAM).
-- role: PLAYER or STAFF; task: what a STAFF member does (for example "Goalkeepers").
CREATE TABLE IF NOT EXISTS TEAM_MEMBER (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    team_id     INTEGER NOT NULL REFERENCES TEAM (id),
    employee_id INTEGER NOT NULL REFERENCES employees (id),
    role        TEXT    NOT NULL CHECK (role IN ('PLAYER', 'STAFF')),
    task        TEXT,
    UNIQUE (team_id, employee_id)
);

-- A player can only belong to one team.
CREATE UNIQUE INDEX IF NOT EXISTS ux_team_member_one_team_per_player ON TEAM_MEMBER (employee_id) WHERE role = 'PLAYER';

-- ---------------------------------------------------------------------------
-- Shareholders (US 35747: shares wallet).
-- ---------------------------------------------------------------------------

-- People that own shares of the club. They log in with their username and
-- password (stored hashed with BCrypt).
-- US 35828: external users become shareholders by buying shares in phase 3
-- of a campaign; they register their name, surname, email, national ID,
-- username and password. The email is required for them (it can be NULL only
-- in old rows).
-- US 36748: when a shareholder sells all their shares in the market, their row
-- is deleted. Their old holdings, listings and transfers are kept (they are
-- the history of the campaigns and of the market) with the shareholder
-- columns set to NULL, which means "a shareholder removed from the system".
CREATE TABLE IF NOT EXISTS SHAREHOLDER (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name  TEXT    NOT NULL,
    last_name   TEXT    NOT NULL,
    national_id TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    email       TEXT    UNIQUE COLLATE NOCASE,
    username    TEXT    UNIQUE COLLATE NOCASE,
    password    TEXT
);

-- Campaigns in which the club sells shares (for example a capital increase).
-- nominal_price: price of ONE share in the campaign.
-- total_shares: number of shares offered; the shares sold are the SHARE rows
-- of the campaign holdings (the IDs are created only when they are bought).
-- status: a new campaign is INACTIVE; the manager moves it forward
-- (INACTIVE -> PHASE_1 -> PHASE_2 -> PHASE_3 -> FINISHED).
CREATE TABLE IF NOT EXISTS SHARE_CAMPAIGN (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    nominal_price REAL    NOT NULL CHECK (nominal_price > 0),
    total_shares  INTEGER NOT NULL CHECK (total_shares > 0),
    status        TEXT    NOT NULL DEFAULT 'INACTIVE'
                  CHECK (status IN ('INACTIVE', 'PHASE_1', 'PHASE_2', 'PHASE_3', 'FINISHED'))
);

-- Only one campaign can be open (not FINISHED) at a time.
CREATE UNIQUE INDEX IF NOT EXISTS ux_share_campaign_one_open ON SHARE_CAMPAIGN ((status <> 'FINISHED')) WHERE status <> 'FINISHED';

-- US 35778: every phase change of a campaign (the manager moves it forward
-- one phase at a time, so each campaign reaches each phase only once).
-- changed_at: moment of the change (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS SHARE_CAMPAIGN_PHASE_CHANGE (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    campaign_id INTEGER NOT NULL REFERENCES SHARE_CAMPAIGN (id),
    from_status TEXT    NOT NULL CHECK (from_status IN ('INACTIVE', 'PHASE_1', 'PHASE_2', 'PHASE_3')),
    to_status   TEXT    NOT NULL CHECK (to_status IN ('PHASE_1', 'PHASE_2', 'PHASE_3', 'FINISHED')),
    changed_at  TEXT    NOT NULL,
    UNIQUE (campaign_id, to_status)
);

-- Shares that a shareholder bought together: in a campaign, or in the share
-- market from other shareholders (a market purchase creates one holding per
-- campaign of the shares bought; see SHARE_TRANSFER). A shareholder can have
-- several holdings of the same campaign. The shares themselves, each one with
-- its own ID, are in SHARE: the quantity is the number of shares it has now.
-- purchase_price: price of ONE share when it was bought.
-- purchase_date: moment of the purchase (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS SHARE_HOLDING (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    shareholder_id INTEGER REFERENCES SHAREHOLDER (id), -- NULL: removed shareholder (US 36748)
    campaign_id    INTEGER NOT NULL REFERENCES SHARE_CAMPAIGN (id),
    purchase_date  TEXT    NOT NULL,
    purchase_price REAL    NOT NULL CHECK (purchase_price > 0)
);

-- Every single share of the club: its id is the share ID (share number),
-- and it belongs to one holding. The IDs of a holding do not need to be
-- consecutive.
CREATE TABLE IF NOT EXISTS SHARE (
    id         INTEGER PRIMARY KEY,
    holding_id INTEGER NOT NULL REFERENCES SHARE_HOLDING (id)
);

-- ---------------------------------------------------------------------------
-- Share market (US 35750 buy shares; the listings are created in US 35749).
-- ---------------------------------------------------------------------------

-- Shares that a shareholder puts up for sale.
-- price_per_share: price of one share bought individually (required).
-- pack_price: price of all the shares together (optional); it only applies
-- while no share of the listing has been sold.
-- listed_at: moment of the listing (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS SHARE_LISTING (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    seller_id       INTEGER REFERENCES SHAREHOLDER (id), -- NULL: removed shareholder (US 36748)
    price_per_share REAL    NOT NULL CHECK (price_per_share > 0),
    pack_price      REAL    CHECK (pack_price IS NULL OR pack_price > 0),
    listed_at       TEXT    NOT NULL
);

-- The shares of each listing. A share is still available while it has no
-- SHARE_TRANSFER for that listing.
CREATE TABLE IF NOT EXISTS SHARE_LISTING_ITEM (
    listing_id INTEGER NOT NULL REFERENCES SHARE_LISTING (id),
    share_id   INTEGER NOT NULL REFERENCES SHARE (id),
    PRIMARY KEY (listing_id, share_id)
);

-- Change of owner of a share sold in the market (one row per share).
-- purchase_number: the shares bought in the same checkout share it.
-- sale_type: PACK (the whole listing at its pack price) or SINGLE.
-- price: price paid for this share (for a pack, pack price / its shares).
-- from_holding_id / to_holding_id: holding of the seller it left and holding
-- of the buyer it went to.
-- transferred_at: moment of the purchase (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS SHARE_TRANSFER (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    purchase_number INTEGER NOT NULL,
    listing_id      INTEGER NOT NULL REFERENCES SHARE_LISTING (id),
    share_id        INTEGER NOT NULL REFERENCES SHARE (id),
    seller_id       INTEGER REFERENCES SHAREHOLDER (id), -- NULL: removed shareholder (US 36748)
    buyer_id        INTEGER REFERENCES SHAREHOLDER (id), -- NULL: removed shareholder (US 36748)
    from_holding_id INTEGER NOT NULL REFERENCES SHARE_HOLDING (id),
    to_holding_id   INTEGER NOT NULL REFERENCES SHARE_HOLDING (id),
    sale_type       TEXT    NOT NULL CHECK (sale_type IN ('PACK', 'SINGLE')),
    price           REAL    NOT NULL CHECK (price > 0),
    transferred_at  TEXT    NOT NULL,
    UNIQUE (listing_id, share_id),
    CHECK (seller_id <> buyer_id)
);

-- Market price of one share of the club, one row per day (YYYY-MM-DD).
-- When the application starts, a random price for today is added if there
-- is none yet (at most 5 % up or down from the last price).
CREATE TABLE IF NOT EXISTS MARKET_PRICE (
    price_date TEXT PRIMARY KEY,
    price      REAL NOT NULL CHECK (price > 0)
);

-- Tickets sold for home matches
-- purchase_number: the tickets bought together share the same number.
-- created_at: moment of the purchase (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS MATCH_TICKET (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    purchase_number INTEGER NOT NULL,
    match_id    INTEGER NOT NULL REFERENCES matches(id),
    grandstand  TEXT    NOT NULL CHECK (grandstand IN ('A', 'B', 'C', 'D')),
    section     TEXT    NOT NULL CHECK (section IN ('A', 'B', 'C', 'D', 'E', 'F')),
    row_num     INTEGER NOT NULL CHECK (row_num BETWEEN 1 AND 10),
    seat_num    INTEGER NOT NULL CHECK (seat_num BETWEEN 1 AND 15),
    price       REAL    NOT NULL DEFAULT 30.0,
    created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    UNIQUE (match_id, grandstand, section, row_num, seat_num)
);


-- Gardening sessions for the club facilities
create table if not exists gardening_session(
	id              	integer primary key autoincrement,
	facility_id     	integer not null,
	description     	text not null,
	date 		 		text not null,	
	start_time      	text not null,
	end_time        	text not null,
	-- type: Interior (inside the facility), Exterior (outside the facility), Field (soccer field maintenance)
	type				text not null check (type in ('Interior', 'Exterior')),
	foreign key (facility_id) references facility(id)
);

-- Gardeners assigned to a gardening session (many-to-many relationship)
CREATE TABLE IF NOT EXISTS gardening_session_employee (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    gardening_session_id INTEGER NOT NULL,
    employee_id INTEGER NOT NULL,

    FOREIGN KEY (gardening_session_id)
        REFERENCES gardening_session(id)
        ON DELETE CASCADE,

    FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    UNIQUE (gardening_session_id, employee_id)
);


-- Season tickets sold. PROVISIONAL table: there is no user story to sell
-- season tickets yet; it exists so they can be seen in the sales history.
-- season: for example '2026/27'.
-- created_at: moment of the sale (YYYY-MM-DD HH:MM:SS, local time).
CREATE TABLE IF NOT EXISTS SEASON_TICKET (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    season      TEXT    NOT NULL,
    holder_name TEXT    NOT NULL,
    price       REAL    NOT NULL CHECK (price > 0),
    created_at  TEXT    NOT NULL
 );   
CREATE TABLE IF NOT EXISTS SEASON_PASS (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    fan_id        INTEGER NOT NULL,
    team_id       INTEGER NOT NULL,
    grandstand    TEXT    NOT NULL CHECK (grandstand IN ('A', 'B', 'C', 'D')),
    section       TEXT    NOT NULL CHECK (section IN ('A', 'B', 'C', 'D', 'E', 'F')),
    row_num       INTEGER NOT NULL CHECK (row_num BETWEEN 1 AND 10),
    seat_num      INTEGER NOT NULL CHECK (seat_num BETWEEN 1 AND 15),
    age_category  TEXT    NOT NULL CHECK (age_category IN ('Adults', 'Seniors', 'Children', 'Under 26')),
    price         REAL    NOT NULL,
    start_date    TEXT    NOT NULL, 
    end_date      TEXT    NOT NULL, 
    created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES TEAMS(id),
    UNIQUE (team_id, grandstand, section, row_num, seat_num, start_date) 
);

--CLIENT
CREATE TABLE IF NOT EXISTS FAN (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    dni         VARCHAR(20) NOT NULL UNIQUE,
    full_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL,
    created_at  TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP

);

CREATE TABLE IF NOT EXISTS MATCH_PRICE (
    match_id INTEGER NOT NULL,
    grandstand VARCHAR(50) NOT NULL,
    section VARCHAR(50) NOT NULL,
    price REAL NOT NULL,
    PRIMARY KEY (match_id, grandstand, section),
    FOREIGN KEY (match_id) REFERENCES matches(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS NEWS (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    headline TEXT NOT NULL,
    body_text TEXT NOT NULL,
    image_paths TEXT NOT NULL,
    publication_date TEXT NOT NULL,
    author_id INTEGER NOT NULL
);


CREATE TABLE IF NOT EXISTS INJURY (
	id INTEGER PRIMARY KEY AUTOINCREMENT,
	player_id INTEGER NOT NULL,
	match_id INTEGER,
	training_id INTEGER,
	description TEXT NOT NULL,
	injury_date TEXT NOT NULL,
	is_healed INTEGER NOT NULL CHECK (is_healed IN (0, 1)), -- 1 = healed, 0 = not healed
	doctor_id INTEGER NOT NULL,
	injury_time TEXT NOT NULL,
	evolution_notes TEXT NOT NULL ,
	
	FOREIGN KEY (doctor_id) REFERENCES employees(id),
	FOREIGN KEY (player_id) REFERENCES employees(id),
	FOREIGN KEY (match_id) REFERENCES matches(id),
	FOREIGN KEY (training_id) REFERENCES trainings(id)
);


-- ---------------------------------------------------------------------------
-- System log (US 36717): every login (also the failed ones), data query and
-- database change made by any user. Only the general manager can see it.
-- ---------------------------------------------------------------------------

-- A session: from the moment someone logs in until the application is closed.
-- When the application starts there is a GUEST session (nobody has logged in
-- yet): failed logins and the purchases of external users (US 35828) go there.
-- user_id and username are not foreign keys on purpose: the log must keep
-- showing who it was even if the employee or shareholder is removed later.
-- started_at: YYYY-MM-DD HH:MM:SS, local time.
CREATE TABLE IF NOT EXISTS USER_SESSION (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    user_type  TEXT    NOT NULL CHECK (user_type IN ('EMPLOYEE', 'SHAREHOLDER', 'GUEST')),
    user_id    INTEGER,                -- employees.id or SHAREHOLDER.id (NULL for GUEST)
    username   TEXT,                   -- NULL for GUEST
    role       TEXT    NOT NULL,       -- 'General Manager', 'Shareholder', 'Guest'...
    started_at TEXT    NOT NULL,
    CHECK ((user_type = 'GUEST') = (username IS NULL))
);

-- One row per action, always inside a session.
-- logged_at: YYYY-MM-DD HH:MM:SS, local time.
CREATE TABLE IF NOT EXISTS SYSTEM_LOG (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    session_id  INTEGER NOT NULL REFERENCES USER_SESSION (id),
    logged_at   TEXT    NOT NULL,
    action      TEXT    NOT NULL
                CHECK (action IN ('LOGIN', 'LOGIN_FAILED', 'QUERY', 'INSERT', 'UPDATE', 'DELETE')),
    description TEXT    NOT NULL
);

CREATE INDEX IF NOT EXISTS ix_system_log_logged_at ON SYSTEM_LOG (logged_at);
