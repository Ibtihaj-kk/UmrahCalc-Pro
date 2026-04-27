UmrahCalc Pro - Complete System Requirements
Version 1.0
Document Date: April 2026
1. Project Overview
1.1 What is UmrahCalc Pro?
UmrahCalc Pro is a travel quote management platform for Umrah travel agents. It consists of:

| Component                | Purpose                                 | Users         |
|--------------------------|-----------------------------------------|---------------|
| Android Mobile App       | Create quotes, manage bookings, track profits | Travel agents |
| React Web Admin Dashboard| Manage hotels, transport, rates, view analytics | Agency owners |
| Supabase Backend         | Cloud database, authentication, real-time sync | System        |
| Stripe Payments          | Subscription billing                    | System        |
1.2 Core Business Value
| Feature                              | Value to Agent                        |
|--------------------------------------|---------------------------------------|
| Quote calculator with real-time pricing | Saves 15 minutes per quote           |
| Multiple hotels and transport items   | Handles complex packages              |
| Calendar view of bookings            | Sees upcoming workload at a glance    |
| WhatsApp share with branded image    | Closes deals faster                   |
| Profit dashboard                     | Knows which customers are most profitable |
| Templates                            | Repeats successful packages instantly |
| Cloud backup                         | Never loses client data               |
| Subscription model                   | Predictable monthly revenue for you   |
2. User Types and Permissions
2.1 User Roles
| Role             | Access                                 | How Created                |
|------------------|----------------------------------------|----------------------------|
| Agency Owner     | Full access to admin dashboard + mobile app | First user during signup   |
| Agent            | Mobile app only (create quotes, view calendar) | Created by agency owner    |
| Super Admin (You)| Access to all agencies (for support)   | Direct database access     |
2.2 Permission Matrix
| Action                  | Agency Owner | Agent           | Super Admin |
|-------------------------|--------------|-----------------|-------------|
| Create/edit hotels      | ✅           | ❌              | ✅          |
| Create/edit transport   | ✅           | ❌              | ✅          |
| Update visa/ziyarat rates | ✅         | ❌              | ✅          |
| Create quotes           | ✅           | ✅              | ✅          |
| View all agency quotes  | ✅           | ❌ (own only)   | ✅          |
| View calendar           | ✅           | ✅              | ✅          |
| Manage agents           | ✅           | ❌              | ✅          |
| View profit dashboard   | ✅           | ✅              | ✅          |
| Change subscription     | ✅           | ❌              | ✅          |
| Suspend agency          | ❌           | ❌              | ✅          |
3. Android Mobile Application
3.1 Technology Stack
| Category             | Technology                        | Version         |
|----------------------|-----------------------------------|-----------------|
| Language             | Kotlin                            | Latest stable   |
| UI Framework         | Jetpack Compose                   | Latest stable   |
| Local Database       | Room (SQLite)                     | Latest stable   |
| Architecture         | MVVM                              | -               |
| Backend Client       | Supabase SDK for Android          | 2.0+            |
| Payments             | Stripe Android SDK                | 20.0+           |
| Background Sync      | WorkManager                       | Latest stable   |
| Image Generation     | Compose Canvas                    | Built-in        |
| Dependency Injection | Manual (no Dagger/Hilt for simplicity) | -           |
3.2 Screens and Navigation
The app uses bottom navigation with five tabs:

| Tab | Screen      | Purpose                                         |
|-----|-------------|-------------------------------------------------|
| 1   | Dashboard   | Tiles and charts (total quotes, accepted, conversion rate) |
| 2   | Quotes List | All quotes with filter by status and search      |
| 3   | Calendar    | Month view of accepted bookings                 |
| 4   | Templates   | Saved package templates                         |
| 5   | Profit      | Profit analytics (revenue, top customers, trends)|
Plus full-screen screens:

| Screen        | Access            | Purpose                        |
|---------------|------------------|--------------------------------|
| Login         | App start         | Email/password authentication  |
| Signup        | Login screen link | Create new agency account      |
| Quote Editor  | FAB or tap quote  | Create/edit quote with all fields |
| Subscription  | Settings or paywall | View plans, subscribe, restore |
3.3 Quote Editor Screen (Most Important)
This is the heart of the app. It must have collapsible sections to keep the interface clean.

Section 1: Customer Details (expanded by default)
| Field         | Type           | Validation                  |
|---------------|----------------|-----------------------------|
| PAX           | Integer number | Must be > 0                 |
| Customer Name | Text           | Cannot be blank             |
| SAR Rate      | Decimal number | Must be > 0 (default: 77.5) |
Section 2: Travel Dates (expanded by default)
| Field          | Type        | Behavior                                 |
|----------------|------------|------------------------------------------|
| Departure Date | Date picker | Click field opens calendar. No manual typing. |
| Arrival Date   | Date picker | Click field opens calendar. No manual typing. |
| Total Days     | Display only| Calculated from arrival - departure      |
Section 3: Makkah Hotels (expanded by default)
Compact row layout (no hotel name field):

| Column      | Type    | Default                                 |
|-------------|---------|-----------------------------------------|
| Nights      | Integer | 0                                       |
| Rooms       | Integer | Row index + 1 (first row = 1, second = 2)|
| Rate (SAR)  | Decimal | 0                                       |
Features:

Add button: adds new row with rooms = list size + 1

Delete button: removes row (cannot delete last row)

No limit on number of rows

Each row calculates: nights × rooms × rate

Section 4: Madinah Hotels
Same structure as Makkah Hotels section.

Section 5: Transport (expanded by default)
Multiple transport items allowed. Each item:

| Field         | Type             | Behavior                                 |
|---------------|------------------|------------------------------------------|
| Type          | Toggle           | Private (fixed) or Shared (per person)   |
| If Private    | Number field     | Cost (SAR)                               |
| If Shared     | Two number fields| Cost per person (SAR), PAX count (pre-filled from customer PAX) |
| Delete button | Icon             | Removes this transport item              |
Add button adds new transport item.

Section 6: Additional Costs (collapsed by default)
| Field   | Type    | Currency |
|---------|---------|----------|
| Ticket  | Decimal | PKR      |
| Visa    | Decimal | SAR      |
| Ziyarat | Decimal | SAR      |
Section 7: Margin (collapsed by default)
| Field        | Type        | Behavior                                 |
|--------------|-------------|------------------------------------------|
| Margin Type  | Toggle      | Percentage or Fixed                      |
| Margin Value | Number field| If percentage: 0-100. If fixed: any positive number. |
Section 8: Summary (always visible, no collapse)
Display cards showing:

| Calculation              | Formula                                         |
|--------------------------|------------------------------------------------|
| Total SAR                | Sum of hotels + transport + visa + ziyarat     |
| Total PKR                | Total SAR × SAR Rate                           |
| Per Person Travel Cost   | Total PKR ÷ PAX                                |
| Plus Air Ticket (per person) | Ticket PKR ÷ PAX                           |
| Package Per Person       | Per Person Travel Cost + (Ticket PKR ÷ PAX)    |
| Grand Total              | Package Per Person × PAX                       |
Critical formula: Air ticket is per person and added AFTER dividing total travel cost by PAX.

Wrong formula (to avoid): (Total PKR + Ticket PKR) ÷ PAX

Correct formula: (Total PKR ÷ PAX) + (Ticket PKR ÷ PAX)

Action Buttons
| Button           | Action                                               |
|------------------|-----------------------------------------------------|
| Save             | Validate → save to local Room → sync to cloud       |
| Save as Template | Open dialog → save current quote as reusable template |
| Share            | Generate branded image → share via WhatsApp         |
| Clear            | Reset all fields to empty/default values (with confirmation) |
3.4 Quotes List Screen
Layout:

Search bar: filter by customer name

Filter tabs: All, Draft, Sent, Accepted, Expired, Booked

LazyColumn of Quote Cards

Quote Card display:

| Element        | Content                                                        |
|---------------|-----------------------------------------------------------------|
| Status badge   | DRAFT (gray), SENT (blue), ACCEPTED (green), EXPIRED (red), BOOKED (purple) |
| Expiry badge   | Yellow background, shows only if SENT and expiry within 3 days  |
| Customer name  | From quote                                                     |
| PAX and Total  | "PAX: X   Total: PKR XXX"                                      |
| Departure date | Formatted date                                                 |
| Hotel summary  | "Makkah: XN   Madinah: YN"                                     |
| Buttons        | Edit, Accept, Share, Delete                                    |
Delete behavior: Confirmation dialog before deleting.

Accept behavior: Changes status from DRAFT or SENT to ACCEPTED, creates calendar event.

3.5 Calendar Screen
Month view grid:

Shows days of current month

Green dot below dates with Makkah check-in/out

Blue dot below dates with Madinah check-in/out

Check-in days: small "IN" badge (green)

Check-out days: small "OUT" badge (orange)

Tap date → bottom sheet shows events on that day

Date calculation rules (fixed):

Given:

arrivalDate (flight arrival to Saudi)

totalMakkahNights = sum of hotel nights

totalMadinahNights = sum of hotel nights

Then:

Makkah check-in = arrivalDate

Makkah check-out = arrivalDate + totalMakkahNights days

Madinah check-in = Makkah check-out

Madinah check-out = Madinah check-in + totalMadinahNights days

Important: Use UTC for all timestamp calculations to avoid timezone shifting.

3.6 Templates Screen
Template definition:

A template is a quote without customer-specific data:

No customer name

No dates

No PAX

Hotels, rates, transport, margin are preserved

Saving a template:

User clicks "Save as Template" in Quote Editor

Dialog shows template name field

Checklist of variable fields (customer name, PAX, dates) - pre-selected

User can mark additional fields as variable (e.g., hotel nights, rooms)

On save: store in local Room + sync to Supabase

Applying a template:

User taps template in list

Dialog shows input fields for each variable field

User fills values

New quote created with template values + variables applied

Opens Quote Editor with new quote

3.7 Profit Dashboard Screen
KPI cards:

| Card           | Calculation                                   |
|----------------|-----------------------------------------------|
| Total Revenue  | Sum of grand_total_pkr for ACCEPTED quotes    |
| Total Profit   | Sum of (selling_price - cost) for ACCEPTED quotes |
| Average Margin | (Total Profit ÷ Total Revenue) × 100          |
Profit calculation per quote:

text
cost_pkr = (hotels + transport + visa + ziyarat) × sar_rate
selling_price = quote.grand_total_pkr
profit = selling_price - cost_pkr
margin_percent = (profit ÷ selling_price) × 100
Top Customers list:

Group ACCEPTED quotes by customer name

Sum profit per customer

Sort descending, show top 5

Monthly Profit Trend (chart):

Last 6 months

Two bars per month: Revenue (light green), Profit (dark green)

X-axis: month labels (Jan, Feb, etc.)

Y-axis: PKR in thousands

Most Profitable Packages:

Group by template name or hotel combo signature

Show: quote count, total profit, average margin

Period selector:

Last 6 months (default)

This year

All time

3.8 Authentication Flow
Signup (new agency):

User enters: Agency Name, Email, Password, Phone

App calls Supabase Auth to create user

App creates agency record in 'agencies' table

App creates agent record (role = 'owner')

App automatically starts 15-day trial (subscription_status = 'trial', trial_start = now)

User sees success message and navigates to login

Login (existing user):

User enters email and password

Supabase Auth validates

App fetches agent record with agency details

App checks subscription_status

If subscription is active or trial → proceed to main app

If subscription expired → show paywall

Logout:

Clear Supabase session

Clear local user state

Navigate to Login screen

Local Room data remains (will sync on next login)

3.9 Cloud Sync Behavior
When sync happens:

Trigger	Action
After login	Download latest config (hotels, transport, rates) + any cloud quotes
After saving a quote	Upload to Supabase (background)
On app resume	Quick sync (config only)
Every 6 hours (background)	Full sync (WorkManager)
Pull-to-refresh on Quotes List	Full sync
Conflict resolution rules:

Data Type	Conflict Winner
Config (hotels, transport, rates)	Cloud (latest update wins)
Quotes	Newest updated_at timestamp wins
Deleted quotes	Cloud delete syncs to local
First login migration:

Check if local Room database has quotes

If yes, show dialog: "Sync existing quotes to cloud? (Recommended)"

If user accepts: upload all local quotes to Supabase

Mark migration as complete (SharedPreferences)

3.10 Subscription and Paywall
Trial period: 15 days from signup date.

Paywall triggers:

Scenario	Action
App detects subscription_status = 'expired'	Show full-screen paywall
User tries to save new quote but expired	Block save, show dialog: "Subscribe to continue"
User tries to create new quote from FAB but expired	Show paywall
Paywall screen shows:

Current plan (Trial / Free / Pro)

Days remaining in trial (if trial active)

Features list (unlimited quotes, cloud backup, templates, etc.)

"Subscribe Monthly" button (launches Stripe checkout)

"Restore Purchases" button (checks existing subscription)

"Contact Support" link

Stripe checkout flow:

User clicks "Subscribe Monthly"

App calls Supabase Edge Function create-stripe-session with agency_id

Edge Function creates Stripe Checkout session

App receives session client secret

App launches Stripe PaymentSheet

User enters payment details

On success: Stripe sends webhook to Supabase Edge Function

Edge Function updates agency.subscription_status to 'active'

App refreshes subscription status (pull-to-refresh or on resume)

Paywall dismissed, app unlocked

3.11 WhatsApp Share Feature
Image generation:

Create Compose layout for quote card (1080px width, dynamic height)

Layout includes: logo, customer details, hotel breakdown, costs, grand total, expiry date, quote ID

Render to Bitmap using Compose Canvas

Save bitmap to cache file

Share flow:

User clicks Share button (from Quote Card or Quote Editor)

Show loading dialog: "Generating image..."

Generate bitmap asynchronously

Save to cache file with unique name: quote_{quote_id}_{timestamp}.png

Create share intent with image URI (using FileProvider)

Launch system share chooser (WhatsApp, Email, etc.)

After share completes, optionally delete cached file

Branding:

Logo placeholder (can be replaced later)

Primary color: Green (#1B5E20)

Secondary color: Gold (#FFC107)

Footer text: "Generated by UmrahCalc Pro"

3.12 Local Data Persistence
Room database tables:

| Table           | Purpose                                         |
|-----------------|-------------------------------------------------|
| quotes          | All saved quotes (local master)                 |
| quote_snapshots | Version history for each quote                  |
| templates       | Saved templates                                 |
| calendar_events | Materialized view for calendar (regenerated on quote accept) |
| audit_logs      | User actions (create, edit, accept, share, delete) |
No cloud data stored locally except as cache. Cloud is source of truth for config.

3.13 Error Handling
Error Type	User Experience
Network unavailable	Show offline indicator. Allow quote creation. Queue sync for later.
Supabase auth failure	Show error: "Invalid email or password"
Sync conflict	Use conflict resolution rules (no user intervention)
Payment failure	Show error: "Payment failed. Please try another card."
Image generation failure	Fallback to text-only share: "Could not generate image. Sharing text instead."
4. React Web Admin Dashboard
4.1 Technology Stack
| Category        | Technology             |
|-----------------|-----------------------|
| Language        | TypeScript            |
| Framework       | React 18              |
| Build Tool      | Vite                  |
| Styling         | Tailwind CSS          |
| Navigation      | React Router DOM      |
| Data Fetching   | React Query           |
| Charts          | Recharts              |
| Forms           | React Hook Form + Zod |
| Icons           | Lucide React          |
| Backend Client  | Supabase JS SDK       |
4.2 Pages and Navigation
Sidebar navigation links:

| Link      | Page        | Purpose                                         |
|-----------|-------------|-------------------------------------------------|
| Dashboard | /           | KPI cards, charts, recent activity              |
| Hotels    | /hotels     | CRUD operations for Makkah/Madinah hotels       |
| Transport | /transport  | CRUD for private/shared transport options       |
| Visa & Ziyarat | /visa-ziyarat | Update fee rates                        |
| Quotes    | /quotes     | Read-only view of all agency quotes             |
| Agents    | /agents     | Manage agent accounts (add/edit/delete)         |
| Settings  | /settings   | Agency profile, branding, subscription info     |
4.3 Authentication
Login page:

Email and password fields

Submit button

Error message display

Redirect to dashboard on success

Auth context:

Store user session (Supabase auth)

Store agency ID from agents table

Provide logout function

Protect routes (redirect to login if not authenticated)

4.4 Dashboard Page
KPI cards (fetched from Supabase):

| Card              | Source                                             |
|-------------------|---------------------------------------------------|
| Total Hotels      | COUNT from hotels table                            |
| Transport Options | COUNT from transport_options table                 |
| Total Quotes      | COUNT from quotes table                            |
| Total Revenue     | SUM(grand_total_pkr) from quotes WHERE status = 'accepted' |
Charts:

Quotes by month (last 6 months) → Bar chart

Status distribution → Pie chart

Real-time updates:

Subscribe to 'quotes' table changes

When new quote added or status changed, refresh dashboard automatically

4.5 Hotels Management Page
Table columns:

| Column         | Data                        |
|----------------|----------------------------|
| Name           | Hotel name                  |
| City           | MAKKAH or MADINAH (badge)   |
| Base Rate (SAR)| Number                      |
| Status         | Active/Inactive badge       |
| Actions        | Edit, Delete buttons        |
Add/Edit modal fields:

| Field          | Type                | Required |
|----------------|---------------------|----------|
| Hotel Name     | Text                | Yes      |
| City           | Dropdown (Makkah/Madinah) | Yes |
| Base Rate (SAR)| Number              | Yes      |
CRUD operations:

Create: INSERT into hotels table

Read: SELECT from hotels table WHERE agency_id = current_agency_id

Update: UPDATE hotels SET ... WHERE id = ?

Delete: DELETE FROM hotels WHERE id = ? (with confirmation)

4.6 Transport Management Page
Table columns:

| Column         | Data                        |
|----------------|----------------------------|
| Type           | PRIVATE or SHARED (badge)   |
| Route          | Text description            |
| Cost (SAR)     | Number                      |
| Status         | Active/Inactive badge       |
| Actions        | Edit, Delete buttons        |
Add/Edit modal fields:

| Field      | Type                    |
|------------|------------------------|
| Type       | Dropdown (Private/Shared) |
| Route      | Text                    |
| Cost (SAR) | Number                  |
4.7 Visa & Ziyarat Page
Split into two sections:

Visa Rates table:

| Column      | Data                  |
|-------------|----------------------|
| Nationality | Text                  |
| Fee (SAR)   | Editable number field |
| Status      | Active/Inactive toggle|
Ziyarat Rates table:

| Column       | Data                  |
|--------------|----------------------|
| Package Type | Text                  |
| Fee (SAR)    | Editable number field |
| Status       | Active/Inactive toggle|
Save behavior:

Inline editing or modal

Update on save button click

No delete (rates can be deactivated instead)

4.8 Quotes Page (Read-Only)
Table columns:

| Column        | Data         |
|---------------|-------------|
| Customer Name | Text         |
| Agent Name    | Text         |
| PAX           | Number       |
| Total PKR     | Currency     |
| Status        | Badge        |
| Date          | Created at   |
| Actions       | View Details button |
Filters:

Search by customer name

Filter by status dropdown

Details modal (read-only):

Show full quote breakdown

No edit or delete

Close button only

4.9 Agents Management Page
Table columns:

| Column     | Data                  |
|------------|----------------------|
| Name       | Text                  |
| Email      | Text                  |
| Role       | Owner or Agent badge  |
| Status     | Active/Inactive badge |
| Last Login | Timestamp             |
| Actions    | Edit, Delete, Suspend buttons |
Add/Edit modal fields:

Field	Type	Required
Name	Text	Yes
Email	Email	Yes
Role	Dropdown (Agent only - Owner cannot be created)	Yes
Special rules:

Owner role cannot be deleted (only the owner can delete own account)

Deleting an agent does NOT delete their quotes (quotes remain, agent_name preserved)

Suspend: sets is_active = false, prevents login

4.10 Settings Page
Agency Profile section:

| Field       | Type  | Editable |
|-------------|-------|----------|
| Agency Name | Text  | Yes      |
| Email       | Email | Yes      |
| Phone       | Text  | Yes      |
Branding section (future):

Logo upload (placeholder for now)

Primary color picker (default: green)

Subscription section:

| Field               | Display                        |
|---------------------|--------------------------------|
| Current Plan        | Free / Pro / Enterprise        |
| Status              | Active / Trial / Expired / Past Due |
| Expiry Date         | Date                           |
| Manage Subscription | Link to Stripe Customer Portal |
4.11 Real-time Subscriptions
Pages that need real-time updates:

| Page      | Table to subscribe | Refresh behavior                  |
|-----------|-------------------|-----------------------------------|
| Dashboard | quotes            | Reload KPI cards and charts        |
| Hotels    | hotels            | Reload table                       |
| Transport | transport_options | Reload table                       |
| Quotes    | quotes            | Reload table when filter matches   |
Implementation:

typescript
supabase
  .channel('table-changes')
  .on('postgres_changes', 
    { event: '*', schema: 'public', table: 'table_name' }, 
    () => { refetchData() }
  )
  .subscribe()
4.12 Environment Variables
Required in .env file:

| Variable             | Purpose                |
|----------------------|------------------------|
| VITE_SUPABASE_URL    | Supabase project URL   |
| VITE_SUPABASE_ANON_KEY | Supabase anon/public key |
User must create .env from .env.example with their own Supabase credentials.

5. Supabase Backend
5.1 Database Tables
| Table            | Purpose                        | RLS Policy                        |
|------------------|--------------------------------|-----------------------------------|
| agencies         | Agency accounts, subscription info | Users can view own agency only |
| agents           | Agent users (owner + regular agents) | Users can view agents in own agency |
| quotes           | Cloud backup of quotes          | Agents can manage own agency quotes |
| hotels           | Hotel configuration            | Owners can manage, agents can view |
| transport_options| Transport configuration        | Owners can manage, agents can view |
| visa_rates       | Visa fee configuration         | Owners can manage, agents can view |
| ziyarat_rates    | Ziyarat fee configuration      | Owners can manage, agents can view |
5.2 Row Level Security (RLS)
Rule for all tables: Users can only access data belonging to their agency.

Implementation pattern:

sql
-- For SELECT (view)
agency_id IN (SELECT agency_id FROM agents WHERE id = auth.uid())

-- For INSERT/UPDATE/DELETE (manage)
agency_id IN (
    SELECT agency_id FROM agents 
    WHERE id = auth.uid() AND role = 'owner'
)
5.3 Authentication
Provider: Email/Password only (no social logins for Phase 8)

Signup flow:

Supabase Auth creates user

Database trigger creates agency record

Database trigger creates agent record (owner role)

Auto-start trial (subscription_status = 'trial', trial_start = now)

5.4 Stored Procedures
get_agency_stats(agency_uuid):

Returns JSON with:

total_quotes

accepted_quotes

total_revenue

active_hotels

active_transport

Used by admin dashboard Dashboard page.

5.5 Edge Functions
Function 1: create-stripe-session

Purpose: Create Stripe Checkout session for subscription.

Input: agency_id (UUID)

Process:

Fetch agency record from Supabase

Create Stripe Checkout session with:

customer_id (create if not exists)

price_id (monthly subscription)

success_url (app deep link)

cancel_url (app deep link)

client_reference_id = agency_id

Return session client_secret to mobile app

Function 2: stripe-webhook

Purpose: Handle Stripe webhook events.

Events to handle:

checkout.session.completed → update agency.subscription_status = 'active', set expiry date

customer.subscription.deleted → update agency.subscription_status = 'expired'

invoice.payment_failed → update agency.subscription_status = 'past_due'

Security: Verify webhook signature using Stripe secret.

6. Stripe Integration
6.1 Products and Pricing
Product	Price	Interval	Currency
UmrahCalc Pro Monthly	$29	Month	USD (or local equivalent)
UmrahCalc Pro Yearly	$290	Year	USD
6.2 Webhook Configuration
Setting	Value
Endpoint URL	https://[PROJECT_REF].functions.supabase.co/stripe-webhook
Secret	Generated by Stripe, added to Supabase secrets
Events	checkout.session.completed, customer.subscription.deleted, invoice.payment_failed
6.3 Customer Portal
Agency owners can manage their subscription via Stripe Customer Portal.

Features:

Update payment method

View invoices

Cancel subscription

Reactivate subscription

7. Data Models (Structure Only, No Code)
7.1 Quote Object
| Field            | Type        | Description                        |
|------------------|------------|------------------------------------|
| id               | UUID        | Unique identifier                  |
| agency_id        | UUID        | Foreign key to agencies            |
| agent_id         | UUID        | Foreign key to agents              |
| agent_name       | String      | Denormalized for quick display     |
| customer_name    | String      | Client name                        |
| pax              | Integer     | Number of travelers                |
| sar_rate         | Decimal     | Exchange rate (PKR to SAR)         |
| departure_date   | Timestamp   | Flight departure from home         |
| arrival_date     | Timestamp   | Flight arrival to Saudi            |
| makkah_hotels    | JSON array  | List of hotel line items           |
| madinah_hotels   | JSON array  | List of hotel line items           |
| transports       | JSON array  | List of transport items            |
| ticket_pkr       | Decimal     | Air ticket cost in PKR             |
| visa_sar         | Decimal     | Visa fee in SAR                    |
| ziyarat_sar      | Decimal     | Ziyarat fee in SAR                 |
| total_sar        | Decimal     | Sum of all SAR costs               |
| total_pkr        | Decimal     | Total SAR × sar_rate               |
| per_person_pkr   | Decimal     | (total_pkr ÷ pax) + (ticket_pkr ÷ pax) |
| grand_total_pkr  | Decimal     | per_person_pkr × pax               |
| status           | Enum        | draft, sent, accepted, expired, booked |
| created_at       | Timestamp   | Quote creation time                |
| updated_at       | Timestamp   | Last modification time             |
7.2 Hotel Line Item (within JSON)
| Field          | Type    | Description              |
|---------------|---------|--------------------------|
| nights        | Integer | Number of nights         |
| rooms         | Integer | Number of rooms          |
| rate_per_night| Decimal | Cost per night in SAR    |
Note: No hotel name field. Removed per agent feedback.

7.3 Transport Line Item (within JSON)
| Field     | Type   | Description                                 |
|-----------|--------|---------------------------------------------|
| type      | Enum   | PRIVATE_FIXED or SHARED_PER_PERSON          |
| cost      | Decimal| Total cost (if private) or cost per person (if shared) |
| pax_count | Integer| Only for shared type, number of people       |
7.4 Template Object
| Field           | Type        | Description                                 |
|-----------------|------------|---------------------------------------------|
| id              | UUID        | Unique identifier                           |
| agency_id       | UUID        | Foreign key to agencies                     |
| name            | String      | Template name (user-provided)               |
| template_data   | JSON        | Full quote object without customer/dates/pax |
| variable_fields | JSON array  | List of field paths that are variables      |
| created_at      | Timestamp   | Creation time                               |
8. Phase 8 Integration Checklist
8.1 Supabase Setup
Create Supabase project

Run SQL schema to create all tables

Enable Email authentication

Copy Project URL and Anon Key

Create service role key (for Edge Functions)

8.2 Stripe Setup
Create Stripe account

Create product "UmrahCalc Pro Monthly" with price

Copy Publishable Key and Secret Key

Create webhook endpoint

Copy webhook signing secret

8.3 Android App Updates
Add Supabase and Stripe dependencies

Create SupabaseClientProvider

Create Auth screens (Login, Signup)

Create CloudSyncManager

Create Subscription screen and paywall

Add Stripe PaymentSheet integration

Update QuoteViewModel to check subscription before save

Update MainActivity with auth check

Add local.properties with credentials

8.4 Admin Dashboard Updates
Install @supabase/supabase-js

Create supabase client file

Update AuthContext to use Supabase

Replace all mockApi calls with Supabase queries

Add real-time subscriptions to dashboard

Create .env file with credentials

8.5 Edge Functions Deployment
Create create-stripe-session function

Create stripe-webhook function

Deploy functions using Supabase CLI

Add secrets (STRIPE_SECRET_KEY, STRIPE_WEBHOOK_SECRET)

Test webhook endpoint with Stripe CLI

8.6 Testing Scenarios
Signup new agency → auto-start trial

Login → dashboard shows correct data

Create quote → sync to cloud

Accept quote → appears in calendar

Admin dashboard → see all quotes

Trial expiry → paywall shows

Subscribe → Stripe checkout works

After payment → app unlocks

Delete app reinstall → login restores data

9. Development and Deployment
9.1 Local Development Environment
For Android App:

Android Studio (latest stable)

Physical device or emulator (API 33+)

Internet connection for Supabase

For Admin Dashboard:

Node.js 18+

npm or yarn

Chrome/Firefox browser

VS Code or any editor

For Supabase:

Supabase account (free tier)

Supabase CLI (for Edge Functions)

For Stripe:

Stripe account (free)

Stripe CLI (optional, for webhook testing)

9.2 Environment Variables Reference
Android (local.properties):

text
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
STRIPE_PUBLISHABLE_KEY=pk_test_xxx
Admin Dashboard (.env):

text
VITE_SUPABASE_URL=https://your-project.supabase.co
VITE_SUPABASE_ANON_KEY=your-anon-key
Supabase Edge Functions (secrets):

text
STRIPE_SECRET_KEY=sk_test_xxx
STRIPE_WEBHOOK_SECRET=whsec_xxx
SUPABASE_SERVICE_ROLE_KEY=your-service-role-key
9.3 Build Commands
Android:

text
./gradlew assembleRelease
Admin Dashboard:

text
npm run build
Supabase Edge Functions:

text
supabase functions deploy create-stripe-session
supabase functions deploy stripe-webhook
10. Known Issues and Solutions (From Development)
10.1 Calendar 10-Day Offset Bug (FIXED)
Problem: Calendar showed dates 10 days after actual booking.

Root cause: Timezone mismatch between LocalDate and Instant.

Solution: Use UTC for all timestamp storage and calculations. Convert to local timezone only for display.

10.2 Per-Person Calculation Error (FIXED)
Problem: Air ticket was divided by PAX along with total cost.

Wrong formula: (Total PKR + Ticket PKR) ÷ PAX

Correct formula: (Total PKR ÷ PAX) + (Ticket PKR ÷ PAX)

10.3 Input Fields Losing Focus (FIXED)
Problem: NumberField recomposed on every keystroke, losing focus.

Solution: Use remember for local text state. Parse to BigDecimal only on change completion.

10.4 Hotel Name Field (REMOVED)
Problem: Agents don't need hotel name per row.

Solution: Removed hotel name field entirely. Only nights, rooms, rate remain.

10.5 Transport Single vs Multiple (FIXED)
Problem: Agents needed both private and shared transport in same quote.

Solution: Changed transport from single object to list of objects. Each item can be private or shared.

11. Future Enhancements (Post Phase 8)
| Feature                | Priority | Description                        |
|------------------------|----------|------------------------------------|
| Multi-currency support | Medium   | Support SAR, PKR, USD, GBP         |
| PDF quote export       | Medium   | Download quote as PDF              |
| Push notifications     | Low      | Remind agents of expiring quotes   |
| Annual subscription    | Low      | Yearly billing option              |
| Referral program       | Low      | Discount for referring other agencies |
| API for third-party    | Low      | Allow other apps to create quotes  |