# Database

## Structure


## Important information

## ER-diagram
```mermaid
erDiagram
    users {
        VARCHAR username PK
        VARCHAR password_hash
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR user_role
        INT score
        INT question_repeats
        TIMESTAMP created_at
    }

    schools {
        INT id PK
        VARCHAR school_name UK
        TIMESTAMP created_at
    }

    classrooms {
        INT id PK
        INT school_id FK
        VARCHAR classroom_name
        INT total_score
        TIMESTAMP created_at
    }

    user_school_connector {
        VARCHAR user_id PK, FK
        INT school_id PK, FK
        TIMESTAMP joined_at
    }

    user_classroom_connector {
        VARCHAR user_id PK, FK
        INT classroom_id PK, FK
        TIMESTAMP joined_at
    }

    user_avatars {
        INT id PK
        VARCHAR user_id FK, UK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    avatar_asset_types {
        INT id PK
        VARCHAR type_name UK
        TIMESTAMP created_at
    }

    avatar_assets {
        INT id PK
        INT asset_type_id FK
        VARCHAR asset_key
        VARCHAR asset_name
        VARCHAR asset_url
        BOOLEAN is_active
        INT sort_order
        TIMESTAMP created_at
    }

    user_avatar_asset_selection {
        INT avatar_id PK, FK
        INT asset_type_id PK, FK
        INT asset_id FK
        TIMESTAMP selected_at
    }

    path_stops {
        INT id PK
        VARCHAR title UK
        VARCHAR description_text
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    levels {
        INT id PK
        INT stop_id FK
        VARCHAR title
        VARCHAR description_text
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    official_notes {
        INT id PK
        INT level_id FK
        VARCHAR title
        TEXT content
        INT sort_order
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    unlocked_notes {
        VARCHAR user_id PK, FK
        INT note_id PK, FK
        TIMESTAMP unlocked_at
    }

    private_notes {
        INT id PK
        VARCHAR user_id FK
        INT stop_id FK
        VARCHAR title
        TEXT content
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    completed_stops {
        VARCHAR user_id PK, FK
        INT stop_id PK, FK
        TIMESTAMP completed_at
    }

    completed_levels {
        VARCHAR user_id PK, FK
        INT level_id PK, FK
        TIMESTAMP completed_at
    }

    censored_words {
        INT id PK
        VARCHAR word
    }

    schools ||--o{ classrooms : has
    users ||--o{ user_school_connector : joins
    schools ||--o{ user_school_connector : includes

    users ||--o{ user_classroom_connector : joins
    classrooms ||--o{ user_classroom_connector : includes

    users ||--|| user_avatars : has
    avatar_asset_types ||--o{ avatar_assets : categorizes

    user_avatars ||--o{ user_avatar_asset_selection : selects
    avatar_asset_types ||--o{ user_avatar_asset_selection : slot_type
    avatar_assets ||--o{ user_avatar_asset_selection : chosen_asset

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
```
