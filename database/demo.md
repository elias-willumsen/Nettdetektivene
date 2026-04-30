```mermaid
erDiagram
    schools {
        BINARY school_id PK
        VARCHAR school_name UK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    users {
        VARCHAR username PK
        VARCHAR password_hash
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR user_role
        BINARY school_id FK
        INT score
        INT question_repeats
        TIMESTAMP created_at
        TIMESTAMP updated_at
        TIMESTAMP last_login_at
        BOOLEAN active
    }

    classrooms {
        BINARY classroom_id PK
        VARCHAR title
        VARCHAR description
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    classroom_teachers {
        BINARY classroom_id PK, FK
        VARCHAR username PK, FK
    }

    classroom_students {
        BINARY classroom_id PK, FK
        VARCHAR username PK, FK
    }

    user_school_connector {
        VARCHAR username PK, FK
        BINARY school_id PK, FK
        TIMESTAMP joined_at
    }

    user_avatars {
        BINARY id PK
        VARCHAR username FK, UK
        VARCHAR gender
        VARCHAR skin_color
        VARCHAR hair_color
        VARCHAR eye_color
        VARCHAR clothing_color
        VARCHAR display_name
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    avatar_asset_types {
        BINARY id PK
        VARCHAR type_name UK
        TIMESTAMP created_at
    }

    avatar_assets {
        BINARY id PK
        BINARY asset_type_id FK
        VARCHAR asset_key UK
        VARCHAR asset_name
        VARCHAR asset_url
        BOOLEAN is_active
        INT sort_order
        TIMESTAMP created_at
    }

    user_avatar_asset_selection {
        BINARY avatar_id PK, FK
        BINARY asset_type_id PK, FK
        BINARY asset_id FK
        TIMESTAMP selected_at
    }

    user_avatar_unlocked_assets {
        VARCHAR username PK, FK
        BINARY asset_id PK, FK
        TIMESTAMP unlocked_at
    }

    path_stops {
        BINARY id PK
        VARCHAR title UK
        VARCHAR description_text
        VARCHAR asset_url
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    levels {
        BINARY id PK
        BINARY stop_id FK
        VARCHAR title
        VARCHAR description_text
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    official_notes {
        BINARY id PK
        BINARY level_id FK
        VARCHAR title
        TEXT content
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    unlocked_notes {
        VARCHAR username PK, FK
        BINARY note_id PK, FK
        TIMESTAMP unlocked_at
    }

    private_notes {
        BINARY id PK
        VARCHAR username FK
        BINARY stop_id FK
        VARCHAR title
        TEXT content
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    completed_stops {
        VARCHAR username PK, FK
        BINARY stop_id PK, FK
        TIMESTAMP completed_at
    }

    completed_levels {
        VARCHAR username PK, FK
        BINARY level_id PK, FK
        TIMESTAMP completed_at
    }

    refresh_tokens {
        BINARY id PK
        VARCHAR token_hash
        DATETIME expires_at
        BOOLEAN revoked
        DATETIME revoked_at
        DATETIME created_at
        VARCHAR username FK
    }

    auth_audit_events {
        BINARY id PK
        VARCHAR username
        VARCHAR event_type
        VARCHAR details
        TIMESTAMP occurred_at
    }

    notification {
        BINARY id PK
        VARCHAR sender FK
        VARCHAR message
    }

    censored_words {
        BINARY id PK
        VARCHAR word
    }

    schools ||--o{ users : has
    users ||--o{ user_school_connector : joins
    schools ||--o{ user_school_connector : includes

    users ||--o{ classroom_teachers : teaches
    classrooms ||--o{ classroom_teachers : has

    users ||--o{ classroom_students : attends
    classrooms ||--o{ classroom_students : has

    users ||--|| user_avatars : has
    avatar_asset_types ||--o{ avatar_assets : categorizes

    user_avatars ||--o{ user_avatar_asset_selection : selects
    avatar_asset_types ||--o{ user_avatar_asset_selection : slot_type
    avatar_assets ||--o{ user_avatar_asset_selection : chosen_asset
    users ||--o{ user_avatar_unlocked_assets : unlocks
    avatar_assets ||--o{ user_avatar_unlocked_assets : unlocked_by

    path_stops ||--o{ levels : contains
    levels ||--o{ official_notes : contains

    users ||--o{ unlocked_notes : unlocks
    official_notes ||--o{ unlocked_notes : unlocked_by

    users ||--o{ private_notes : writes
    path_stops ||--o{ private_notes : related_to

    users ||--o{ completed_stops : completes
    path_stops ||--o{ completed_stops : completed_by

    users ||--o{ completed_levels : completes
    levels ||--o{ completed_levels : completed_by

    users ||--o{ refresh_tokens : authenticates
    users ||--o{ notification : sends

```
