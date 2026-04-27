## Table `agencies`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `name` | `text` |  |
| `email` | `text` |  Unique |
| `phone` | `text` |  Nullable |
| `subscription_status` | `text` |  Nullable |
| `subscription_tier` | `text` |  Nullable |
| `subscription_expiry` | `timestamptz` |  Nullable |
| `trial_start` | `timestamptz` |  Nullable |
| `stripe_customer_id` | `text` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |
| `updated_at` | `timestamptz` |  Nullable |
| `stripe_subscription_id` | `text` |  Nullable |
| `stripe_plan_id` | `text` |  Nullable |
| `sar_to_pkr_rate` | `numeric` |  Nullable |
| `auto_sync_currency` | `bool` |  Nullable |

## Table `agents`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `name` | `text` |  |
| `email` | `text` |  Unique |
| `role` | `text` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `last_login` | `timestamptz` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |

## Table `hotels`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `name` | `text` |  |
| `city` | `text` |  Nullable |
| `base_rate` | `numeric` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |
| `updated_at` | `timestamptz` |  Nullable |

## Table `quotes`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `agent_id` | `uuid` |  Nullable |
| `agent_name` | `text` |  Nullable |
| `version_number` | `int4` |  Nullable |
| `customer_name` | `text` |  Nullable |
| `customer_email` | `text` |  Nullable |
| `customer_phone` | `text` |  Nullable |
| `customer_notes` | `text` |  Nullable |
| `pax` | `int4` |  Nullable |
| `sar_rate` | `numeric` |  Nullable |
| `departure_date` | `timestamptz` |  Nullable |
| `return_date` | `timestamptz` |  Nullable |
| `makkah_hotels` | `jsonb` |  Nullable |
| `madinah_hotels` | `jsonb` |  Nullable |
| `transports` | `jsonb` |  Nullable |
| `ticket_pkr` | `numeric` |  Nullable |
| `visa_sar` | `numeric` |  Nullable |
| `ziyarat_sar` | `numeric` |  Nullable |
| `hotel_total_sar` | `numeric` |  Nullable |
| `transport_total_sar` | `numeric` |  Nullable |
| `visa_total_sar` | `numeric` |  Nullable |
| `ziyarat_total_sar` | `numeric` |  Nullable |
| `total_cost_sar` | `numeric` |  Nullable |
| `total_cost_pkr` | `numeric` |  Nullable |
| `price_per_person_pkr` | `numeric` |  Nullable |
| `agent_margin_type` | `text` |  Nullable |
| `agent_margin_value` | `numeric` |  Nullable |
| `grand_total_pkr` | `numeric` |  Nullable |
| `status` | `text` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |
| `updated_at` | `timestamptz` |  Nullable |
| `accepted_at` | `timestamptz` |  Nullable |

## Table `transport_options`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `type` | `text` |  Nullable |
| `route` | `text` |  Nullable |
| `cost` | `numeric` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |

## Table `visa_rates`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `nationality` | `text` |  Nullable |
| `fee` | `numeric` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |

## Table `ziyarat_rates`

### Columns

| Name | Type | Constraints |
|------|------|-------------|
| `id` | `uuid` | Primary |
| `agency_id` | `uuid` |  Nullable |
| `package_type` | `text` |  Nullable |
| `fee` | `numeric` |  Nullable |
| `is_active` | `bool` |  Nullable |
| `created_at` | `timestamptz` |  Nullable |

