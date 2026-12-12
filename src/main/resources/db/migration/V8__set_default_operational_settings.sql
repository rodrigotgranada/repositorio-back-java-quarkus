UPDATE app_settings
SET
    email_enabled = TRUE,
    email_from = COALESCE(NULLIF(TRIM(email_from), ''), 'Portfolio <onboarding@resend.dev>'),
    email_to = COALESCE(NULLIF(TRIM(email_to), ''), 'rodrigotgranada@gmail.com'),
    storage_provider = 'firebase',
    firebase_bucket = COALESCE(NULLIF(TRIM(firebase_bucket), ''), 'rodrigo-granada.appspot.com'),
    firebase_folder = COALESCE(NULLIF(TRIM(firebase_folder), ''), 'portfolio'),
    updated_at = NOW();
